package com.example.frozenmoment.server;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public record DeathSnapshot(
	ResourceKey<Level> dimension,
	Vec3 position,
	Vec3 eyePosition,
	float yRot,
	float xRot,
	ResourceKey<DamageType> damageType,
	Optional<UUID> causingEntity,
	Optional<UUID> directEntity,
	Optional<Vec3> sourcePosition
) {
	public static final Codec<DeathSnapshot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(DeathSnapshot::dimension),
		Vec3.CODEC.fieldOf("position").forGetter(DeathSnapshot::position),
		Vec3.CODEC.fieldOf("eye_position").forGetter(DeathSnapshot::eyePosition),
		Codec.FLOAT.fieldOf("y_rot").forGetter(DeathSnapshot::yRot),
		Codec.FLOAT.fieldOf("x_rot").forGetter(DeathSnapshot::xRot),
		ResourceKey.codec(Registries.DAMAGE_TYPE).fieldOf("damage_type").forGetter(DeathSnapshot::damageType),
		UUIDUtil.CODEC.optionalFieldOf("causing_entity").forGetter(DeathSnapshot::causingEntity),
		UUIDUtil.CODEC.optionalFieldOf("direct_entity").forGetter(DeathSnapshot::directEntity),
		Vec3.CODEC.optionalFieldOf("source_position").forGetter(DeathSnapshot::sourcePosition)
	).apply(instance, DeathSnapshot::new));

	public static DeathSnapshot capture(ServerPlayer player, DamageSource source) {
		return new DeathSnapshot(
			player.level().dimension(),
			player.position(),
			player.getEyePosition(),
			player.getYRot(),
			player.getXRot(),
			source.typeHolder().unwrapKey().orElse(DamageTypes.GENERIC),
			Optional.ofNullable(source.getEntity()).map(Entity::getUUID),
			Optional.ofNullable(source.getDirectEntity()).map(Entity::getUUID),
			Optional.ofNullable(source.sourcePositionRaw())
		);
	}

	public DamageSource restoreDamageSource(MinecraftServer server) {
		Registry<DamageType> damageTypes = server.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
		Holder<DamageType> type = damageTypes.get(this.damageType)
			.<Holder<DamageType>>map(reference -> reference)
			.orElseGet(() -> damageTypes.getOrThrow(DamageTypes.GENERIC));
		Entity causing = this.causingEntity.map(uuid -> findEntity(server, uuid)).orElse(null);
		Entity direct = this.directEntity.map(uuid -> findEntity(server, uuid)).orElse(null);

		if (causing == null && direct == null && this.sourcePosition.isPresent()) {
			return new DamageSource(type, this.sourcePosition.get());
		}

		return new DamageSource(type, direct, causing);
	}

	private static @Nullable Entity findEntity(MinecraftServer server, UUID uuid) {
		for (ServerLevel level : server.getAllLevels()) {
			Entity entity = level.getEntity(uuid);
			if (entity != null) {
				return entity;
			}
		}

		return null;
	}
}
