package com.example.frozenmoment.state;

public enum FreezeState {
	NORMAL,
	ENTERING_FREEZE,
	FROZEN,
	FINALIZING_DEATH;

	public boolean isActive() {
		return this != NORMAL;
	}
}
