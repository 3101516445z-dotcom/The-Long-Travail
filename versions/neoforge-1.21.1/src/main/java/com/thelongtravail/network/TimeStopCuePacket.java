package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import java.util.function.Consumer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TimeStopCuePacket(ResourceLocation dimension, Vec3 position) implements CustomPacketPayload {
        public static final Type<TimeStopCuePacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "time_stop_cue_packet"));
        @Override public Type<TimeStopCuePacket> type() { return TYPE; }

    public static Consumer<TimeStopCuePacket> receiver = packet -> {};

    public static void encode(TimeStopCuePacket packet, FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(packet.dimension);
        buffer.writeDouble(packet.position.x);
        buffer.writeDouble(packet.position.y);
        buffer.writeDouble(packet.position.z);
    }

    public static TimeStopCuePacket decode(FriendlyByteBuf buffer) {
        ResourceLocation dimension = buffer.readResourceLocation();
        Vec3 position = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        if (!Double.isFinite(position.lengthSqr())) {
            throw new IllegalArgumentException("Invalid time stop cue position");
        }
        return new TimeStopCuePacket(dimension, position);
    }

    public static void handle(TimeStopCuePacket packet, IPayloadContext supplier) {
        var context = supplier;
        context.enqueueWork(() -> receiver.accept(packet));
    }
}
