package com.example.frozenmoment.gametest;

import com.example.frozenmoment.client.FrozenMomentClientState;
import com.example.frozenmoment.client.camera.FreeCameraController;
import com.example.frozenmoment.server.FrozenMomentManager;
import java.util.Objects;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public final class FrozenMomentClientGameTest implements FabricClientGameTest {
	private static final String PLAYER = "Player0";
	private static final String ATTACKER_TAG = "fm_attacker";

	@Override
	public void runTest(ClientGameTestContext context) {
		TestWorldSave save;
		Vec3 pendingDeathPosition;

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			save = world.getWorldSave();
			world.getClientWorld().waitForChunksRender();
			TestServerContext server = world.getServer();
			server.runCommand("gamemode survival " + PLAYER);
			server.runCommand("difficulty easy");
			context.waitTicks(5);

			totemPreventsTheFrozenMoment(context, server);
			frozenMomentAndDeferredDeath(context, server);
			manualTickFreezeIsKept(context, server);
			pendingDeathPosition = freezeAndLeaveTheWorld(context, server);
		}

		try (TestSingleplayerContext world = save.open()) {
			world.getClientWorld().waitForChunksRender();
			pendingDeathSurvivesRejoining(context, world.getServer(), pendingDeathPosition);
		}
	}

	private static void totemPreventsTheFrozenMoment(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("item replace entity " + PLAYER + " weapon.offhand with minecraft:totem_of_undying");
		context.waitTick();
		server.runCommand("damage " + PLAYER + " 1000 minecraft:generic");
		context.waitTicks(3);

		check(!serverFrozen(server), "a totem of undying must prevent the frozen moment");
		check(!clientFrozen(context), "the client must not enter the frozen moment after a totem");
		check(server.computeOnServer(s -> player(s).isAlive() && player(s).getOffhandItem().isEmpty()), "the totem must have saved the player");

		server.runCommand("effect clear " + PLAYER);
		context.waitTicks(30);
	}

	private static void frozenMomentAndDeferredDeath(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("give " + PLAYER + " minecraft:dirt 16");
		server.runCommand("execute at " + PLAYER + " run summon minecraft:zombie ~3 ~ ~ {NoAI:1b,Tags:[\"" + ATTACKER_TAG + "\"]}");
		context.waitTicks(2);
		Vec3 deathPosition = server.computeOnServer(s -> player(s).position());
		int dirtBefore = server.computeOnServer(s -> countDirt(player(s).getInventory()));
		int slotBefore = server.computeOnServer(s -> player(s).getInventory().getSelectedSlot());
		int deathsBefore = server.computeOnServer(s -> player(s).getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS)));
		int killedByZombieBefore = server.computeOnServer(s -> player(s).getStats().getValue(Stats.ENTITY_KILLED_BY.get(EntityType.ZOMBIE)));

		server.runCommand("damage " + PLAYER + " 1000 minecraft:mob_attack by @e[type=minecraft:zombie,tag=" + ATTACKER_TAG + ",limit=1]");
		context.waitTicks(2);
		check(serverFrozen(server), "lethal damage must start a frozen moment");
		check(clientFrozen(context), "the client must enter the frozen moment");
		check(server.computeOnServer(s -> s.tickRateManager().isFrozen()), "world ticks must be frozen");
		check(server.computeOnServer(s -> player(s).getHealth() > 0.0F), "health must stay above zero while frozen");
		check(context.computeOnClient(mc -> mc.screen == null), "the death screen must not open yet");
		context.takeScreenshot("frozenmoment_01_frozen");

		Vec3 cameraStart = context.computeOnClient(mc -> FreeCameraController.INSTANCE.position());
		float playerYaw = context.computeOnClient(mc -> mc.player.getYRot());
		context.getInput().holdKeyFor(options -> options.keyUp, 30);
		context.getInput().moveCursor(1.0, 0.0);
		context.waitTick();
		for (int step = 0; step < 6; step++) {
			context.getInput().moveCursor(200.0, 0.0);
			context.waitTick();
		}

		context.waitTicks(5);
		Vec3 cameraEnd = context.computeOnClient(mc -> FreeCameraController.INSTANCE.position());
		check(cameraEnd.distanceTo(cameraStart) > 1.0, "the free camera must move: " + cameraStart + " -> " + cameraEnd);
		check(Math.abs(context.computeOnClient(mc -> FreeCameraController.INSTANCE.yRot()) - playerYaw) > 10.0F, "the free camera must turn");
		check(Math.abs(context.computeOnClient(mc -> mc.player.getYRot()) - playerYaw) < 1.0E-3F, "the real player must not turn");
		check(distanceToPlayer(server, deathPosition) < 1.0E-3, "the real player must stay at the death position");
		check(context.computeOnClient(mc -> mc.player.position().distanceTo(deathPosition)) < 1.0E-3, "the client player must stay at the death position");
		context.takeScreenshot("frozenmoment_02_free_camera");

		float frozenHealth = server.computeOnServer(s -> player(s).getHealth());
		context.getInput().pressKey(options -> options.keyDrop);
		context.getInput().pressKey(options -> options.keyHotbarSlots[(slotBefore + 3) % 9]);
		context.getInput().scroll(-1.0);
		context.waitTicks(3);
		check(server.computeOnServer(s -> countDirt(player(s).getInventory())) == dirtBefore, "dropping items must be blocked");
		check(server.computeOnServer(s -> player(s).getInventory().getSelectedSlot()) == slotBefore, "the server hotbar slot must not change");
		check(context.computeOnClient(mc -> mc.player.getInventory().getSelectedSlot()) == slotBefore, "the client hotbar slot must not change");
		sendPlayerCommand(context, "tp @s ~ ~10 ~");
		check(distanceToPlayer(server, deathPosition) < 1.0E-3, "commands other than /frozenmoment must be blocked");
		server.runCommand("damage " + PLAYER + " 5 minecraft:generic");
		context.waitTick();
		check(server.computeOnServer(s -> player(s).getHealth()) == frozenHealth, "no damage may be taken while frozen");

		long gameTime = server.computeOnServer(s -> s.overworld().getGameTime());
		Vec3 attackerPosition = server.computeOnServer(s -> attacker(s).position());
		context.waitTicks(150);
		check(server.computeOnServer(s -> s.overworld().getGameTime()) == gameTime, "the game clock must not advance");
		check(server.computeOnServer(s -> attacker(s).position()).equals(attackerPosition), "mobs must not move");
		check(serverFrozen(server), "the frozen moment must last until the command");

		sendPlayerCommand(context, "frozenmoment end");
		context.waitForScreen(DeathScreen.class);
		check(!serverFrozen(server), "the session must end");
		check(!clientFrozen(context), "the client must leave the frozen moment");
		check(!server.computeOnServer(s -> s.tickRateManager().isFrozen()), "normal time must be restored");
		check(server.computeOnServer(s -> player(s).isDeadOrDying()), "the player must be dead");
		BlockPos deathBlock = BlockPos.containing(deathPosition);
		check(server.computeOnServer(s -> player(s).getLastDeathLocation().map(GlobalPos::pos).orElse(null)).equals(deathBlock),
			"the player must die at the original position " + deathBlock);
		check(server.computeOnServer(s -> player(s).getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS))) == deathsBefore + 1, "the death must be counted");
		check(server.computeOnServer(s -> player(s).getStats().getValue(Stats.ENTITY_KILLED_BY.get(EntityType.ZOMBIE))) == killedByZombieBefore + 1,
			"the kill must still be credited to the zombie");
		context.takeScreenshot("frozenmoment_03_death_screen");

		sendPlayerCommand(context, "frozenmoment end");
		check(!serverFrozen(server) && server.computeOnServer(s -> player(s).isDeadOrDying()), "a second command must not change anything");

		respawn(context);
		server.runCommand("kill @e[type=minecraft:zombie]");
		context.waitTicks(30);
	}

	private static void manualTickFreezeIsKept(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("tick freeze");
		context.waitTick();
		server.runCommand("damage " + PLAYER + " 1000 minecraft:generic");
		context.waitTicks(2);
		check(serverFrozen(server), "the frozen moment must also start in an already frozen world");

		sendPlayerCommand(context, "frozenmoment end");
		context.waitForScreen(DeathScreen.class);
		check(server.computeOnServer(s -> s.tickRateManager().isFrozen()), "a manual /tick freeze must still be active afterwards");

		server.runCommand("tick unfreeze");
		respawn(context);
		context.waitTicks(30);
	}

	private static Vec3 freezeAndLeaveTheWorld(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("damage " + PLAYER + " 1000 minecraft:fall");
		context.waitTicks(2);
		check(serverFrozen(server), "fall damage must start a frozen moment");
		return server.computeOnServer(s -> player(s).position());
	}

	private static void pendingDeathSurvivesRejoining(ClientGameTestContext context, TestServerContext server, Vec3 deathPosition) {
		context.waitTicks(5);
		check(serverFrozen(server), "the pending death must resume after rejoining the world");
		check(clientFrozen(context), "the client must be back in the frozen moment after rejoining");
		check(server.computeOnServer(s -> s.tickRateManager().isFrozen()), "world ticks must be frozen again");
		check(distanceToPlayer(server, deathPosition) < 1.0E-3, "the player must still be at the death position");
		int deathsBefore = server.computeOnServer(s -> player(s).getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS)));
		context.takeScreenshot("frozenmoment_04_resumed");

		sendPlayerCommand(context, "frozenmoment end");
		context.waitForScreen(DeathScreen.class);
		check(server.computeOnServer(s -> player(s).getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS))) == deathsBefore + 1,
			"the resumed death must be completed");
		check(!server.computeOnServer(s -> s.tickRateManager().isFrozen()), "normal time must be restored after the resumed death");
		respawn(context);
	}

	private static ServerPlayer player(MinecraftServer server) {
		return Objects.requireNonNull(server.getPlayerList().getPlayerByName(PLAYER), "test player");
	}

	private static Entity attacker(MinecraftServer server) {
		return server.overworld().getEntities(EntityType.ZOMBIE, zombie -> zombie.getTags().contains(ATTACKER_TAG)).getFirst();
	}

	private static boolean serverFrozen(TestServerContext server) {
		return server.computeOnServer(s -> FrozenMomentManager.isFrozen(player(s)));
	}

	private static boolean clientFrozen(ClientGameTestContext context) {
		return context.computeOnClient(mc -> FrozenMomentClientState.isActive());
	}

	private static double distanceToPlayer(TestServerContext server, Vec3 position) {
		return server.computeOnServer(s -> player(s).position().distanceTo(position));
	}

	private static int countDirt(Inventory inventory) {
		int count = 0;
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			if (inventory.getItem(slot).is(Items.DIRT)) {
				count += inventory.getItem(slot).getCount();
			}
		}

		return count;
	}

	private static void sendPlayerCommand(ClientGameTestContext context, String command) {
		context.runOnClient(mc -> mc.player.connection.sendCommand(command));
		context.waitTicks(2);
	}

	private static void respawn(ClientGameTestContext context) {
		context.clickScreenButton("deathScreen.respawn");
		context.waitForScreen(null);
		context.waitTicks(5);
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
