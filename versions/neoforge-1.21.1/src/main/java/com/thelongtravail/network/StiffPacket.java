package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record StiffPacket(int remaining) implements CustomPacketPayload {
        public static final Type<StiffPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "stiff_packet"));
        @Override public Type<StiffPacket> type() { return TYPE; }

    public static java.util.function.Consumer<StiffPacket> receiver = packet -> {};
}
