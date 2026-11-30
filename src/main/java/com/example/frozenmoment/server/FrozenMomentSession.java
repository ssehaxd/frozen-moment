package com.example.frozenmoment.server;

import com.example.frozenmoment.state.FreezeState;
import com.example.frozenmoment.state.FreezeStateMachine;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.jspecify.annotations.Nullable;

final class FrozenMomentSession {
	final ServerPlayer player;
	final DeathSnapshot snapshot;
	final @Nullable DamageSource originalDamageSource;
	private final FreezeStateMachine stateMachine = new FreezeStateMachine();

	FrozenMomentSession(ServerPlayer player, DeathSnapshot snapshot, @Nullable DamageSource originalDamageSource) {
		this.player = player;
		this.snapshot = snapshot;
		this.originalDamageSource = originalDamageSource;
	}

	FreezeState state() {
		return this.stateMachine.state();
	}

	void transitionTo(FreezeState next) {
		this.stateMachine.transitionTo(next);
	}
}
