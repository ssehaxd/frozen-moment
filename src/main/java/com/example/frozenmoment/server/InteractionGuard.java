package com.example.frozenmoment.server;

import com.example.frozenmoment.FrozenMomentHooks;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

public final class InteractionGuard {
	private InteractionGuard() {
	}

	public static void register() {
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> deny(player));
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> deny(player));
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> deny(player));
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> deny(player));
		UseItemCallback.EVENT.register((player, level, hand) -> deny(player));
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> !FrozenMomentHooks.isFrozen(player));
	}

	private static InteractionResult deny(Player player) {
		return FrozenMomentHooks.isFrozen(player) ? InteractionResult.FAIL : InteractionResult.PASS;
	}

	public static void resyncInventory(ServerPlayer player) {
		player.containerMenu.sendAllDataToRemote();
		player.connection.send(new ClientboundSetHeldSlotPacket(player.getInventory().getSelectedSlot()));
	}
}
