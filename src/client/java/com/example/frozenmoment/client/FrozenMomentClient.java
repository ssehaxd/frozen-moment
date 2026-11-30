package com.example.frozenmoment.client;

import com.example.frozenmoment.FrozenMomentHooks;
import com.example.frozenmoment.network.FrozenStatePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class FrozenMomentClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FrozenMomentHooks.setClientCheck(FrozenMomentClientState::isFrozenEntity);
		ClientPlayNetworking.registerGlobalReceiver(FrozenStatePayload.TYPE, (payload, context) -> FrozenMomentClientState.apply(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> FrozenMomentClientState.reset());
		ClientTickEvents.START_CLIENT_TICK.register(ClientInteractionGuard::onStartClientTick);
		FrozenMomentHud.register();
	}
}
