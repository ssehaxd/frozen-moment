package com.example.frozenmoment.client.camera;

public final class FreeCameraMath {
	public static final float MOUSE_SENSITIVITY = 0.15F;
	public static final float MAX_PITCH = 90.0F;

	private FreeCameraMath() {
	}

	public static float[] turn(float yRot, float xRot, double mouseX, double mouseY) {
		float newYRot = yRot + (float) mouseX * MOUSE_SENSITIVITY;
		float newXRot = clamp(xRot + (float) mouseY * MOUSE_SENSITIVITY, -MAX_PITCH, MAX_PITCH);
		return new float[] {newYRot, newXRot};
	}

	public static double[] targetVelocity(float forward, float strafe, float vertical, float yRotDegrees, double speed) {
		double horizontal = Math.sqrt(forward * forward + strafe * strafe);
		double f = forward;
		double s = strafe;
		if (horizontal > 1.0) {
			f /= horizontal;
			s /= horizontal;
		}

		double yaw = Math.toRadians(yRotDegrees);
		double sin = Math.sin(yaw);
		double cos = Math.cos(yaw);
		return new double[] {(s * cos - f * sin) * speed, vertical * speed, (f * cos + s * sin) * speed};
	}

	public static double approach(double current, double target, double deltaSeconds, double rate) {
		double alpha = 1.0 - Math.exp(-rate * Math.max(0.0, deltaSeconds));
		return current + (target - current) * alpha;
	}

	private static float clamp(float value, float min, float max) {
		return Math.max(min, Math.min(max, value));
	}
}
