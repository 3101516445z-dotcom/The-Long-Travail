package com.thelongtravail.abyss.abundance;

import com.mojang.serialization.MapCodec;
import com.thelongtravail.registry.ModRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

// 使用此序列化器的配方若包含蜂蜜瓶，将消耗容器而不返还玻璃瓶。
public final class LiquefiedAbundanceRecipe extends ShapelessRecipe {
    public LiquefiedAbundanceRecipe(ShapelessRecipe base) {
        super(
                base.getGroup(),
                base.category(),
                base.getResultItem(RegistryAccess.EMPTY),
                base.getIngredients());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput grid) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(grid);
        for (int slot = 0; slot < grid.size(); slot++) {
            if (grid.getItem(slot).is(Items.HONEY_BOTTLE)) remaining.set(slot, ItemStack.EMPTY);
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRegistry.LIQUEFIED_ABUNDANCE_RECIPE.get();
    }

    public static final class Serializer implements RecipeSerializer<LiquefiedAbundanceRecipe> {
        private static final MapCodec<LiquefiedAbundanceRecipe> CODEC =
                RecipeSerializer.SHAPELESS_RECIPE.codec().xmap(LiquefiedAbundanceRecipe::new, recipe -> recipe);
        private static final StreamCodec<RegistryFriendlyByteBuf, LiquefiedAbundanceRecipe> STREAM_CODEC =
                ShapelessRecipe.Serializer.STREAM_CODEC.map(LiquefiedAbundanceRecipe::new, recipe -> recipe);

        @Override
        public MapCodec<LiquefiedAbundanceRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, LiquefiedAbundanceRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
