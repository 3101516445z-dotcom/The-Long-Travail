package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.function.*;

public record RainMessagePacket(String key, int cooldownTicks) implements CustomPacketPayload {
        public static final Type<RainMessagePacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "rain_message_packet"));
        @Override public Type<RainMessagePacket> type() { return TYPE; }

    public RainMessagePacket(String key) {
        this(key, 0);
    }

    public static Consumer<RainMessagePacket> receiver = ignored -> {};

    public static void encode(RainMessagePacket p, FriendlyByteBuf b) {
        b.writeUtf(p.key, 128);
        b.writeVarInt(p.cooldownTicks);
    }

    public static RainMessagePacket decode(FriendlyByteBuf b) {
        return new RainMessagePacket(b.readUtf(128), b.readVarInt());
    }

    public static void handle(RainMessagePacket p, IPayloadContext supplier) {
        var c = supplier;
        c.enqueueWork(() -> receiver.accept(p));
    }
}
