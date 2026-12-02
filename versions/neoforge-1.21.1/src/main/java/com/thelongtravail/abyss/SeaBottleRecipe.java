package com.thelongtravail.abyss;

import com.mojang.serialization.MapCodec;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public final class SeaBottleRecipe implements SmithingRecipe {

    @Override
    public boolean matches(SmithingRecipeInput grid, Level level) {
        return ModRegistry.SEA_IN_A_BOTTLE.isBound()
                && isTemplateIngredient(grid.getItem(0))
                && isBaseIngredient(grid.getItem(1))
                && isAdditionIngredient(grid.getItem(2));
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.is(Items.POTION) && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().filter(Potions.WATER::equals).isPresent();
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return stack.is(Items.HEART_OF_THE_SEA);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return BuiltInRegistries.ITEM
                .getKey(stack.getItem())
                .equals(ResourceLocation.fromNamespaceAndPath("the_long_travail", "boundless_essence"));
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput grid, HolderLookup.Provider access) {
        return getResultItem(access).copy();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider access) {
        return ModRegistry.SEA_IN_A_BOTTLE.isBound()
                ? new ItemStack(ModRegistry.SEA_IN_A_BOTTLE.get())
                : ItemStack.EMPTY;
    }


    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRegistry.SEA_BOTTLE_RECIPE.get();
    }

    @Override
    public boolean isIncomplete() {
        return !ModRegistry.SEA_IN_A_BOTTLE.isBound();
    }

    public static final class Serializer implements RecipeSerializer<SeaBottleRecipe> {
        private static final SeaBottleRecipe INSTANCE = new SeaBottleRecipe();
        @Override
        public MapCodec<SeaBottleRecipe> codec() {
            return MapCodec.unit(INSTANCE);
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SeaBottleRecipe> streamCodec() {
            return StreamCodec.unit(INSTANCE);
        }
    }
}
