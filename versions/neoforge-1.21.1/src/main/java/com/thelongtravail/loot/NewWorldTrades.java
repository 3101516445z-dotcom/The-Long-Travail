package com.thelongtravail.loot;

import com.thelongtravail.TheLongTravail;
import com.thelongtravail.config.ItemAcquisitionConfig;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class NewWorldTrades {
    private static final VillagerTrades.ItemListing CLERIC = offer(8, 1, 15);
    private static final VillagerTrades.ItemListing WANDERER = offer(5, 2, 0);

    private static VillagerTrades.ItemListing offer(int price, int count, int xp) {
        return (merchant, random) -> new MerchantOffer(
                new ItemCost(Items.EMERALD, price),
                new ItemStack(ModRegistry.FROM_THE_NEW_WORLD.get(), count), 4, xp, 0.05F);
    }

    private static void add(java.util.List<VillagerTrades.ItemListing> pool, VillagerTrades.ItemListing offer) {
        if (ItemAcquisitionConfig.enabled("from_the_new_world") && ModRegistry.FROM_THE_NEW_WORLD.isBound()
                && !pool.contains(offer)) pool.add(offer);
    }

    @SubscribeEvent
    public static void cleric(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.CLERIC) add(event.getTrades().get(4), CLERIC);
    }

    @SubscribeEvent
    public static void wanderer(WandererTradesEvent event) {
        add(event.getRareTrades(), WANDERER);
    }

    private NewWorldTrades() {}
}
