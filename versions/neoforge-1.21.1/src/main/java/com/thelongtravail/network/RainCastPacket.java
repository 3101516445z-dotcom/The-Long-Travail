package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.thelongtravail.abyss.rain.RainEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record RainCastPacket() implements CustomPacketPayload {
        public static final Type<RainCastPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "rain_cast_packet"));
        @Override public Type<RainCastPacket> type() { return TYPE; }

    public static void encode(RainCastPacket p, FriendlyByteBuf b) {}

    public static RainCastPacket decode(FriendlyByteBuf b) {
        return new RainCastPacket();
    }

    public static void handle(RainCastPacket p, IPayloadContext supplier) {
        var c = supplier;
        var sender = ((net.minecraft.server.level.ServerPlayer) c.player());
        var connection = c.connection();
        c.enqueueWork(
                () -> {
                    if (sender == null
                            || !connection.isConnected()
                            || sender.isRemoved()
                            || sender.connection == null
                            || sender.connection != connection.getPacketListener()
                            || sender.connection.player != sender
                            || sender.serverLevel()
                                            .getServer()
                                            .getPlayerList()
                                            .getPlayer(sender.getUUID())
                                    != sender) return;
                    RainEvents.cast(sender);
                });
    }
}
