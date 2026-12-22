package com.thelongtravail.flourishing;

import com.thelongtravail.loot.BuiltInTrades;
import com.thelongtravail.config.ItemAcquisitionConfig;
import com.thelongtravail.registry.RegisteredItems;

import com.thelongtravail.registry.ModRegistry;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.trading.*;
import com.thelongtravail.common.TradeCosts;
import java.util.Optional;

@net.neoforged.fml.common.EventBusSubscriber(
        modid = com.thelongtravail.TheLongTravail.MODID)
public final class MistletoeTrades {
    public static final VillagerTrades.ItemListing LISTING = (entity, random) -> createOffer();

    private static MerchantOffer createOffer() {
        if (!ModRegistry.MISTLETOE.isBound()) return null;
        return new MerchantOffer(
                new ItemCost(Items.BONE_MEAL, 64),
                Optional.of(new ItemCost(Items.GOLDEN_APPLE)),
                new ItemStack(ModRegistry.MISTLETOE.get()),
                1,
                30,
                0F);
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
        if (!event.getLevel().isClientSide
                && event.getEntity() instanceof Villager villager
                && villager.getVillagerData().getProfession() == VillagerProfession.FARMER
                && villager.getVillagerData().getLevel() >= 5) villager.getOffers();
    }

    public static void ensure(Villager villager, MerchantOffers offers) {
        if (!ModRegistry.MISTLETOE.isBound()) return;
        if (villager.level().isClientSide
                || villager.getVillagerData().getProfession() != VillagerProfession.FARMER
                || villager.getVillagerData().getLevel() < 5) return;
        if (!ItemAcquisitionConfig.enabled("mistletoe")) {
            BuiltInTrades.remove(offers, createOffer());
            return;
        }
        boolean found = false;
        for (var iterator = offers.listIterator(); iterator.hasNext(); ) {
            var offer = iterator.next();
            if (!RegisteredItems.is(offer.getResult(), ModRegistry.MISTLETOE)) continue;
            if (found) iterator.remove();
            else {
                found = true;
                if (offer.getBaseCostA().is(Items.BONE_MEAL)
                        && offer.getBaseCostA().getCount() == 64
                        && offer.getCostB().is(Items.BONE_MEAL)
                        && offer.getCostB().getCount() == 64) {
                    iterator.set(TradeCosts.replace(villager.registryAccess(), offer,
                            offer.getItemCostA(), new ItemCost(Items.GOLDEN_APPLE)));
                }
            }
        }
        if (!found) offers.add(createOffer());
    }

    public static boolean fixed(MerchantOffer offer) {
        return RegisteredItems.is(offer.getResult(), ModRegistry.MISTLETOE)
                && offer.getBaseCostA().is(Items.BONE_MEAL)
                && offer.getBaseCostA().getCount() == 64
                && offer.getCostB().is(Items.GOLDEN_APPLE)
                && offer.getCostB().getCount() == 1;
    }

    private MistletoeTrades() {}
}
