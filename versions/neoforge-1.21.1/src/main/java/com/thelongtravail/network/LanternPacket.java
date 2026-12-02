package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.UUID;
import java.util.function.Consumer;


public record LanternPacket(ResourceLocation dimension, UUID player, boolean active) implements CustomPacketPayload {
        public static final Type<LanternPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "lantern_packet"));
        @Override public Type<LanternPacket> type() { return TYPE; }

    public static Consumer<LanternPacket> receiver = p -> {};

    public static void encode(LanternPacket p, FriendlyByteBuf b) {
        b.writeResourceLocation(p.dimension);
        b.writeUUID(p.player);
        b.writeBoolean(p.active);
    }

    public static LanternPacket decode(FriendlyByteBuf b) {
        return new LanternPacket(b.readResourceLocation(), b.readUUID(), b.readBoolean());
    }

    public static void handle(LanternPacket p, IPayloadContext supplier) {
        var context = supplier;
        context.enqueueWork(() -> receiver.accept(p));
    }
}
