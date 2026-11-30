package com.example.frozenmoment.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FreezeStateMachineTest {
	@Test
	void startsNormal() {
		FreezeStateMachine machine = new FreezeStateMachine();
		assertEquals(FreezeState.NORMAL, machine.state());
		assertFalse(machine.state().isActive());
	}

	@Test
	void fullCycle() {
		FreezeStateMachine machine = new FreezeStateMachine();
		machine.transitionTo(FreezeState.ENTERING_FREEZE);
		machine.transitionTo(FreezeState.FROZEN);
		machine.transitionTo(FreezeState.FINALIZING_DEATH);
		machine.transitionTo(FreezeState.NORMAL);
		assertEquals(FreezeState.NORMAL, machine.state());
	}

	@Test
	void everyStateExceptNormalIsActive() {
		for (FreezeState state : FreezeState.values()) {
			assertEquals(state != FreezeState.NORMAL, state.isActive(), state.name());
		}
	}

	@Test
	void cannotReenterFreezeWhileFrozen() {
		FreezeStateMachine machine = frozen();
		assertFalse(machine.canTransitionTo(FreezeState.ENTERING_FREEZE));
		assertThrows(IllegalStateException.class, () -> machine.transitionTo(FreezeState.ENTERING_FREEZE));
		assertEquals(FreezeState.FROZEN, machine.state());
	}

	@Test
	void cannotFinalizeTwice() {
		FreezeStateMachine machine = frozen();
		machine.transitionTo(FreezeState.FINALIZING_DEATH);
		assertThrows(IllegalStateException.class, () -> machine.transitionTo(FreezeState.FINALIZING_DEATH));
	}

	@Test
	void frozenMomentCannotBeCancelledWithoutDying() {
		assertFalse(frozen().canTransitionTo(FreezeState.NORMAL));
	}

	@Test
	void cannotSkipStraightToFrozenOrDeath() {
		FreezeStateMachine machine = new FreezeStateMachine();
		assertFalse(machine.canTransitionTo(FreezeState.FROZEN));
		assertFalse(machine.canTransitionTo(FreezeState.FINALIZING_DEATH));
	}

	@Test
	void failedEntryCanFallBackToVanillaOrImmediateDeath() {
		FreezeStateMachine aborted = new FreezeStateMachine();
		aborted.transitionTo(FreezeState.ENTERING_FREEZE);
		assertTrue(aborted.canTransitionTo(FreezeState.NORMAL));
		assertTrue(aborted.canTransitionTo(FreezeState.FINALIZING_DEATH));
	}

	private static FreezeStateMachine frozen() {
		FreezeStateMachine machine = new FreezeStateMachine();
		machine.transitionTo(FreezeState.ENTERING_FREEZE);
		machine.transitionTo(FreezeState.FROZEN);
		return machine;
	}
}
