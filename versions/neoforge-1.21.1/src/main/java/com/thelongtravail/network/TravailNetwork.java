package com.thelongtravail.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.boundless.dream.DreamState;
import com.thelongtravail.journey.PlayerJourneyData;
import com.thelongtravail.runtime.player.PlayerCooldowns;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Map;


public final class TravailNetwork {
    private static final String PROTOCOL =
            "27-items-" + com.thelongtravail.config.ItemRegistrationConfig.signature();


    public static void cancelAbundance() {
        PacketDistributor.sendToServer(new AbundanceCancelPacket());
    }

    public static void syncAbundance(ServerPlayer player, int mode) {
        PacketDistributor.sendToPlayer(player, new AbundanceModePacket(mode));
    }

    public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(PROTOCOL);
        registrar.playToClient(
                InsertedEffectPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(InsertedEffectPacket::encode, InsertedEffectPacket::decode),
                InsertedEffectPacket::handle);
        registrar.playToClient(
                AbundanceModePacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(AbundanceModePacket::encode, AbundanceModePacket::decode),
                AbundanceModePacket::handle);
        registrar.playToServer(
                AbundanceCancelPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(AbundanceCancelPacket::encode, AbundanceCancelPacket::decode),
                AbundanceCancelPacket::handle);
        registrar.playToClient(
                PrinceFlightPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(PrinceFlightPacket::encode, PrinceFlightPacket::decode),
                (packet, supplier) -> {
                    var context = supplier;
                    var connection = context.connection();
                    context.enqueueWork(
                            () -> PrinceFlightPacket.receiver.accept(packet, connection));
                });
        registrar.playToClient(
                ExecutionTerminationPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember((packet, buffer) -> {
                    buffer.writeResourceLocation(packet.dimension());
                    buffer.writeVarInt(packet.id());
                    buffer.writeUUID(packet.uuid());
                    buffer.writeLong(packet.expires());
                    buffer.writeLong(packet.limit());
                }, buffer ->
                        new ExecutionTerminationPacket(
                                buffer.readResourceLocation(),
                                buffer.readVarInt(),
                                buffer.readUUID(),
                                buffer.readLong(),
                                buffer.readLong())),
                (packet, supplier) -> {
                    var context = supplier;
                    context.enqueueWork(() -> ExecutionTerminationPacket.receiver.accept(packet));
                });
        registrar.playToClient(
                TimeStopCuePacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(TimeStopCuePacket::encode, TimeStopCuePacket::decode),
                TimeStopCuePacket::handle);
        registrar.playToClient(
                UnderworldPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(UnderworldPacket::encode, UnderworldPacket::decode),
                UnderworldPacket::handle);
        registrar.playToClient(
                BoundlessPacket.Message.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(BoundlessPacket.Message::encode, BoundlessPacket.Message::decode),
                BoundlessPacket.Message::handle);
        registrar.playToServer(
                UnderworldPacket.Request.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(UnderworldPacket.Request::encode, UnderworldPacket.Request::decode),
                UnderworldPacket.Request::handle);
        registrar.playToClient(
                LanternPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(LanternPacket::encode, LanternPacket::decode),
                LanternPacket::handle);
        registrar.playToServer(
                BoundlessPacket.Cast.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(BoundlessPacket.Cast::encode, BoundlessPacket.Cast::decode),
                BoundlessPacket.Cast::handle);
        registrar.playToClient(
                BoundlessPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(BoundlessPacket::encode, BoundlessPacket::decode),
                BoundlessPacket::handle);
        registrar.playToClient(
                TimeStopPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(TimeStopPacket::encode, TimeStopPacket::decode),
                TimeStopPacket::handle);
        registrar.playToClient(
                StiffPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember((packet, buffer) -> buffer.writeVarInt(packet.remaining()), buffer -> new StiffPacket(buffer.readVarInt())),
                (packet, supplier) -> {
                    var context = supplier;
                    context.enqueueWork(() -> StiffPacket.receiver.accept(packet));
                });
        registrar.playToClient(
                RainPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(RainPacket::encode, RainPacket::decode),
                RainPacket::handle);
        registrar.playToServer(
                RainCastPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(RainCastPacket::encode, RainCastPacket::decode),
                RainCastPacket::handle);
        registrar.playToClient(
                RainMessagePacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(RainMessagePacket::encode, RainMessagePacket::decode),
                RainMessagePacket::handle);
        registrar.playToClient(
                TooltipConfigPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(TooltipConfigPacket::encode, TooltipConfigPacket::decode),
                TooltipConfigPacket::handle);
        registrar.playToClient(
                JourneyPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember(JourneyPacket::encode, JourneyPacket::decode),
                JourneyPacket::handle);
        registrar.playToClient(
                EffectNotice.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember((packet, buffer) -> {
                    buffer.writeResourceLocation(packet.effect());
                    buffer.writeEnum(packet.kind());
                    buffer.writeLong(packet.serial());
                    buffer.writeLong(packet.batch());
                }, buffer ->
                        new EffectNotice(
                                buffer.readResourceLocation(),
                                buffer.readEnum(EffectNotice.Kind.class),
                                buffer.readLong(),
                                buffer.readLong())),
                (packet, supplier) -> {
                    var context = supplier;
                    context.enqueueWork(() -> EffectNotice.receiver.accept(packet));
                });
        registrar.playToClient(
                ItemSoundCue.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember((cue, buffer) -> buffer.writeEnum(cue), buffer -> buffer.readEnum(ItemSoundCue.class)),
                (cue, supplier) -> {
                    var context = supplier;
                    context.enqueueWork(() -> ItemSoundCue.receiver.accept(cue));
                });
        registrar.playToClient(
                VisualDeprivationPacket.TYPE,
                net.minecraft.network.codec.StreamCodec.ofMember((packet, buffer) -> {
                    buffer.writeVarInt(packet.remaining());
                    buffer.writeVarInt(packet.total());
                    buffer.writeBoolean(packet.immediate());
                    buffer.writeBoolean(packet.progress());
                }, buffer ->
                        new VisualDeprivationPacket(
                                buffer.readVarInt(),
                                buffer.readVarInt(),
                                buffer.readBoolean(),
                                buffer.readBoolean())),
                (packet, supplier) -> {
                    var context = supplier;
                    context.enqueueWork(() -> VisualDeprivationPacket.receiver.accept(packet));
                });
    }

    public static void sendExecutionTermination(net.minecraft.world.entity.LivingEntity target) {
        var level = (net.minecraft.server.level.ServerLevel) target.level();
        var lease =
                ((com.thelongtravail.valley.execution.ExecutionBody) target)
                        .travail$executionLease();
        if (lease == null || lease.expired(level.getGameTime())) return;
        var packet =
                new ExecutionTerminationPacket(
                        level.dimension().location(),
                        target.getId(),
                        target.getUUID(),
                        lease.expires(),
                        lease.limit);
        for (var viewer : level.players()) {
            if (viewer.connection != null && viewer.connection.hasChannel(ExecutionTerminationPacket.TYPE))
                PacketDistributor.sendToPlayer(viewer, packet);
        }
    }

    public static void sendUnderworld(ServerPlayer p, UnderworldPacket packet) {
        PacketDistributor.sendToPlayer(p, packet);
    }

    public static void requestUnderworld(UnderworldPacket.Request packet) {
        PacketDistributor.sendToServer(packet);
    }

    public static void sendLantern(ServerPlayer source, LanternPacket packet) {
        if (source.connection != null)
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(source, packet);
    }

    public static void sendLanternTo(ServerPlayer viewer, LanternPacket packet) {
        if (viewer.connection != null)
            PacketDistributor.sendToPlayer(viewer, packet);
    }

    public static void sendStiff(ServerPlayer player, int remaining) {
        if (player.connection != null)
            PacketDistributor.sendToPlayer(player, new StiffPacket(remaining));
    }

    public static void sendPrinceFlight(ServerPlayer player, boolean active, boolean revoke) {
        if (player.connection != null)
            PacketDistributor.sendToPlayer(player,
                    new PrinceFlightPacket(
                            player.level().dimension().location(),
                            player.getId(),
                            player.getUUID(),
                            active,
                            revoke));
    }

    public static void sendVisualProgress(ServerPlayer player, int remaining) {
        if (player.connection != null)
            PacketDistributor.sendToPlayer(player,
                    new VisualDeprivationPacket(remaining, 0, false, true));
    }

    public static void sendVisualDeprivation(ServerPlayer player, int remaining, int total) {
        sendVisualDeprivation(player, remaining, total, false);
    }

    public static void sendVisualDeprivation(
            ServerPlayer player, int remaining, int total, boolean immediate) {
        if (player.connection != null)
            PacketDistributor.sendToPlayer(player,
                    new VisualDeprivationPacket(remaining, total, immediate));
    }

    public static void sendItemSound(ServerPlayer player, ItemSoundCue cue) {
        if (player.connection != null)
            PacketDistributor.sendToPlayer(player, cue);
    }

    public static void sendEffectNotice(ServerPlayer player, EffectNotice notice) {
        if (player.connection != null)
            PacketDistributor.sendToPlayer(player, notice);
    }

    public static void sendTooltipConfig(ServerPlayer player) {
        TooltipConfigPacket snapshot = tooltipSnapshot();
        if (snapshot != null) PacketDistributor.sendToPlayer(player, snapshot);
    }

    private static TooltipConfigPacket tooltipSnapshot() {
        try {
            return new TooltipConfigPacket(
                    TooltipConfigSync.serverValues(), TooltipConfigSync.serverPools());
        } catch (IllegalArgumentException invalid) {
            TheLongTravail.LOGGER.error(
                    "Tooltip configuration was not sent: {}. Correct the named pool/value and"
                            + " reload the configuration.",
                    invalid.getMessage());
            return null;
        }
    }

    public static void sendJourney(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player,
                new JourneyPacket(
                        PlayerJourneyData.discoveredBiomeCount(player),
                        PlayerJourneyData.revealedMask(player)));
    }

    private record JourneyPacket(int count, int revealed) implements CustomPacketPayload {
        public static final Type<JourneyPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "journey_packet"));
        @Override public Type<JourneyPacket> type() { return TYPE; }

        private static void encode(JourneyPacket packet, FriendlyByteBuf buffer) {
            buffer.writeVarInt(packet.count);
            buffer.writeVarInt(packet.revealed);
        }

        private static JourneyPacket decode(FriendlyByteBuf buffer) {
            return new JourneyPacket(buffer.readVarInt(), buffer.readVarInt());
        }

        private static void handle(JourneyPacket packet, IPayloadContext supplier) {
            IPayloadContext context = supplier;
            context.enqueueWork(() -> JourneySync.accept(packet.count, packet.revealed));
        }
    }

    // 一次生成快照，再向所有玩家发送，保证本次广播使用同一组配置值。
    public static void broadcastTooltipConfig(MinecraftServer server) {
        TooltipConfigPacket snapshot = tooltipSnapshot();
        if (snapshot == null) return;
        server.getPlayerList()
                .getPlayers()
                .forEach(
                        player ->
                                PacketDistributor.sendToPlayer(player, snapshot));
    }

    private record TooltipConfigPacket(
            Map<String, Double> values, Map<String, List<String>> pools) implements CustomPacketPayload {
        public static final Type<TooltipConfigPacket> TYPE = new Type<>(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "tooltip_config_packet"));
        @Override public Type<TooltipConfigPacket> type() { return TYPE; }

        private TooltipConfigPacket {
            var checked = new TooltipConfigCodec.Snapshot(values, pools);
            values = checked.values();
            pools = checked.pools();
        }

        private static void encode(TooltipConfigPacket packet, FriendlyByteBuf buffer) {
            TooltipConfigCodec.encode(
                    new TooltipConfigCodec.Snapshot(packet.values, packet.pools), buffer);
        }

        private static TooltipConfigPacket decode(FriendlyByteBuf buffer) {
            var decoded = TooltipConfigCodec.decode(buffer);
            return new TooltipConfigPacket(decoded.values(), decoded.pools());
        }

        private static void handle(
                TooltipConfigPacket packet, IPayloadContext contextSupplier) {
            IPayloadContext context = contextSupplier;
            context.enqueueWork(() -> TooltipConfigSync.accept(packet.values, packet.pools));
        }
    }

    public static void sendRain(ServerPlayer player, RainPacket packet) {
        PacketDistributor.sendToPlayer(player, packet);
    }

    public static void sendRainMessage(ServerPlayer player, RainMessagePacket packet) {
        PacketDistributor.sendToPlayer(player, packet);
    }

    public static void requestRain() {
        PacketDistributor.sendToServer(new RainCastPacket());
    }

    public static void sendDreamMessage(ServerPlayer player, String key) {
        PacketDistributor.sendToPlayer(player,
                new BoundlessPacket.Message(
                        BoundlessPacket.Skill.DREAM,
                        "message.the_long_travail.dream." + key,
                        key.equals("cooldown")
                                ? PlayerCooldowns.remainingTicks(player, DreamState.COOLDOWN)
                                : key.equals("countdown")
                                        ? player.getPersistentData()
                                                .getCompound(DreamState.RECORD)
                                                .getInt("left")
                                        : 0));
    }

    public static void sendWhisperCooldown(ServerPlayer player, int remainingTicks) {
        if (player.connection != null)
            PacketDistributor.sendToPlayer(player,
                    new BoundlessPacket.Message(
                            BoundlessPacket.Skill.WHISPER,
                            "message.the_long_travail.holy_fool.cooldown",
                            remainingTicks));
    }

    public static void sendInsertedEffect(
            net.minecraft.world.entity.LivingEntity target, InsertedEffectPacket packet) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target, packet);
    }

    public static void sendInsertedEffect(ServerPlayer player, InsertedEffectPacket packet) {
        if (player.connection != null)
            PacketDistributor.sendToPlayer(player, packet);
    }

    public static void requestDream() {
        PacketDistributor.sendToServer(new BoundlessPacket.Cast(BoundlessPacket.Skill.DREAM));
    }

    public static void requestWhisper() {
        PacketDistributor.sendToServer(new BoundlessPacket.Cast(BoundlessPacket.Skill.WHISPER));
    }

    public static void sendBoundless(ServerPlayer p, BoundlessPacket packet) {
        if (p.connection != null) PacketDistributor.sendToPlayer(p, packet);
    }

    public static void sendTimeStop(ServerPlayer p, TimeStopPacket packet) {
        if (p.connection != null) PacketDistributor.sendToPlayer(p, packet);
    }

    public static void sendTimeStopCue(net.minecraft.world.entity.LivingEntity caster) {
        var position = caster.position().add(0, caster.getBbHeight() * 0.5, 0);
        var packet = new TimeStopCuePacket(caster.level().dimension().location(), position);
        for (ServerPlayer viewer :
                ((net.minecraft.server.level.ServerLevel) caster.level()).players()) {
            if (viewer.connection != null && viewer.distanceToSqr(caster) <= 32 * 32) {
                PacketDistributor.sendToPlayer(viewer, packet);
            }
        }
    }

    private TravailNetwork() {}
}
