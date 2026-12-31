package com.thelongtravail.common;

import com.thelongtravail.registry.RegisteredItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;

// 一个主体与一份材料无序合成，具体产物及容器返还由各配方决定。
public abstract class TwoItemRecipe extends CustomRecipe {
    private final DeferredHolder<Item, Item> baseItem;

    protected TwoItemRecipe(CraftingBookCategory category, DeferredHolder<Item, Item> baseItem) {
        super(category);
        this.baseItem = baseItem;
    }

    protected abstract ItemStack combine(ItemStack base, ItemStack material);

    private ItemStack result(CraftingInput grid) {
        ItemStack base = ItemStack.EMPTY, material = ItemStack.EMPTY;
        for (int i = 0; i < grid.size(); i++) {
            var stack = grid.getItem(i);
            if (stack.isEmpty()) continue;
            if (RegisteredItems.is(stack, baseItem)) {
                if (!base.isEmpty()) return ItemStack.EMPTY;
                base = stack;
            } else {
                if (!material.isEmpty()) return ItemStack.EMPTY;
                material = stack;
            }
        }
        return base.isEmpty() || material.isEmpty()
                ? ItemStack.EMPTY : combine(base, material);
    }

    @Override
    public boolean matches(CraftingInput grid, Level level) {
        return !result(grid).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput grid, HolderLookup.Provider access) {
        return result(grid);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }
}
