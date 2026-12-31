package com.thelongtravail.underworld;

import com.thelongtravail.integration.MaidIntegration;
import com.thelongtravail.common.weighted.WeightedPicker;
import com.thelongtravail.config.WuchangConfig;
import com.thelongtravail.item.WuchangItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

final class WuchangTreasure {
    private static final String SEEN = "the_long_travail:wuchang_seen";

    private enum Reward {
        NUGGET(() -> WuchangConfig.NUGGET.get(), Items.GOLD_NUGGET, 5),
        EMERALD(() -> WuchangConfig.EMERALD.get(), Items.EMERALD, 2),
        INGOT(() -> WuchangConfig.INGOT.get(), Items.GOLD_INGOT, 2),
        DIAMOND(() -> WuchangConfig.DIAMOND.get(), Items.DIAMOND, 1),
        ENTITY_LOOT(() -> WuchangConfig.LOOT.get(), Items.AIR, 0);

        final IntSupplier weight;
        final Item item;
        final int max;

        Reward(IntSupplier weight, Item item, int max) {
            this.weight = weight;
            this.item = item;
            this.max = max;
        }
    }

    private static final List<Reward> REWARDS = List.of(Reward.values());

    static void tryAward(LivingEntity actor, ItemStack stack, LivingEntity target,
            DamageSource source, int looting) {
        if (!(target.level() instanceof ServerLevel level) || actor.level() != level
                || !SoulBannerKills.eligible(target)) return;

        // 命中即记账，未中奖、空表或重入均不重试。记录随目标存档。
        var data = target.getPersistentData();
        var seen = data.getCompound(SEEN);
        String id = MaidIntegration.casterId(actor).toString();
        if (seen.contains(id)) return;
        seen.putBoolean(id, true);
        data.put(SEEN, seen);

        var random = actor.getRandom();
        double chance = Math.min(WuchangConfig.CAP.get(),
                WuchangConfig.CHANCE.get() + looting * WuchangConfig.PER_LEVEL.get());
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)
                || chance <= 0 || random.nextDouble() >= chance) return;
        Reward reward = WeightedPicker.one(REWARDS, entry -> entry.weight.getAsInt(), random);
        if (reward == null) return;
        Vec3 pos = WuchangItem.collecting(stack) ? actor.position() : target.position();
        Consumer<ItemStack> drop = item -> {
            if (item.isEmpty()) return;
            var entity = new ItemEntity(level, pos.x, pos.y, pos.z, item);
            entity.setDefaultPickUpDelay();
            level.addFreshEntity(entity);
        };
        if (reward == Reward.ENTITY_LOOT) {
            roll(level, actor, target, source, drop);
        } else {
            int count = reward.max == 1 ? 1 : 1 + random.nextInt(reward.max);
            drop.accept(new ItemStack(reward.item, count));
        }
    }

    // 仅抽取实体表；目标可以仍然存活，不能调用死亡流程或复用死亡掉落的固定种子。
    private static void roll(ServerLevel level, LivingEntity actor, LivingEntity target,
            DamageSource source, Consumer<ItemStack> drop) {
        try {
            var table = level.getServer().reloadableRegistries().getLootTable(target.getLootTable());
            var params = new LootParams.Builder(level)
                    .withParameter(LootContextParams.THIS_ENTITY, target)
                    .withParameter(LootContextParams.ORIGIN, target.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                    .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity())
                    .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity());
            if (actor instanceof ServerPlayer player)
                params.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player).withLuck(player.getLuck());
            table.getRandomItems(params.create(LootContextParamSets.ENTITY), drop);
        } catch (RuntimeException failure) {
            com.thelongtravail.TheLongTravail.LOGGER.warn(
                    "Wuchang loot generation failed for {}", target.getUUID(), failure);
        }
    }

    private WuchangTreasure() {}
}
