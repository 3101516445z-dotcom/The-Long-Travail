package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.thelongtravail.underworld.BookRevival;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.UUID;
import java.util.function.*;

public record UnderworldPacket(UUID death, boolean available) implements CustomPacketPayload {
        public static final Type<UnderworldPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "underworld_packet"));
        @Override public Type<UnderworldPacket> type() { return TYPE; }

    public static Consumer<UnderworldPacket> receiver = p -> {};

    public static void encode(UnderworldPacket p, FriendlyByteBuf b) {
        b.writeUUID(p.death);
        b.writeBoolean(p.available);
    }

    public static UnderworldPacket decode(FriendlyByteBuf b) {
        return new UnderworldPacket(b.readUUID(), b.readBoolean());
    }

    public static void handle(UnderworldPacket p, IPayloadContext c) {
        var ctx = c;
        ctx.enqueueWork(() -> receiver.accept(p));
    }

    public static void send(ServerPlayer p, UUID id, boolean available) {
        if (p.connection != null)
            TravailNetwork.sendUnderworld(p, new UnderworldPacket(id, available));
    }

    public record Request(UUID death) implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "underworld_packet_request"));
        @Override public Type<Request> type() { return TYPE; }

        public static void encode(Request p, FriendlyByteBuf b) {
            b.writeUUID(p.death);
        }

        public static Request decode(FriendlyByteBuf b) {
            return new Request(b.readUUID());
        }

        public static void handle(Request p, IPayloadContext c) {
            var ctx = c;
            ctx.enqueueWork(
                    () -> {
                        if (((net.minecraft.server.level.ServerPlayer) ctx.player()) != null) BookRevival.request(((net.minecraft.server.level.ServerPlayer) ctx.player()), p.death);
                    });
        }
    }
}
