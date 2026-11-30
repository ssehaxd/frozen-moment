package com.example.frozenmoment.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

final class ClientInteractionGuard {
	private ClientInteractionGuard() {
	}

	static void onStartClientTick(Minecraft minecraft) {
		if (!FrozenMomentClientState.isActive()) {
			return;
		}

		Options options = minecraft.options;
		suppress(options.keyAttack);
		suppress(options.keyUse);
		suppress(options.keyPickItem);
		suppress(options.keyDrop);
		suppress(options.keyInventory);
		suppress(options.keySwapOffhand);
		suppress(options.keySaveHotbarActivator);
		suppress(options.keyLoadHotbarActivator);
		for (KeyMapping hotbarKey : options.keyHotbarSlots) {
			suppress(hotbarKey);
		}
	}

	private static void suppress(KeyMapping key) {
		while (key.consumeClick()) {
		}

		key.setDown(false);
	}
}
