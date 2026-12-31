package com.thelongtravail.flourishing.newworld;

import com.thelongtravail.common.TwoItemRecipe;
import com.thelongtravail.config.ItemAcquisitionConfig;
import com.thelongtravail.registry.ModRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class NewWorldRecipe extends TwoItemRecipe {
    public NewWorldRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category, ModRegistry.FROM_THE_NEW_WORLD);
    }

    public static Item incubationMaterial(boolean mistletoeEnabled) {
        return mistletoeEnabled && ModRegistry.MISTLETOE.isPresent()
                ? ModRegistry.MISTLETOE.get()
                : Items.GOLDEN_APPLE;
    }

    @Override
    protected ItemStack combine(ItemStack base, ItemStack material) {
        if (!NewWorldItem.imprint(base).isEmpty())
            return material.is(Items.WATER_BUCKET) ? NewWorldItem.cleared(base) : ItemStack.EMPTY;
        if (material.is(incubationMaterial(ItemAcquisitionConfig.enabled("mistletoe"))))
            return NewWorldItem.marked(base, NewWorldItem.GESTATION);
        if (material.getItem() instanceof SpawnEggItem egg) {
            var type = egg.getType(material.getTag());
            if (NewWorldExchange.allowed(type)) return NewWorldExchange.record(base, type);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer grid) {
        // 仅清洗沿用原版容器返还，写入记录时仍消耗整个刷怪蛋。
        for (int i = 0; i < grid.getContainerSize(); i++)
            if (grid.getItem(i).is(Items.WATER_BUCKET)) return super.getRemainingItems(grid);
        return NonNullList.withSize(grid.getContainerSize(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRegistry.NEW_WORLD_IMPRINT.get();
    }
}
