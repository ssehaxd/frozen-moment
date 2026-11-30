package com.example.frozenmoment;

import com.example.frozenmoment.command.FrozenMomentCommands;
import com.example.frozenmoment.network.FrozenMomentNetworking;
import com.example.frozenmoment.server.FrozenMomentManager;
import com.example.frozenmoment.server.InteractionGuard;
import com.example.frozenmoment.server.PendingDeathStorage;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FrozenMoment implements ModInitializer {
	public static final String MOD_ID = "frozenmoment";
	public static final Logger LOGGER = LoggerFactory.getLogger("Frozen Moment");

	@Override
	public void onInitialize() {
		FrozenMomentNetworking.registerPayloads();
		PendingDeathStorage.register();
		FrozenMomentManager.registerEvents();
		InteractionGuard.register();
		FrozenMomentCommands.register();
		LOGGER.info("Initialized");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
