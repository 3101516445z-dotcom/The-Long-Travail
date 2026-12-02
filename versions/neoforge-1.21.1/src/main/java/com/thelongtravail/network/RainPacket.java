package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.thelongtravail.abyss.rain.RainState;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;


public record RainPacket(
        int playerId,
        boolean weather,
        boolean dry,
        boolean snow,
        float speed,
        boolean fire,
        List<Component> eki,
        List<Component> tokaido) implements CustomPacketPayload {
        public static final Type<RainPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "rain_packet"));
        @Override public Type<RainPacket> type() { return TYPE; }

    private static final StreamCodec<RegistryFriendlyByteBuf, List<Component>> TEXT_LIST =
            ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list());

    public static void encode(RainPacket p, RegistryFriendlyByteBuf b) {
        b.writeVarInt(p.playerId);
        b.writeBoolean(p.weather);
        b.writeBoolean(p.dry);
        b.writeBoolean(p.snow);
        b.writeFloat(p.speed);
        b.writeBoolean(p.fire);
        // 保留旧正文列表的协议位置；当前正文由客户端读取同步配置生成，列表保持为空。
        TEXT_LIST.encode(b, p.eki);
        TEXT_LIST.encode(b, p.tokaido);
        // 保留末尾槽位列表的编码布局。
        b.writeVarInt(1);
        b.writeUtf(RainState.DECLARED_SLOT);
    }

    public static RainPacket decode(RegistryFriendlyByteBuf b) {
        var packet =
                new RainPacket(
                        b.readVarInt(),
                        b.readBoolean(),
                        b.readBoolean(),
                        b.readBoolean(),
                        b.readFloat(),
                        b.readBoolean(),
                        TEXT_LIST.decode(b),
                        TEXT_LIST.decode(b));
        b.readList(buf -> buf.readUtf(128));
        return packet;
    }

    public static void handle(RainPacket p, IPayloadContext supplier) {
        var c = supplier;
        c.enqueueWork(
                () -> {
                    RainState.clientPlayerId = p.playerId;
                    RainState.clientWeather = p.weather;
                    RainState.clientDry = p.dry;
                    RainState.clientSnow = p.snow;
                    RainState.clientSpeed = p.speed;
                    RainState.clientFire = p.fire;
                });
    }
}
