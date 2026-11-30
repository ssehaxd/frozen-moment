package com.example.frozenmoment.client.mixin;

import com.example.frozenmoment.client.camera.FreeCameraController;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = {"bobHurt", "bobView"}, at = @At("HEAD"), cancellable = true)
	private void frozenmoment$noBobbing(PoseStack poseStack, float partialTick, CallbackInfo ci) {
		if (FreeCameraController.INSTANCE.isActive()) {
			ci.cancel();
		}
	}

	@WrapOperation(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
	private boolean frozenmoment$hideHand(CameraType cameraType, Operation<Boolean> original) {
		return !FreeCameraController.INSTANCE.isActive() && original.call(cameraType);
	}

	@Inject(method = "pick", at = @At("HEAD"), cancellable = true)
	private void frozenmoment$noTarget(float partialTick, CallbackInfo ci) {
		if (FreeCameraController.INSTANCE.isActive()) {
			Vec3 position = FreeCameraController.INSTANCE.position();
			this.minecraft.hitResult = BlockHitResult.miss(position, Direction.UP, BlockPos.containing(position));
			this.minecraft.crosshairPickEntity = null;
			ci.cancel();
		}
	}
}
