package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Consumer;


// 类型以服务端为准，不接受客户端指定的类型。
public record AbundanceModePacket(int mode) implements CustomPacketPayload {
        public static final Type<AbundanceModePacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "abundance_mode_packet"));
        @Override public Type<AbundanceModePacket> type() { return TYPE; }

    public static Consumer<Integer> receiver = mode -> {};

    public static void encode(AbundanceModePacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.mode());
    }

    public static AbundanceModePacket decode(FriendlyByteBuf buffer) {
        return new AbundanceModePacket(buffer.readVarInt());
    }

    public static void handle(AbundanceModePacket packet, IPayloadContext supplier) {
        var context = supplier;
        context.enqueueWork(
                () -> receiver.accept(packet.mode() >= 0 && packet.mode() < 3 ? packet.mode() : 0));
    }
}
