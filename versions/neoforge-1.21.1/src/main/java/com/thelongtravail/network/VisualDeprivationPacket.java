package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record VisualDeprivationPacket(
        int remaining, int total, boolean immediate, boolean progress) implements CustomPacketPayload {
        public static final Type<VisualDeprivationPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "visual_deprivation_packet"));
        @Override public Type<VisualDeprivationPacket> type() { return TYPE; }

    public VisualDeprivationPacket(int remaining, int total, boolean immediate) {
        this(remaining, total, immediate, false);
    }

    public static java.util.function.Consumer<VisualDeprivationPacket> receiver = packet -> {};
}
