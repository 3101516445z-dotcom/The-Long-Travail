package com.thelongtravail.loot;

import com.thelongtravail.mixin.execution.*;
import com.thelongtravail.mixin.loot.*;
import net.minecraft.world.level.storage.loot.entries.*;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.*;

public final class SingleRollLootInjector {
    public record Reward(ResourceLocation item, double chance) {}

    public static boolean inject(LootTable table, String name, List<Reward> rewards, net.minecraft.core.HolderLookup.Provider registries) {
        if (table.getPool(name) != null) return true;
        var pools = ((ExecutionLootTableAccessor) table).travail$pools();
        if (pools.size() != 1 || !((LootTableAccess) table).travail$functions().isEmpty()) return false;
        var pool = pools.getFirst();
        if (!(pool.getRolls() instanceof ConstantValue rolls) || rolls.value() != 1
                || !(pool.getBonusRolls() instanceof ConstantValue bonus) || bonus.value() != 0
                || !((LootPoolAccess) pool).travail$conditions().isEmpty()
                || !((LootPoolAccess) pool).travail$functions().isEmpty()) return false;
        var entries = ((ExecutionLootPoolAccessor) pool).travail$entries();
        long total = 0;
        for (var entry : entries) {
            if (entry.getClass() != LootItem.class && entry.getClass() != NestedLootTable.class
                    && entry.getClass() != EmptyLootItem.class) return false;
            var singleton = (LootSingletonAccess) entry;
            if (!((LootEntryAccess) entry).travail$conditions().isEmpty()
                    || singleton.travail$quality() != 0 || singleton.travail$weight() <= 0) return false;
            total += singleton.travail$weight();
        }
        long nativeWeight = 1_000_000;
        List<Long> weights = new ArrayList<>();
        for (var reward : rewards) {
            if (!Double.isFinite(reward.chance) || reward.chance < 0 || reward.chance > 1)
                return false;
            long weight = Math.round(reward.chance * 1_000_000);
            weights.add(weight);
            nativeWeight -= weight;
        }
        if (nativeWeight < 0) return false;
        long divisor = nativeWeight;
        for (long weight : weights) divisor = gcd(divisor, weight);
        if (divisor == 0) return false;
        nativeWeight /= divisor;
        long sum = nativeWeight;
        for (int i = 0; i < weights.size(); i++) {
            weights.set(i, weights.get(i) / divisor);
            sum += weights.get(i);
        }
        if (total <= 0 || sum <= 0 || total > Integer.MAX_VALUE / sum) return false;
        var builder = LootPool.lootPool().name(name).setRolls(ConstantValue.exactly(1));
        if (nativeWeight > 0) for (var entry : entries) {
            var original = (LootSingletonAccess) entry;
            LootPoolSingletonContainer.Builder<?> copy;
            if (entry instanceof LootItem) {
                copy = LootItem.lootTableItem(((ExecutionLootItemAccessor) entry).travail$item().value());
            } else if (entry instanceof NestedLootTable) {
                copy = ((ExecutionLootReferenceAccessor) entry).travail$contents().map(
                        NestedLootTable::lootTableReference, NestedLootTable::inlineLootTable);
            } else {
                copy = EmptyLootItem.emptyItem();
            }
            for (var function : original.travail$functions()) copy.apply(() -> function);
            builder.add(copy.setWeight(Math.toIntExact(original.travail$weight() * nativeWeight)));
        }
        for (int i = 0; i < rewards.size(); i++) {
            if (weights.get(i) > 0)
                builder.add(LootItem.lootTableItem(BuiltInRegistries.ITEM.get(rewards.get(i).item()))
                        .setWeight(Math.toIntExact(total * weights.get(i))));
        }
        LootPool replacement = builder.build();
        table.removePool(pool.getName());
        table.addPool(replacement);
        return true;
    }

    private static long gcd(long a, long b) {
        while (b != 0) {
            long r = a % b;
            a = b;
            b = r;
        }
        return a;
    }

    private SingleRollLootInjector() {}
}
