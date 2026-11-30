package com.example.frozenmoment.client.mixin;

import com.example.frozenmoment.client.FrozenMomentClientState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.server.level.ParticleStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
	@WrapOperation(
		method = "tick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;tickRainParticles(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/Camera;ILnet/minecraft/server/level/ParticleStatus;I)V"
		)
	)
	private void frozenmoment$noRainSplashes(
		WeatherEffectRenderer renderer, ClientLevel level, Camera camera, int ticks, ParticleStatus particles, int radius, Operation<Void> original
	) {
		if (!FrozenMomentClientState.isActive()) {
			original.call(renderer, level, camera, ticks, particles, radius);
		}
	}
}
