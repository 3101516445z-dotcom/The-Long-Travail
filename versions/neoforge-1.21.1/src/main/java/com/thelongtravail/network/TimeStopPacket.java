package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.thelongtravail.boundless.timestop.TimeStopSync;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.*;
import java.util.function.*;

public record TimeStopPacket(ResourceLocation dimension, List<View> fields) implements CustomPacketPayload {
        public static final Type<TimeStopPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "time_stop_packet"));
        @Override public Type<TimeStopPacket> type() { return TYPE; }

    public static final int MAX_FIELDS = 4096, MAX_ALLIES = 4096;
    public static final double MAX_RADIUS = 128;

    public record View(long id, Vec3 center, double radius, Set<UUID> allies) {
        public boolean contains(Vec3 position) {
            return center.distanceToSqr(position) <= radius * radius;
        }
    }

    public static Consumer<TimeStopPacket> receiver = packet -> {};
    public static Predicate<Entity> clientFrozen = entity -> false;
    public static BiFunction<Entity, Vec3, Vec3> clientClip = (entity, delta) -> delta;
    public static BiPredicate<Level, BlockPos> clientBlock = (level, position) -> false;

    public static void encode(TimeStopPacket packet, FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(packet.dimension);
        buffer.writeVarInt(packet.fields.size());
        for (View field : packet.fields) {
            buffer.writeLong(field.id);
            buffer.writeDouble(field.center.x);
            buffer.writeDouble(field.center.y);
            buffer.writeDouble(field.center.z);
            buffer.writeDouble(field.radius);
            buffer.writeCollection(field.allies, (buf, uuid) -> buf.writeUUID(uuid));
        }
    }

    public static TimeStopPacket decode(FriendlyByteBuf buffer) {
        ResourceLocation dimension = buffer.readResourceLocation();
        int count = buffer.readVarInt();
        if (count < 0 || count > MAX_FIELDS)
            throw new IllegalArgumentException("time stop field count");
        List<View> fields = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            long id = buffer.readLong();
            Vec3 center = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
            double radius = buffer.readDouble();
            int alliesCount = buffer.readVarInt();
            if (alliesCount < 0
                    || alliesCount > MAX_ALLIES
                    || !Double.isFinite(center.lengthSqr())
                    || !Double.isFinite(radius)
                    || radius <= 0
                    || radius > MAX_RADIUS) throw new IllegalArgumentException("time stop field");
            Set<UUID> allies = new HashSet<>();
            for (int k = 0; k < alliesCount; k++) allies.add(buffer.readUUID());
            fields.add(new View(id, center, radius, Set.copyOf(allies)));
        }
        return new TimeStopPacket(dimension, List.copyOf(fields));
    }

    public static void handle(TimeStopPacket packet, IPayloadContext supplier) {
        var context = supplier;
        context.enqueueWork(() -> receiver.accept(packet));
    }

    public static void send(ServerLevel level) {
        TimeStopSync.send(level);
    }
}
