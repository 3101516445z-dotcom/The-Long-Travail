package com.thelongtravail.flourishing;

import com.thelongtravail.config.ItemAcquisitionConfig;
import com.thelongtravail.loot.BuiltInTrades;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import java.util.Optional;

@net.neoforged.fml.common.EventBusSubscriber(
        modid = com.thelongtravail.TheLongTravail.MODID)
public final class MistletoeTrades {
    private static final VillagerTrades.ItemListing LISTING = (entity, random) -> offer(0);

    private static MerchantOffer offer(int uses) {
        return new MerchantOffer(
                new ItemCost(Items.EMERALD, 16),
                Optional.of(new ItemCost(Items.LEAD)),
                new ItemStack(ModRegistry.MISTLETOE.get()), uses, 4, 30, 0.05F);
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void register(net.neoforged.neoforge.event.village.VillagerTradesEvent event) {
        if (!ItemAcquisitionConfig.enabled("mistletoe")
                || !ModRegistry.MISTLETOE.isBound()) return;
        if (event.getType() == VillagerProfession.FARMER
                && !event.getTrades().get(5).contains(LISTING))
            event.getTrades().get(5).add(LISTING);
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void loaded(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide
                || !(event.getEntity() instanceof Villager villager)
                || villager.getVillagerData().getProfession() != VillagerProfession.FARMER
                || villager.getVillagerData().getLevel() < 5
                || !ModRegistry.MISTLETOE.isBound()) return;

        // 只迁移两版固定兑换，未抽中普通交易的农民不再补齐。
        var offers = villager.getOffers();
        var current = offer(0);
        boolean enabled = ItemAcquisitionConfig.enabled("mistletoe");
        if (!enabled) BuiltInTrades.remove(offers, current);
        boolean found = offers.stream().anyMatch(o -> BuiltInTrades.matches(o, current));
        for (var it = offers.listIterator(); it.hasNext(); ) {
            var old = it.next();
            if (!legacy(old)) continue;
            if (!enabled || found) it.remove();
            else {
                it.set(offer(old.getUses()));
                found = true;
            }
        }
    }

    private static boolean legacy(MerchantOffer offer) {
        var second = offer.getCostB();
        if (!second.is(Items.BONE_MEAL) && !second.is(Items.GOLDEN_APPLE)) return false;
        var template =
                new MerchantOffer(
                        new ItemCost(Items.BONE_MEAL, 64),
                        Optional.of(new ItemCost(second.getItem(), second.is(Items.BONE_MEAL) ? 64 : 1)),
                        new ItemStack(ModRegistry.MISTLETOE.get()), 1, 30, 0F);
        return BuiltInTrades.matches(offer, template);
    }

    private MistletoeTrades() {}
}
