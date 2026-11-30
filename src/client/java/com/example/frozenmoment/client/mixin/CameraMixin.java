package com.example.frozenmoment.client.mixin;

import com.example.frozenmoment.client.camera.FreeCameraController;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class CameraMixin {
	@Shadow
	private boolean detached;

	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Shadow
	protected abstract void setPosition(Vec3 position);

	@Inject(method = "setup", at = @At("TAIL"))
	private void frozenmoment$applyFreeCamera(Level level, Entity entity, boolean detached, boolean mirrored, float partialTick, CallbackInfo ci) {
		FreeCameraController camera = FreeCameraController.INSTANCE;
		if (!camera.isActive()) {
			return;
		}

		camera.update(Minecraft.getInstance());
		this.detached = !camera.isInsideBody(entity);
		this.setRotation(camera.yRot(), camera.xRot());
		this.setPosition(camera.position());
	}
}
