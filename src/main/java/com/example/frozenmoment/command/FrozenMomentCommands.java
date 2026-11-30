package com.example.frozenmoment.command;

import com.example.frozenmoment.server.FrozenMomentManager;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class FrozenMomentCommands {
	public static final String ROOT = "frozenmoment";

	private FrozenMomentCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			if (environment.includeIntegrated) {
				dispatcher.register(Commands.literal(ROOT).then(Commands.literal("end").executes(FrozenMomentCommands::end)));
			}
		});
	}

	private static int end(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		ServerPlayer player = context.getSource().getPlayerOrException();
		return switch (FrozenMomentManager.endFrozenMoment(player)) {
			case ENDED -> 1;
			case NOT_ACTIVE -> {
				context.getSource().sendFailure(Component.translatable("commands.frozenmoment.end.not_active"));
				yield 0;
			}
			case BUSY -> {
				context.getSource().sendFailure(Component.translatable("commands.frozenmoment.end.busy"));
				yield 0;
			}
		};
	}
}
