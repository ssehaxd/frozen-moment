package com.example.frozenmoment.client.camera;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FreeCameraMathTest {
	private static final double EPSILON = 1.0E-9;

	@Test
	void turnMatchesVanillaSensitivityAndClampsPitch() {
		float[] rotation = FreeCameraMath.turn(10.0F, 0.0F, 100.0, 100.0);
		assertEquals(25.0F, rotation[0], 1.0E-4F);
		assertEquals(15.0F, rotation[1], 1.0E-4F);

		assertEquals(90.0F, FreeCameraMath.turn(0.0F, 80.0F, 0.0, 1000.0)[1]);
		assertEquals(-90.0F, FreeCameraMath.turn(0.0F, -80.0F, 0.0, -1000.0)[1]);
	}

	@Test
	void yawIsNotWrappedOrClamped() {
		assertEquals(370.0F, FreeCameraMath.turn(360.0F, 0.0F, 10.0 / FreeCameraMath.MOUSE_SENSITIVITY, 0.0)[0], 1.0E-3F);
	}

	@Test
	void forwardFollowsVanillaYawConvention() {
		assertArrayEquals(new double[] {0.0, 0.0, 5.0}, FreeCameraMath.targetVelocity(1, 0, 0, 0.0F, 5.0), EPSILON);
		assertArrayEquals(new double[] {-5.0, 0.0, 0.0}, FreeCameraMath.targetVelocity(1, 0, 0, 90.0F, 5.0), 1.0E-6);
	}

	@Test
	void positiveStrafeIsLeft() {
		assertArrayEquals(new double[] {5.0, 0.0, 0.0}, FreeCameraMath.targetVelocity(0, 1, 0, 0.0F, 5.0), EPSILON);
	}

	@Test
	void diagonalIsNotFaster() {
		double[] velocity = FreeCameraMath.targetVelocity(1, 1, 0, 37.0F, 5.0);
		assertEquals(5.0, Math.hypot(velocity[0], velocity[2]), EPSILON);
	}

	@Test
	void verticalIsIndependentOfYaw() {
		assertArrayEquals(new double[] {0.0, -5.0, 0.0}, FreeCameraMath.targetVelocity(0, 0, -1, 123.0F, 5.0), EPSILON);
	}

	@Test
	void approachIsFrameRateIndependent() {
		double oneStep = FreeCameraMath.approach(0.0, 10.0, 0.1, 10.0);
		double twoSteps = FreeCameraMath.approach(FreeCameraMath.approach(0.0, 10.0, 0.05, 10.0), 10.0, 0.05, 10.0);
		assertEquals(oneStep, twoSteps, EPSILON);
	}

	@Test
	void approachDoesNotOvershootOrMoveWithoutTime() {
		assertEquals(3.0, FreeCameraMath.approach(3.0, 10.0, 0.0, 10.0), EPSILON);
		assertEquals(3.0, FreeCameraMath.approach(3.0, 10.0, -1.0, 10.0), EPSILON);
		double settled = FreeCameraMath.approach(0.0, 10.0, 60.0, 10.0);
		assertEquals(10.0, settled, 1.0E-6);
	}
}
