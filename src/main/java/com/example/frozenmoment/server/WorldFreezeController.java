package com.example.frozenmoment.server;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerTickRateManager;

public final class WorldFreezeController {
	public interface TickFreezeTarget {
		boolean isHoldingFreeze();

		boolean isFrozen();

		void freeze();

		void unfreeze();
	}

	private final TickFreezeTarget target;
	private boolean engaged;
	private boolean frozenBeforeEngage;

	public WorldFreezeController(TickFreezeTarget target) {
		this.target = target;
	}

	public static WorldFreezeController forServer(MinecraftServer server) {
		return new WorldFreezeController(new ServerTarget(server.tickRateManager()));
	}

	public boolean isEngaged() {
		return this.engaged;
	}

	public void engage() {
		if (this.engaged) {
			return;
		}

		this.frozenBeforeEngage = this.target.isFrozen();
		this.target.freeze();
		this.engaged = true;
	}

	public boolean enforce() {
		if (!this.engaged || this.target.isHoldingFreeze()) {
			return false;
		}

		this.target.freeze();
		return true;
	}

	public void release() {
		if (!this.engaged) {
			return;
		}

		this.engaged = false;
		if (!this.frozenBeforeEngage) {
			this.target.unfreeze();
		}
	}

	private record ServerTarget(ServerTickRateManager manager) implements TickFreezeTarget {
		@Override
		public boolean isHoldingFreeze() {
			return this.manager.isFrozen() && !this.manager.isSteppingForward() && !this.manager.isSprinting();
		}

		@Override
		public boolean isFrozen() {
			return this.manager.isFrozen();
		}

		@Override
		public void freeze() {
			if (this.manager.isSprinting()) {
				this.manager.stopSprinting();
			}

			if (this.manager.isSteppingForward()) {
				this.manager.stopStepping();
			}

			this.manager.setFrozen(true);
		}

		@Override
		public void unfreeze() {
			this.manager.setFrozen(false);
		}
	}
}
