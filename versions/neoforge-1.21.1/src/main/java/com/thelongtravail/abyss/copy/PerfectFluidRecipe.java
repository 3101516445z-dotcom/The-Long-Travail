package com.thelongtravail.abyss.copy;

import net.minecraft.core.registries.BuiltInRegistries;
import com.thelongtravail.registry.RegisteredItems;

import com.thelongtravail.abyss.copy.FluidCopyGraph;
import com.thelongtravail.abyss.copy.FluidCrafting;
import com.thelongtravail.config.AbyssItemsConfig;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;


public final class PerfectFluidRecipe extends CustomRecipe {
    private final java.util.concurrent.ConcurrentMap<CraftingInput, HolderLookup.Provider> lookups =
            new com.google.common.collect.MapMaker().weakKeys().makeMap();

    private record Input(ItemStack target, int slot) {}

    public PerfectFluidRecipe(CraftingBookCategory category) {
        super(category);
    }

    private Input input(CraftingInput c) {
        int first = -1, second = -1;
        for (int i = 0; i < c.size(); i++) {
            if (c.getItem(i).isEmpty()) continue;
            if (first < 0) first = i;
            else if (second < 0) second = i;
            else return null;
        }
        if (second < 0) return null;
        int target;
        if (RegisteredItems.is(c.getItem(first), ModRegistry.PERFECT_FLUID)) target = second;
        else if (RegisteredItems.is(c.getItem(second), ModRegistry.PERFECT_FLUID)) target = first;
        else return null;
        if (PerfectFluidCopies.isProtected(
                BuiltInRegistries.ITEM.getKey(c.getItem(target).getItem()).toString())) return null;
        return new Input(c.getItem(target), target);
    }

    private static boolean supported(CraftingInput c, ItemStack target, HolderLookup.Provider registries) {
        return !FluidCopyGraph.hasReferences(target.save(registries))
                || FluidCrafting.supported(c);
    }

    @Override
    public boolean matches(CraftingInput c, Level level) {
        try {
            var in = input(c);
            if (in == null || !supported(c, in.target, level.registryAccess())) return false;
            lookups.put(c, level.registryAccess());
            String id = BuiltInRegistries.ITEM.getKey(in.target.getItem()).toString();
            return !(level.isClientSide
                            ? TooltipConfigSync.pool(
                                    "abyss.fluidBlacklist", AbyssItemsConfig.BLACKLIST.get())
                            : AbyssItemsConfig.BLACKLIST.get())
                    .contains(id);
        } catch (RuntimeException failure) {
            com.thelongtravail.abyss.copy.FluidCopyFailures.report("matching", failure);
            return false;
        }
    }

    @Override
    public ItemStack assemble(CraftingInput c, HolderLookup.Provider access) {
        try {
            var in = input(c);
            if (in == null) return ItemStack.EMPTY;
            // 仅在本次预览复用输入快照；不跨调用缓存可变 NBT 或外部库存资格。
            CompoundTag data = (CompoundTag) in.target.save(access);
            boolean references = FluidCopyGraph.hasReferences(data);
            if (references && !FluidCrafting.supported(c)) return ItemStack.EMPTY;
            lookups.put(c, access);
            var out = PerfectFluidCopies.copy(in.target, access);
            boolean returnsOriginal =
                    !in.target.isStackable() || references || PerfectFluidCopies.clearFluid(data);
            out.setCount(returnsOriginal ? 1 : 2);
            return out;
        } catch (RuntimeException unsupported) {
            // 预览超出限制或遇到不支持的容器时，须取消复制，避免合成界面崩溃或生成不完整的副本。
            com.thelongtravail.abyss.copy.FluidCopyFailures.report("preview", unsupported);
            return ItemStack.EMPTY;
        }
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput c) {
        var out = NonNullList.withSize(c.size(), ItemStack.EMPTY);
        var in = input(c);
        var access = lookups.get(c);
        if (in != null && access != null && PerfectFluidCopies.returnsOriginal(in.target, access)) {
            var original = in.target.copy();
            original.setCount(1);
            out.set(in.slot, original);
        }
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRegistry.PERFECT_FLUID_COPY.get();
    }
}
