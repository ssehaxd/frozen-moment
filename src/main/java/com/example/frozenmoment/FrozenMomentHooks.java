package com.example.frozenmoment;

import com.example.frozenmoment.server.FrozenMomentManager;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;

public final class FrozenMomentHooks {
	private static volatile Predicate<Entity> clientCheck = entity -> false;

	private FrozenMomentHooks() {
	}

	public static void setClientCheck(Predicate<Entity> check) {
		clientCheck = check;
	}

	public static boolean isFrozen(Entity entity) {
		return entity.level().isClientSide() ? clientCheck.test(entity) : FrozenMomentManager.isFrozenEntity(entity);
	}
}
