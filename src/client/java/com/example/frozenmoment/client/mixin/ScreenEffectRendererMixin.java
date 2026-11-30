package com.example.frozenmoment.client.mixin;

import com.example.frozenmoment.client.camera.FreeCameraController;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.CameraType;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
	@WrapOperation(method = "renderScreenEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
	private boolean frozenmoment$noPlayerOverlays(CameraType cameraType, Operation<Boolean> original) {
		return !FreeCameraController.INSTANCE.isActive() && original.call(cameraType);
	}
}
