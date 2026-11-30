package com.example.frozenmoment.mixin;

import com.example.frozenmoment.FrozenMomentHooks;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TickRateManager.class)
abstract class TickRateManagerMixin {
	@Inject(method = "isEntityFrozen", at = @At("HEAD"), cancellable = true)
	private void frozenmoment$freezePlayer(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (FrozenMomentHooks.isFrozen(entity)) {
			cir.setReturnValue(true);
		}
	}
}
