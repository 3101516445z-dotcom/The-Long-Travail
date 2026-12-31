package com.thelongtravail.abyss.holiday;

import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.registry.RegisteredItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

public final class HolidayRecipe extends CustomRecipe {
    public HolidayRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    // 按格子顺序去重。预览、取出成品和返还容器使用同一套判定。
    @Nullable
    private static HolidayCollection collect(CraftingContainer grid, @Nullable NonNullList<ItemStack> rest) {
        int base = -1, bucket = -1;
        for (int i = 0; i < grid.getContainerSize(); i++) {
            var item = grid.getItem(i);
            if (RegisteredItems.is(item, ModRegistry.SEA_SALT_HOLIDAY)) {
                if (base >= 0) return null;
                base = i;
            } else if (item.is(Items.WATER_BUCKET) || item.is(Items.MILK_BUCKET)) {
                if (bucket >= 0) return null;
                bucket = i;
            }
        }
        if (base < 0) return null;
        var brooch = grid.getItem(base);
        var collection = new HolidayCollection(brooch, bucket >= 0);
        boolean clear = bucket >= 0 && grid.getItem(bucket).is(Items.MILK_BUCKET);
        if (clear) collection.clear();
        if (bucket >= 0 && rest != null) rest.set(bucket, new ItemStack(Items.BUCKET));
        for (int i = 0; i < grid.getContainerSize(); i++) {
            var potion = grid.getItem(i);
            if (i == base || i == bucket || potion.isEmpty()) continue;
            if (clear) return null;
            int before = collection.changes();
            if (!collection.collect(potion)) return null;
            // 原版每格扣一件，样本和重复药水原样返还一件。
            if (rest != null) rest.set(i, bucket >= 0 || collection.changes() == before
                    ? potion.copyWithCount(1) : new ItemStack(Items.GLASS_BOTTLE));
        }
        return collection.changes() == 0 ? null : collection;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer grid) {
        var rest = NonNullList.withSize(grid.getContainerSize(), ItemStack.EMPTY);
        collect(grid, rest);
        return rest;
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        return collect(grid, null) != null;
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess access) {
        var collection = collect(grid, null);
        return collection == null ? ItemStack.EMPTY : collection.result();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRegistry.SEA_SALT_INFUSION.get();
    }
}
