package com.example.frozenmoment.mixin;

import com.example.frozenmoment.server.FrozenMomentManager;
import com.example.frozenmoment.server.InteractionGuard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerGamePacketListenerImplMixin {
	private static final String ON_SERVER_THREAD = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V";

	@Shadow
	public ServerPlayer player;

	@Inject(
		method = {
			"handlePlayerAction",
			"handleSetCarriedItem",
			"handleContainerClick",
			"handleContainerButtonClick",
			"handlePlaceRecipe",
			"handleSetCreativeModeSlot",
			"handlePickItemFromBlock",
			"handlePickItemFromEntity"
		},
		at = @At(value = "INVOKE", target = ON_SERVER_THREAD, shift = At.Shift.AFTER),
		cancellable = true
	)
	private void frozenmoment$blockInventoryAction(CallbackInfo ci) {
		if (FrozenMomentManager.isFrozen(this.player)) {
			InteractionGuard.resyncInventory(this.player);
			ci.cancel();
		}
	}

	@Inject(
		method = {"handleMovePlayer", "handleMoveVehicle"},
		at = @At(value = "INVOKE", target = ON_SERVER_THREAD, shift = At.Shift.AFTER),
		cancellable = true
	)
	private void frozenmoment$blockMovement(CallbackInfo ci) {
		if (FrozenMomentManager.isFrozen(this.player)) {
			ci.cancel();
		}
	}
}
