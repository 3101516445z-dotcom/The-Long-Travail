package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.thelongtravail.abyss.abundance.LiquefiedAbundance;

import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;



// 仅取消发送者的转换，不接收奖励或已蓄力时间参数。
public record AbundanceCancelPacket() implements CustomPacketPayload {
        public static final Type<AbundanceCancelPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "abundance_cancel_packet"));
        @Override public Type<AbundanceCancelPacket> type() { return TYPE; }

    public static void encode(AbundanceCancelPacket packet, FriendlyByteBuf buffer) {}

    public static AbundanceCancelPacket decode(FriendlyByteBuf buffer) {
        return new AbundanceCancelPacket();
    }

    public static void handle(
            AbundanceCancelPacket packet, IPayloadContext supplier) {
        var context = supplier;
        context.enqueueWork(
                () -> {
                    var player = ((net.minecraft.server.level.ServerPlayer) context.player());
                    if (player != null) LiquefiedAbundance.cancel(player);
                });
    }
}
