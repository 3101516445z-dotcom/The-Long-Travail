package com.thelongtravail.loot;

import com.thelongtravail.TheLongTravail;

import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheLongTravail.MODID)
public final class FishermanTrades {
    private static final VillagerTrades.ItemListing SPONGE =
            (entity, random) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 8),
                    new ItemStack(Items.SPONGE),
                    4, 15, 0.05F);
    private static final VillagerTrades.ItemListing NAUTILUS_SHELL =
            (entity, random) -> new MerchantOffer(
                    new ItemStack(Items.EMERALD, 5),
                    new ItemStack(Items.NAUTILUS_SHELL),
                    8, 30, 0.05F);

    private FishermanTrades() {}

    @SubscribeEvent
    public static void register(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FISHERMAN) return;

        var expert = event.getTrades().get(4);
        var master = event.getTrades().get(5);
        if (!expert.contains(SPONGE)) expert.add(SPONGE);
        if (!master.contains(NAUTILUS_SHELL)) master.add(NAUTILUS_SHELL);
    }
}
