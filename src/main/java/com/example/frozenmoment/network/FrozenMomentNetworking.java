package com.example.frozenmoment.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class FrozenMomentNetworking {
	private FrozenMomentNetworking() {
	}

	public static void registerPayloads() {
		PayloadTypeRegistry.playS2C().register(FrozenStatePayload.TYPE, FrozenStatePayload.CODEC);
	}

	public static boolean canReceive(ServerPlayer player) {
		return ServerPlayNetworking.canSend(player, FrozenStatePayload.TYPE);
	}

	public static void sendState(ServerPlayer player, FrozenStatePayload payload) {
		if (canReceive(player)) {
			ServerPlayNetworking.send(player, payload);
		}
	}
}
