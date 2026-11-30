package com.example.frozenmoment.network;

import com.example.frozenmoment.FrozenMoment;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

public record FrozenStatePayload(boolean active, Vec3 cameraPosition, float yRot, float xRot) implements CustomPacketPayload {
	public static final Type<FrozenStatePayload> TYPE = new Type<>(FrozenMoment.id("frozen_state"));
	public static final StreamCodec<ByteBuf, FrozenStatePayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.BOOL, FrozenStatePayload::active,
		Vec3.STREAM_CODEC, FrozenStatePayload::cameraPosition,
		ByteBufCodecs.FLOAT, FrozenStatePayload::yRot,
		ByteBufCodecs.FLOAT, FrozenStatePayload::xRot,
		FrozenStatePayload::new
	);
	public static final FrozenStatePayload STOP = new FrozenStatePayload(false, Vec3.ZERO, 0.0F, 0.0F);

	public static FrozenStatePayload start(Vec3 cameraPosition, float yRot, float xRot) {
		return new FrozenStatePayload(true, cameraPosition, yRot, xRot);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
