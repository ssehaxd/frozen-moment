package com.example.frozenmoment.state;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class FreezeStateMachine {
	private static final Map<FreezeState, Set<FreezeState>> TRANSITIONS = new EnumMap<>(FreezeState.class);

	static {
		TRANSITIONS.put(FreezeState.NORMAL, EnumSet.of(FreezeState.ENTERING_FREEZE));
		TRANSITIONS.put(FreezeState.ENTERING_FREEZE, EnumSet.of(FreezeState.FROZEN, FreezeState.FINALIZING_DEATH, FreezeState.NORMAL));
		TRANSITIONS.put(FreezeState.FROZEN, EnumSet.of(FreezeState.FINALIZING_DEATH));
		TRANSITIONS.put(FreezeState.FINALIZING_DEATH, EnumSet.of(FreezeState.NORMAL));
	}

	private FreezeState state = FreezeState.NORMAL;

	public FreezeState state() {
		return this.state;
	}

	public boolean canTransitionTo(FreezeState next) {
		return TRANSITIONS.get(this.state).contains(next);
	}

	public void transitionTo(FreezeState next) {
		if (!this.canTransitionTo(next)) {
			throw new IllegalStateException("Illegal frozen moment transition " + this.state + " -> " + next);
		}

		this.state = next;
	}
}
