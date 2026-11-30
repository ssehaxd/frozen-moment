package com.example.frozenmoment.mixin;

import com.example.frozenmoment.command.CommandFilter;
import com.example.frozenmoment.server.FrozenMomentManager;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
abstract class CommandsMixin {
	@Inject(method = "performCommand", at = @At("HEAD"), cancellable = true)
	private void frozenmoment$restrictCommands(ParseResults<CommandSourceStack> parseResults, String command, CallbackInfo ci) {
		CommandSourceStack source = parseResults.getContext().getSource();
		if (source.getEntity() instanceof ServerPlayer player
			&& FrozenMomentManager.isFrozen(player)
			&& !CommandFilter.isAllowedWhileFrozen(command)) {
			source.sendFailure(Component.translatable("commands.frozenmoment.blocked"));
			ci.cancel();
		}
	}
}
