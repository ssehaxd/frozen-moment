package com.example.frozenmoment.client.mixin;

import com.example.frozenmoment.client.FrozenMomentClientState;
import com.example.frozenmoment.client.camera.FreeCameraController;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
	@WrapOperation(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
	private void frozenmoment$turnFreeCamera(LocalPlayer player, double mouseX, double mouseY, Operation<Void> original) {
		if (FreeCameraController.INSTANCE.isActive()) {
			FreeCameraController.INSTANCE.turn(mouseX, mouseY);
		} else {
			original.call(player, mouseX, mouseY);
		}
	}

	@WrapOperation(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"))
	private void frozenmoment$lockHotbar(Inventory inventory, int slot, Operation<Void> original) {
		if (!FrozenMomentClientState.isActive()) {
			original.call(inventory, slot);
		}
	}
}
