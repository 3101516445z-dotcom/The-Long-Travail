package com.thelongtravail.runtime.rewards;

import com.thelongtravail.config.Ability;

import net.minecraft.core.registries.BuiltInRegistries;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.combat.DirectDeath;
import com.thelongtravail.common.weighted.WeightedTable;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.equipment.TravailCurios;
import com.thelongtravail.journey.LongTravailData;
import com.thelongtravail.runtime.pools.RewardEntry;
import com.thelongtravail.runtime.pools.RuntimePools;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;

public final class TravailRewards {

    public static void aquaticKill(
            net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        var victim = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        var pools = RuntimePools.current();
        if (!pools.aquaticEntities().contains(victim.getType())) return;
        var diary = TravailCurios.stack(player);
        if (!diary.isEmpty()
                && LongTravailData.hasWitness(diary, TravailAspect.ABYSS)
                && Ability.aquatic.enabled()
                && player.getRandom().nextDouble() < TravailConfig.AQUATIC_KILL_CHANCE.get())
            spawnRewardAt(
                    (ServerLevel) victim.level(),
                    victim.position(),
                    null,
                    pools.aquaticRewards(),
                    player.getRandom());
    }

    public static void onFishing(ItemFishedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack travail = TravailCurios.stack(player);
        if (travail.isEmpty() || !LongTravailData.hasWitness(travail, TravailAspect.ABYSS)) return;
        if (Ability.fishing.enabled()
                && player.getRandom().nextDouble() < TravailConfig.FISH_SPECIAL_CHANCE.get())
            spawnFishingReward(player, event);
    }

    public static void killNearbyPhantoms(ServerPlayer player) {
        int range = TravailConfig.PHANTOM_RANGE.get();
        double rangeSquared = (double) range * range;
        int attempts = 0;
        RewardDelivery queue = RewardDelivery.get(player.server);
        for (Phantom phantom :
                player.serverLevel()
                        .getEntitiesOfClass(
                                Phantom.class,
                                new net.minecraft.world.phys.AABB(
                                                player.position(), player.position())
                                        .inflate(range),
                                candidate ->
                                        candidate.isAlive()
                                                && candidate.distanceToSqr(player)
                                                        <= rangeSquared)) {
            if (!phantom.isAlive()) continue;
            if (attempts++ >= TravailConfig.PHANTOM_MAX_KILLS.get()) break;
            try (var reservation = queue.reserve()) {
                if (reservation == null) {
                    queue.warnFull(player.server);
                    break;
                }
                if (DirectDeath.tryPlayerKill(phantom, player))
                    queueReward(
                            reservation,
                            player.serverLevel(),
                            phantom.position(),
                            null,
                            RuntimePools.current().phantom(),
                            player.getRandom());
            }
        }
    }

    static void spawnFishingReward(ServerPlayer player, ItemFishedEvent event) {
        Vec3 position = event.getHookEntity().position();
        // 按原版收竿时的位置计算初速度，避免排队期间玩家移动改变投递方向。
        Vec3 delta = player.position().subtract(position);
        Vec3 velocity = delta.scale(0.1).add(0, Math.sqrt(delta.length()) * 0.08, 0);
        spawnRewardAt(
                player.serverLevel(),
                position,
                velocity,
                RuntimePools.current().fish(),
                player.getRandom());
    }

    static void spawnRewardAt(
            ServerLevel level,
            Vec3 position,
            Vec3 velocity,
            WeightedTable<RewardEntry> configured,
            RandomSource random) {
        RewardDelivery queue = RewardDelivery.get(level.getServer());
        try (var reservation = queue.reserve()) {
            if (reservation == null) {
                queue.warnFull(level.getServer());
                return;
            }
            queueReward(reservation, level, position, velocity, configured, random);
        }
    }

    static void queueReward(
            RewardDelivery.Reservation reservation,
            ServerLevel level,
            Vec3 position,
            Vec3 velocity,
            WeightedTable<RewardEntry> configured,
            RandomSource random) {
        RewardEntry selected = configured.choose(random);
        if (selected == null) return;
        Item item = BuiltInRegistries.ITEM.get(selected.id());
        if (item == null) return;
        int count =
                selected.minCount() + random.nextInt(selected.maxCount() - selected.minCount() + 1);
        reservation.submit(level, position, velocity, new ItemStack(item), count);
    }

    private TravailRewards() {}
}
