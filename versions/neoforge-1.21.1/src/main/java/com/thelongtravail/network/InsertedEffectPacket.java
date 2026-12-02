package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;
import java.util.function.Consumer;


// 服务端明确植入的效果快照，客户端按实体身份接收。
public record InsertedEffectPacket(
        ResourceLocation dimension, int id, UUID uuid, CompoundTag effect) implements CustomPacketPayload {
        public static final Type<InsertedEffectPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "inserted_effect_packet"));
        @Override public Type<InsertedEffectPacket> type() { return TYPE; }

    public static Consumer<InsertedEffectPacket> receiver = packet -> {};

    public static void encode(InsertedEffectPacket packet, FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(packet.dimension);
        buffer.writeVarInt(packet.id);
        buffer.writeUUID(packet.uuid);
        buffer.writeNbt(packet.effect);
    }

    public static InsertedEffectPacket decode(FriendlyByteBuf buffer) {
        return new InsertedEffectPacket(
                buffer.readResourceLocation(),
                buffer.readVarInt(),
                buffer.readUUID(),
                buffer.readNbt());
    }

    public static void handle(
            InsertedEffectPacket packet, IPayloadContext supplier) {
        var context = supplier;
        context.enqueueWork(() -> receiver.accept(packet));
    }
}
