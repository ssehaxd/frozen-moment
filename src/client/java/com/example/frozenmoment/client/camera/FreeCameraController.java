package com.example.frozenmoment.client.camera;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class FreeCameraController {
	public static final FreeCameraController INSTANCE = new FreeCameraController();

	private static final double WALK_SPEED = 5.0;
	private static final double SPRINT_MULTIPLIER = 2.5;
	private static final double ACCELERATION_RATE = 10.0;
	private static final double HALF_SIZE = 0.3;
	private static final double MAX_FRAME_SECONDS = 0.1;
	private static final int VERTICAL_MARGIN = 128;
	private static final double BODY_MARGIN = 0.1;

	private volatile boolean active;
	private Vec3 position = Vec3.ZERO;
	private float yRot;
	private float xRot;
	private double velocityX;
	private double velocityY;
	private double velocityZ;
	private long lastFrameNanos;

	private FreeCameraController() {
	}

	public void start(Vec3 eyePosition, float yRot, float xRot) {
		this.position = eyePosition;
		this.yRot = yRot;
		this.xRot = xRot;
		this.velocityX = 0.0;
		this.velocityY = 0.0;
		this.velocityZ = 0.0;
		this.lastFrameNanos = 0L;
		this.active = true;
	}

	public void stop() {
		this.active = false;
	}

	public boolean isActive() {
		return this.active;
	}

	public Vec3 position() {
		return this.position;
	}

	public float yRot() {
		return this.yRot;
	}

	public float xRot() {
		return this.xRot;
	}

	public boolean isInsideBody(Entity entity) {
		return entity.getBoundingBox().inflate(BODY_MARGIN).contains(this.position);
	}

	public void turn(double mouseX, double mouseY) {
		float[] rotation = FreeCameraMath.turn(this.yRot, this.xRot, mouseX, mouseY);
		this.yRot = rotation[0];
		this.xRot = rotation[1];
	}

	public void update(Minecraft minecraft) {
		long now = System.nanoTime();
		double deltaSeconds = this.lastFrameNanos == 0L ? 0.0 : Math.min((now - this.lastFrameNanos) / 1.0E9, MAX_FRAME_SECONDS);
		this.lastFrameNanos = now;
		ClientLevel level = minecraft.level;
		if (level == null || minecraft.isPaused() || deltaSeconds <= 0.0) {
			return;
		}

		double[] target = this.targetVelocity(minecraft);
		this.velocityX = FreeCameraMath.approach(this.velocityX, target[0], deltaSeconds, ACCELERATION_RATE);
		this.velocityY = FreeCameraMath.approach(this.velocityY, target[1], deltaSeconds, ACCELERATION_RATE);
		this.velocityZ = FreeCameraMath.approach(this.velocityZ, target[2], deltaSeconds, ACCELERATION_RATE);

		Vec3 motion = new Vec3(this.velocityX * deltaSeconds, this.velocityY * deltaSeconds, this.velocityZ * deltaSeconds);
		if (motion.lengthSqr() < 1.0E-12) {
			return;
		}

		this.move(level, motion);
	}

	private double[] targetVelocity(Minecraft minecraft) {
		if (minecraft.screen != null) {
			return new double[3];
		}

		Options options = minecraft.options;
		float forward = axis(options.keyUp.isDown(), options.keyDown.isDown());
		float strafe = axis(options.keyLeft.isDown(), options.keyRight.isDown());
		float vertical = axis(options.keyJump.isDown(), options.keyShift.isDown());
		double speed = options.keySprint.isDown() ? WALK_SPEED * SPRINT_MULTIPLIER : WALK_SPEED;
		return FreeCameraMath.targetVelocity(forward, strafe, vertical, this.yRot, speed);
	}

	private void move(ClientLevel level, Vec3 motion) {
		AABB box = AABB.ofSize(this.position, HALF_SIZE * 2.0, HALF_SIZE * 2.0, HALF_SIZE * 2.0);
		Vec3 allowed = level.noCollision(box) ? Entity.collideBoundingBox(null, motion, box, level, List.of()) : motion;
		if (allowed.x != motion.x) {
			this.velocityX = 0.0;
		}

		if (allowed.y != motion.y) {
			this.velocityY = 0.0;
		}

		if (allowed.z != motion.z) {
			this.velocityZ = 0.0;
		}

		Vec3 next = this.position.add(allowed);
		if (canEnter(level, next)) {
			this.position = next;
		} else {
			this.velocityX = 0.0;
			this.velocityY = 0.0;
			this.velocityZ = 0.0;
		}
	}

	private static boolean canEnter(ClientLevel level, Vec3 position) {
		return level.hasChunk(SectionPos.blockToSectionCoord(position.x), SectionPos.blockToSectionCoord(position.z))
			&& level.getWorldBorder().isWithinBounds(position.x, position.z)
			&& position.y >= level.getMinY() - VERTICAL_MARGIN
			&& position.y <= level.getMaxY() + VERTICAL_MARGIN;
	}

	private static float axis(boolean positive, boolean negative) {
		return (positive ? 1.0F : 0.0F) - (negative ? 1.0F : 0.0F);
	}
}
