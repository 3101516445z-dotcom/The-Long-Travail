package com.thelongtravail.loot;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

public final class BuiltInTrades {
    // 旧存档没有记录交易来源。仅匹配该职业的内置交易及历史价格，保留其他定价的交易。
    public static void remove(MerchantOffers offers, MerchantOffer template) {
        if (template == null) return;
        offers.removeIf(offer ->
                offer.getMaxUses() == template.getMaxUses()
                        && offer.getXp() == template.getXp()
                        && offer.getPriceMultiplier() == template.getPriceMultiplier()
                        && same(offer.getResult(), template.getResult())
                        && same(offer.getBaseCostA(), template.getBaseCostA())
                        && (same(offer.getCostB(), template.getCostB())
                                || (template.getBaseCostA().is(Items.BONE_MEAL)
                                        && same(offer.getCostB(), template.getBaseCostA()))));
    }

    private static boolean same(ItemStack a, ItemStack b) {
        return a.getCount() == b.getCount()
                && ItemStack.isSameItemSameComponents(a, b);
    }

    private BuiltInTrades() {}
}
