package com.example.frozenmoment.mixin;

import com.example.frozenmoment.server.FrozenMomentManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {
	@Inject(method = "die", at = @At("HEAD"), cancellable = true)
	private void frozenmoment$deferDeath(DamageSource source, CallbackInfo ci) {
		if (FrozenMomentManager.onDeath((ServerPlayer) (Object) this, source)) {
			ci.cancel();
		}
	}

	@Inject(method = "doTick", at = @At("HEAD"), cancellable = true)
	private void frozenmoment$suspendTick(CallbackInfo ci) {
		if (FrozenMomentManager.isFrozen((ServerPlayer) (Object) this)) {
			ci.cancel();
		}
	}
}
