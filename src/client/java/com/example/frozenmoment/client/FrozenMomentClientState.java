package com.example.frozenmoment.client;

import com.example.frozenmoment.FrozenMoment;
import com.example.frozenmoment.client.camera.FreeCameraController;
import com.example.frozenmoment.network.FrozenStatePayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public final class FrozenMomentClientState {
	private static volatile boolean active;

	private FrozenMomentClientState() {
	}

	public static boolean isActive() {
		return active;
	}

	static void apply(FrozenStatePayload payload) {
		if (payload.active()) {
			start(payload);
		} else {
			reset();
		}
	}

	private static void start(FrozenStatePayload payload) {
		Minecraft minecraft = Minecraft.getInstance();
		KeyMapping.releaseAll();
		if (minecraft.gameMode != null) {
			minecraft.gameMode.stopDestroyBlock();
		}

		FreeCameraController.INSTANCE.start(payload.cameraPosition(), payload.yRot(), payload.xRot());
		active = true;
		FrozenMoment.LOGGER.debug("Free camera enabled");
	}

	static void reset() {
		if (active) {
			FrozenMoment.LOGGER.debug("Free camera disabled");
		}

		active = false;
		FreeCameraController.INSTANCE.stop();
	}

	static boolean isFrozenEntity(Entity entity) {
		if (!active) {
			return false;
		}

		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && (entity == player || entity.hasIndirectPassenger(player));
	}
}
