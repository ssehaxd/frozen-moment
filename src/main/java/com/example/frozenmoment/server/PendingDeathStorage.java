package com.example.frozenmoment.server;

import com.example.frozenmoment.FrozenMoment;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

public final class PendingDeathStorage {
	private static final AttachmentType<DeathSnapshot> PENDING_DEATH = AttachmentRegistry.create(
		FrozenMoment.id("pending_death"),
		builder -> builder.persistent(DeathSnapshot.CODEC)
	);

	private PendingDeathStorage() {
	}

	public static void register() {
	}

	static void store(ServerPlayer player, DeathSnapshot snapshot) {
		player.setAttached(PENDING_DEATH, snapshot);
	}

	static @Nullable DeathSnapshot load(ServerPlayer player) {
		return player.getAttached(PENDING_DEATH);
	}

	static void clear(ServerPlayer player) {
		player.removeAttached(PENDING_DEATH);
	}
}
