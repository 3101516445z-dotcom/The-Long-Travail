package com.thelongtravail.runtime.effects;

import com.thelongtravail.runtime.pools.RuntimePools;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

public final class CleanseRotation {
    private static final Map<ServerPlayer, ArrayDeque<MobEffect>> QUEUES = new WeakHashMap<>();

    public static void forget(ServerPlayer player) {
        QUEUES.remove(player);
    }

    public static int remove(ServerPlayer player, int actions) {
        return remove(player, actions, () -> true);
    }

    public static int remove(
            ServerPlayer player, int actions, java.util.function.BooleanSupplier acquire) {
        if (actions <= 0) return 0;
        if (player.getActiveEffects().isEmpty()) {
            forget(player);
            return 0;
        }
        Set<MobEffect> active = new HashSet<>();
        var blacklist = RuntimePools.current().cleanseBlacklist();
        for (var instance : player.getActiveEffects()) {
            var effect = instance.getEffect();
            if (effect.getCategory() != MobEffectCategory.HARMFUL) continue;
            if (!blacklist.isEmpty()) {
                var id = ForgeRegistries.MOB_EFFECTS.getKey(effect);
                if (id != null && blacklist.contains(id)) continue;
            }
            active.add(effect);
        }
        var queue = QUEUES.computeIfAbsent(player, p -> new ArrayDeque<>());
        queue.removeIf(e -> !active.contains(e));
        active.removeAll(new HashSet<>(queue));
        var fresh = new ArrayList<>(active);
        while (!fresh.isEmpty()) {
            int index = player.getRandom().nextInt(fresh.size());
            queue.addLast(fresh.get(index));
            fresh.set(index, fresh.get(fresh.size() - 1));
            fresh.remove(fresh.size() - 1);
        }
        int budget = Math.min(queue.size(), Math.min(64, Math.max(32, actions))), removed = 0;
        for (int i = 0; i < budget && removed < actions; i++) {
            if (!acquire.getAsBoolean()) break;
            var effect = queue.removeFirst();
            if (EffectChanges.remove(player, effect, false)) removed++;
            else if (player.hasEffect(effect)) queue.addLast(effect);
        }
        if (queue.isEmpty()) QUEUES.remove(player);
        return removed;
    }

    private CleanseRotation() {}
}
