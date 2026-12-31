package com.thelongtravail.loot;

import com.thelongtravail.TheLongTravail;

import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class FishermanTrades {
    private static final VillagerTrades.ItemListing SEA_PICKLE = sell(Items.SEA_PICKLE, 2, 8, 10);
    private static final VillagerTrades.ItemListing SPONGE = sell(Items.SPONGE, 8, 4, 15);
    private static final VillagerTrades.ItemListing NAUTILUS_SHELL =
            sell(Items.NAUTILUS_SHELL, 5, 8, 30);

    private static VillagerTrades.ItemListing sell(Item item, int price, int stock, int xp) {
        return (entity, random) -> new MerchantOffer(
                new ItemCost(Items.EMERALD, price), new ItemStack(item), stock, xp, 0.05F);
    }

    @SubscribeEvent
    public static void register(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FISHERMAN) return;
        add(event, 3, SEA_PICKLE);
        add(event, 4, SPONGE);
        add(event, 5, NAUTILUS_SHELL);
    }

    private static void add(VillagerTradesEvent event, int level, VillagerTrades.ItemListing listing) {
        var pool = event.getTrades().get(level);
        if (!pool.contains(listing)) pool.add(listing);
    }

    private FishermanTrades() {}
}
