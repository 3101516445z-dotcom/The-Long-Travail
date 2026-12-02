package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;

public record ExecutionTerminationPacket(
        ResourceLocation dimension, int id, UUID uuid, long expires, long limit) implements CustomPacketPayload {
        public static final Type<ExecutionTerminationPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "execution_termination_packet"));
        @Override public Type<ExecutionTerminationPacket> type() { return TYPE; }

    public static java.util.function.Consumer<ExecutionTerminationPacket> receiver = packet -> {};
}
