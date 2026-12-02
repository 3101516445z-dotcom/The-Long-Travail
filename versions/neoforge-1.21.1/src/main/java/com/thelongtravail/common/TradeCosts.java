package com.thelongtravail.common;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

public final class TradeCosts {
    public static MerchantOffer replace(HolderLookup.Provider registries, MerchantOffer offer,
            ItemCost first, ItemCost second) {
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        var data = (CompoundTag) MerchantOffer.CODEC.encodeStart(ops, offer).getOrThrow();
        data.put("buy", ItemCost.CODEC.encodeStart(ops, first).getOrThrow());
        data.put("buyB", ItemCost.CODEC.encodeStart(ops, second).getOrThrow());
        return MerchantOffer.CODEC.parse(ops, data).getOrThrow();
    }

    private TradeCosts() {}
}
