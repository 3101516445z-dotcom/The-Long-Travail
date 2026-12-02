package com.thelongtravail.runtime.effects;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.network.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.*;

import java.util.*;

public final class EffectChanges {
    private static final Map<ServerPlayer, Map<Holder<MobEffect>, MobEffectInstance>> OWNED =
            new WeakHashMap<>();
    private static final Map<ServerPlayer, Diagnostic> DIAGNOSTICS = new WeakHashMap<>();

    private record Context(ServerPlayer player, Holder<MobEffect> effect) {}

    private static final ThreadLocal<Context> CONTEXT = new ThreadLocal<>();
    private static long serial;
    private static final Map<ServerPlayer, Map<Holder<MobEffect>, MobEffectInstance>> EXPIRING_MALICE =
            new WeakHashMap<>();
    private static final ResourceLocation CONTROL =
            ResourceLocation.fromNamespaceAndPath("the_long_travail", "control");

    private static final class Diagnostic {
        long until, next;
        Map<String, Integer> counts = new LinkedHashMap<>();
    }

    public static int diagnose(ServerPlayer player) {
        Diagnostic diagnostic = new Diagnostic();
        long now = player.level().getGameTime();
        diagnostic.until = now + 600;
        diagnostic.next = now + 100;
        DIAGNOSTICS.put(player, diagnostic);
        notice(player, CONTROL, EffectNotice.Kind.DIAGNOSE);
        player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal(
                        "Long Travail: effect diagnostics enabled for 30 seconds (server/client logs)."));
        return 1;
    }

    private static void count(ServerPlayer player, String event, Holder<MobEffect> effect) {
        var d = DIAGNOSTICS.get(player);
        if (d == null) return;
        String key = event + ":" + BuiltInRegistries.MOB_EFFECT.getKey(effect.value());
        if (d.counts.size() >= 256 && !d.counts.containsKey(key)) key = "other";
        d.counts.merge(key, 1, Integer::sum);
    }

    private static void notice(ServerPlayer player, ResourceLocation id, EffectNotice.Kind kind) {
        if (id != null)
            TravailNetwork.sendEffectNotice(
                    player, new EffectNotice(id, kind, ++serial, player.level().getGameTime()));
    }

    public static boolean add(ServerPlayer player, MobEffectInstance incoming) {
        Holder<MobEffect> effect = incoming.getEffect();
        var before = player.getEffect(effect);
        var owned = OWNED.get(player);
        boolean wasOwned = owned != null && owned.get(effect) == before && before != null;
        Context old = CONTEXT.get();
        CONTEXT.set(new Context(player, effect));
        boolean added;
        try {
            added = player.addEffect(incoming);
        } finally {
            if (old == null) CONTEXT.remove();
            else CONTEXT.set(old);
        }
        var after = player.getEffect(effect);
        if (added && after != null) {
            count(player, "automatic-add", effect);
            if (before == null || wasOwned) {
                var map = OWNED.computeIfAbsent(player, p -> new HashMap<>());
                if (map.size() < 256 || map.containsKey(effect)) map.put(effect, after);
            }
            if (before == null)
                notice(player, BuiltInRegistries.MOB_EFFECT.getKey(effect.value()), EffectNotice.Kind.GAIN);
        }
        return added;
    }

    public static boolean remove(ServerPlayer player, Holder<MobEffect> effect, boolean malice) {
        boolean present = player.hasEffect(effect);
        Context old = CONTEXT.get();
        CONTEXT.set(new Context(player, effect));
        boolean removed;
        try {
            removed = malice ? forceRemove(player, effect) : player.removeEffect(effect);
        } finally {
            if (old == null) CONTEXT.remove();
            else CONTEXT.set(old);
        }
        boolean gone = present && removed && !player.hasEffect(effect);
        count(
                player,
                gone ? (malice ? "malice-remove" : "automatic-clear") : "remove-failed",
                effect);
        if (gone) {
            externalChange(player, effect);
            notice(
                    player,
                    BuiltInRegistries.MOB_EFFECT.getKey(effect.value()),
                    malice ? EffectNotice.Kind.MALICE_CLEAR : EffectNotice.Kind.CLEAR);
        }
        return gone;
    }

    private static boolean forceRemove(ServerPlayer player, Holder<MobEffect> effect) {
        if (!player.hasEffect(effect)) return false;
        MobEffectInstance removed = player.removeEffectNoUpdate(effect);
        if (removed != null) {
            ((com.thelongtravail.mixin.effects.EffectRemovalInvoker) player)
                    .travail$onEffectRemoved(removed);
        }
        MobEffectInstance remaining = player.getEffect(effect);
        if (remaining == null) return true;
        var access = (com.thelongtravail.mixin.effects.EffectDurationAccessor) remaining;
        access.travail$hiddenEffect(null);
        access.travail$duration(1);
        player.serverLevel()
                .getChunkSource()
                .broadcastAndSend(
                        player,
                        new net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket(
                                player.getId(), remaining, false));
        EXPIRING_MALICE.computeIfAbsent(player, ignored -> new HashMap<>()).put(effect, remaining);
        var owned = OWNED.get(player);
        if (owned != null) {
            owned.remove(effect);
            if (owned.isEmpty()) OWNED.remove(player);
        }
        count(player, "malice-expiry-fallback", effect);
        return false;
    }

    private static void checkMaliceExpiry(ServerPlayer player) {
        var pending = EXPIRING_MALICE.get(player);
        if (pending == null) return;
        pending.entrySet()
                .removeIf(
                        entry -> {
                            var current = player.getEffect(entry.getKey());
                            if (current == entry.getValue() && current.getDuration() <= 1)
                                return false;
                            if (current == null && entry.getValue().getDuration() == 0) {
                                count(player, "malice-remove", entry.getKey());
                                notice(
                                        player,
                                        BuiltInRegistries.MOB_EFFECT.getKey(entry.getKey().value()),
                                        EffectNotice.Kind.MALICE_CLEAR);
                            }
                            return true;
                        });
        if (pending.isEmpty()) EXPIRING_MALICE.remove(player);
    }

    public static void externalChange(ServerPlayer player, Holder<MobEffect> effect) {
        Context context = CONTEXT.get();
        if (context != null && context.player == player && context.effect == effect) return;
        var owned = OWNED.get(player);
        if (owned != null) {
            owned.remove(effect);
            if (owned.isEmpty()) OWNED.remove(player);
        }
    }

    public static void tick(ServerPlayer player) {
        checkMaliceExpiry(player);
        var owned = OWNED.get(player);
        if (owned != null) {
            var iterator = owned.entrySet().iterator();
            while (iterator.hasNext()) {
                var entry = iterator.next();
                var current = player.getEffect(entry.getKey());
                if (current != entry.getValue()) {
                    if (current == null && entry.getValue().getDuration() == 0) {
                        notice(
                                player,
                                BuiltInRegistries.MOB_EFFECT.getKey(entry.getKey().value()),
                                EffectNotice.Kind.EXPIRE);
                        count(player, "automatic-expire", entry.getKey());
                    }
                    iterator.remove();
                }
            }
            if (owned.isEmpty()) OWNED.remove(player);
        }
        var d = DIAGNOSTICS.get(player);
        if (d == null) return;
        long now = player.level().getGameTime();
        if (now >= d.next) {
            TheLongTravail.LOGGER.info(
                    "Travail effect diagnostic [server {}]: {}", player.getUUID(), d.counts);
            d.counts.clear();
            d.next = now + 100;
        }
        if (now >= d.until) DIAGNOSTICS.remove(player);
    }

    public static void unequipped(ServerPlayer player) {
        if (OWNED.remove(player) != null) notice(player, CONTROL, EffectNotice.Kind.RESET);
    }

    public static void forget(ServerPlayer player) {
        OWNED.remove(player);
        DIAGNOSTICS.remove(player);
        EXPIRING_MALICE.remove(player);
        notice(player, CONTROL, EffectNotice.Kind.RESET);
    }

    private EffectChanges() {}
}
