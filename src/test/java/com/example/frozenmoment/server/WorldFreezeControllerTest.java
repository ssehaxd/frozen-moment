package com.example.frozenmoment.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WorldFreezeControllerTest {
	private static final class FakeTicks implements WorldFreezeController.TickFreezeTarget {
		boolean frozen;
		boolean stepping;
		int freezeCalls;
		int unfreezeCalls;

		@Override
		public boolean isHoldingFreeze() {
			return this.frozen && !this.stepping;
		}

		@Override
		public boolean isFrozen() {
			return this.frozen;
		}

		@Override
		public void freeze() {
			this.frozen = true;
			this.stepping = false;
			this.freezeCalls++;
		}

		@Override
		public void unfreeze() {
			this.frozen = false;
			this.unfreezeCalls++;
		}
	}

	@Test
	void freezesAndRestoresNormalTime() {
		FakeTicks ticks = new FakeTicks();
		WorldFreezeController controller = new WorldFreezeController(ticks);

		controller.engage();
		assertTrue(ticks.frozen);
		assertTrue(controller.isEngaged());

		controller.release();
		assertFalse(ticks.frozen);
		assertFalse(controller.isEngaged());
	}

	@Test
	void keepsAManualFreeze() {
		FakeTicks ticks = new FakeTicks();
		ticks.frozen = true;
		WorldFreezeController controller = new WorldFreezeController(ticks);

		controller.engage();
		controller.release();

		assertTrue(ticks.frozen);
		assertEquals(0, ticks.unfreezeCalls);
	}

	@Test
	void restoresTheFreezeWhenLiftedExternally() {
		FakeTicks ticks = new FakeTicks();
		WorldFreezeController controller = new WorldFreezeController(ticks);
		controller.engage();

		ticks.frozen = false;
		assertTrue(controller.enforce());
		assertTrue(ticks.frozen);

		ticks.stepping = true;
		assertTrue(controller.enforce());
		assertFalse(ticks.stepping);

		assertFalse(controller.enforce(), "nothing to restore");
	}

	@Test
	void doesNothingWhenNotEngaged() {
		FakeTicks ticks = new FakeTicks();
		WorldFreezeController controller = new WorldFreezeController(ticks);

		assertFalse(controller.enforce());
		controller.release();

		assertEquals(0, ticks.freezeCalls);
		assertEquals(0, ticks.unfreezeCalls);
	}

	@Test
	void engageAndReleaseAreIdempotent() {
		FakeTicks ticks = new FakeTicks();
		WorldFreezeController controller = new WorldFreezeController(ticks);

		controller.engage();
		controller.engage();
		controller.release();
		controller.release();

		assertEquals(1, ticks.freezeCalls);
		assertEquals(1, ticks.unfreezeCalls);
	}
}
