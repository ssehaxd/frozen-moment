package com.example.frozenmoment.server;

import static com.example.frozenmoment.FrozenMoment.LOGGER;

import com.example.frozenmoment.network.FrozenMomentNetworking;
import com.example.frozenmoment.network.FrozenStatePayload;
import com.example.frozenmoment.state.FreezeState;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class FrozenMomentManager {
	private static final float DEFERRED_DEATH_HEALTH = 1.0F;
	private static final double POSITION_TOLERANCE_SQR = 1.0E-4;
	private static final int KILL_CREDIT_MEMORY_TICKS = 100;

	private static final Map<UUID, FrozenMomentSession> SESSIONS = new HashMap<>();
	private static @Nullable WorldFreezeController worldFreeze;

	public enum EndResult {
		ENDED,
		NOT_ACTIVE,
		BUSY
	}

	private FrozenMomentManager() {
	}

	public static void registerEvents() {
		ServerLifecycleEvents.SERVER_STARTED.register(FrozenMomentManager::onServerStarted);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> onServerStopping());
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !(entity instanceof ServerPlayer player && isFrozen(player)));
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onJoin(handler.player));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> onDisconnect(handler.player, server));
		ServerTickEvents.END_SERVER_TICK.register(FrozenMomentManager::onEndServerTick);
	}

	public static boolean isFrozen(ServerPlayer player) {
		FrozenMomentSession session = SESSIONS.get(player.getUUID());
		return session != null && session.player == player && session.state().isActive();
	}

	public static boolean isFrozenEntity(Entity entity) {
		if (SESSIONS.isEmpty()) {
			return false;
		}

		for (FrozenMomentSession session : SESSIONS.values()) {
			if (session.state().isActive() && (entity == session.player || entity.hasIndirectPassenger(session.player))) {
				return true;
			}
		}

		return false;
	}

	public static boolean onDeath(ServerPlayer player, DamageSource source) {
		FrozenMomentSession existing = SESSIONS.get(player.getUUID());
		if (existing != null) {
			if (existing.state() == FreezeState.FINALIZING_DEATH) {
				return false;
			}

			player.setHealth(DEFERRED_DEATH_HEALTH);
			LOGGER.debug("Ignored an additional death of {} while time is frozen", player.getPlainTextName());
			return true;
		}

		if (!canFreezeFor(player)) {
			return false;
		}

		FrozenMomentSession session = new FrozenMomentSession(player, DeathSnapshot.capture(player, source), source);
		if (enterFreeze(session)) {
			LOGGER.info("Time stopped for {} ({}) at {} in {}", player.getPlainTextName(), session.snapshot.damageType().identifier(),
				session.snapshot.position(), session.snapshot.dimension().identifier());
			return true;
		}

		discard(session);
		player.setHealth(0.0F);
		return false;
	}

	public static EndResult endFrozenMoment(ServerPlayer player) {
		FrozenMomentSession session = SESSIONS.get(player.getUUID());
		if (session == null || session.player != player) {
			return EndResult.NOT_ACTIVE;
		}

		if (session.state() != FreezeState.FROZEN) {
			return EndResult.BUSY;
		}

		completeDeath(session);
		return EndResult.ENDED;
	}

	private static boolean canFreezeFor(ServerPlayer player) {
		String reason = freezeUnavailableReason(player);
		if (reason != null) {
			LOGGER.debug("No frozen moment for {}: {}", player.getPlainTextName(), reason);
		}

		return reason == null;
	}

	private static @Nullable String freezeUnavailableReason(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		if (server.isDedicatedServer()) {
			return "dedicated server";
		} else if (server.isPublished()) {
			return "the world is open to LAN";
		} else if (server.getPlayerList().getPlayers().stream().anyMatch(other -> other != player)) {
			return "other players are online";
		} else if (!server.isSingleplayerOwner(player.nameAndId())) {
			return "not the singleplayer owner";
		} else if (!FrozenMomentNetworking.canReceive(player)) {
			return "the client cannot receive the frozen moment payload";
		}

		return null;
	}

	private static void beginSession(FrozenMomentSession session) {
		session.transitionTo(FreezeState.ENTERING_FREEZE);
		SESSIONS.put(session.player.getUUID(), session);
	}

	private static boolean enterFreeze(FrozenMomentSession session) {
		ServerPlayer player = session.player;
		DeathSnapshot snapshot = session.snapshot;
		beginSession(session);

		try {
			player.setHealth(DEFERRED_DEATH_HEALTH);
			PendingDeathStorage.store(player, snapshot);
			player.stopUsingItem();
			if (player.containerMenu != player.inventoryMenu) {
				player.closeContainer();
			}

			worldFreeze(player.level().getServer()).engage();
			if (!player.isPassenger()) {
				Vec3 position = snapshot.position();
				player.connection.teleport(position.x, position.y, position.z, snapshot.yRot(), snapshot.xRot());
			}

			player.connection.send(new ClientboundSetHealthPacket(player.getHealth(), player.getFoodData().getFoodLevel(),
				player.getFoodData().getSaturationLevel()));
			FrozenMomentNetworking.sendState(player, FrozenStatePayload.start(snapshot.eyePosition(), snapshot.yRot(), snapshot.xRot()));
			session.transitionTo(FreezeState.FROZEN);
			return true;
		} catch (RuntimeException exception) {
			LOGGER.error("Could not stop time for {}", player.getPlainTextName(), exception);
			return false;
		}
	}

	private static void completeDeath(FrozenMomentSession session) {
		ServerPlayer player = session.player;
		session.transitionTo(FreezeState.FINALIZING_DEATH);

		try {
			FrozenMomentNetworking.sendState(player, FrozenStatePayload.STOP);
			returnToDeathPosition(player, session.snapshot);
			DamageSource source = session.originalDamageSource != null
				? session.originalDamageSource
				: restoreDamageSource(player, session.snapshot);
			player.setHealth(0.0F);
			player.die(source);
			LOGGER.info("Completed the deferred death of {}", player.getPlainTextName());
		} catch (RuntimeException exception) {
			LOGGER.error("Failed to complete the deferred death of {}", player.getPlainTextName(), exception);
		} finally {
			discard(session);
		}
	}

	private static void discard(FrozenMomentSession session) {
		ServerPlayer player = session.player;
		SESSIONS.remove(player.getUUID(), session);
		PendingDeathStorage.clear(player);
		releaseWorldFreezeIfIdle();
		if (session.state() == FreezeState.ENTERING_FREEZE) {
			FrozenMomentNetworking.sendState(player, FrozenStatePayload.STOP);
		}

		session.transitionTo(FreezeState.NORMAL);
	}

	private static void returnToDeathPosition(ServerPlayer player, DeathSnapshot snapshot) {
		ServerLevel level = player.level().getServer().getLevel(snapshot.dimension());
		if (level == null) {
			LOGGER.warn("Dimension {} no longer exists; {} dies at the current position", snapshot.dimension().identifier(), player.getPlainTextName());
			return;
		}

		Vec3 position = snapshot.position();
		if (player.level() != level || player.position().distanceToSqr(position) > POSITION_TOLERANCE_SQR) {
			player.teleportTo(level, position.x, position.y, position.z, Set.of(), snapshot.yRot(), snapshot.xRot(), false);
		}
	}

	private static void onJoin(ServerPlayer player) {
		completeSessionsOfOthers(player);

		DeathSnapshot pending = PendingDeathStorage.load(player);
		if (pending == null) {
			return;
		}

		FrozenMomentSession session = new FrozenMomentSession(player, pending, null);
		if (canFreezeFor(player) && enterFreeze(session)) {
			LOGGER.info("Resumed the frozen moment of {}", player.getPlainTextName());
			return;
		}

		LOGGER.info("The frozen moment of {} cannot be resumed ({}); completing the pending death", player.getPlainTextName(),
			Objects.requireNonNullElse(freezeUnavailableReason(player), "setup failed"));
		if (session.state() == FreezeState.NORMAL) {
			beginSession(session);
		}

		completeDeath(session);
	}

	private static DamageSource restoreDamageSource(ServerPlayer player, DeathSnapshot snapshot) {
		DamageSource source = snapshot.restoreDamageSource(player.level().getServer());
		player.getCombatTracker().recordDamage(source, player.getMaxHealth());
		if (source.getEntity() instanceof Player attacker && attacker != player) {
			player.setLastHurtByPlayer(attacker, KILL_CREDIT_MEMORY_TICKS);
		} else if (source.getEntity() instanceof LivingEntity attacker && attacker != player) {
			player.setLastHurtByMob(attacker);
		}

		return source;
	}

	private static void completeSessionsOfOthers(ServerPlayer joining) {
		if (SESSIONS.isEmpty() || SESSIONS.containsKey(joining.getUUID())) {
			return;
		}

		for (FrozenMomentSession session : List.copyOf(SESSIONS.values())) {
			if (session.state() == FreezeState.FROZEN) {
				LOGGER.info("{} joined the world; completing the frozen moment of {}", joining.getPlainTextName(), session.player.getPlainTextName());
				completeDeath(session);
			}
		}
	}

	private static void onDisconnect(ServerPlayer player, MinecraftServer server) {
		if (!server.isSameThread()) {
			server.execute(() -> onDisconnect(player, server));
			return;
		}

		FrozenMomentSession session = SESSIONS.get(player.getUUID());
		if (session == null || session.player != player) {
			return;
		}

		SESSIONS.remove(player.getUUID());
		releaseWorldFreezeIfIdle();
		LOGGER.info("{} left while time was frozen; the pending death was saved", player.getPlainTextName());
	}

	private static void onEndServerTick(MinecraftServer server) {
		if (SESSIONS.isEmpty()) {
			return;
		}

		if (worldFreeze(server).enforce()) {
			LOGGER.warn("The world tick freeze was lifted during a frozen moment; it was restored");
		}

		for (FrozenMomentSession session : SESSIONS.values()) {
			if (session.state() == FreezeState.FROZEN) {
				holdPlayer(session);
			}
		}
	}

	private static void holdPlayer(FrozenMomentSession session) {
		ServerPlayer player = session.player;
		if (player.getHealth() <= 0.0F) {
			player.setHealth(DEFERRED_DEATH_HEALTH);
		}

		DeathSnapshot snapshot = session.snapshot;
		Vec3 position = snapshot.position();
		if (!player.isPassenger()
			&& player.level().dimension() == snapshot.dimension()
			&& player.position().distanceToSqr(position) > POSITION_TOLERANCE_SQR) {
			player.connection.teleport(position.x, position.y, position.z, snapshot.yRot(), snapshot.xRot());
		}
	}

	private static WorldFreezeController worldFreeze(MinecraftServer server) {
		if (worldFreeze == null) {
			worldFreeze = WorldFreezeController.forServer(server);
		}

		return worldFreeze;
	}

	private static void releaseWorldFreezeIfIdle() {
		if (SESSIONS.isEmpty() && worldFreeze != null) {
			worldFreeze.release();
		}
	}

	private static void onServerStarted(MinecraftServer server) {
		SESSIONS.clear();
		worldFreeze = WorldFreezeController.forServer(server);
	}

	private static void onServerStopping() {
		if (!SESSIONS.isEmpty()) {
			LOGGER.info("Server stopping with {} frozen moment(s); pending deaths stay saved", SESSIONS.size());
		}

		SESSIONS.clear();
		worldFreeze = null;
	}
}
