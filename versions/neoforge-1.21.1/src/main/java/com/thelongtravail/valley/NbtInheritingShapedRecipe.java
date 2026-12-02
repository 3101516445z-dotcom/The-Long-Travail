package com.thelongtravail.valley;

import com.mojang.serialization.MapCodec;
import com.thelongtravail.registry.ModRegistry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

public final class NbtInheritingShapedRecipe extends ShapedRecipe {
    private final Ingredient nbtSource;
    private final boolean repair;

    public NbtInheritingShapedRecipe(
            ShapedRecipe base, Ingredient nbtSource, boolean repair) {
        super(
                base.getGroup(),
                base.category(),
                base.pattern,
                base.getResultItem(RegistryAccess.EMPTY), base.showNotification());
        this.nbtSource = nbtSource;
        this.repair = repair;
    }

    @Override
    public ItemStack assemble(CraftingInput grid, net.minecraft.core.HolderLookup.Provider access) {
        ItemStack result = super.assemble(grid, access);
        for (int i = 0; i < grid.size(); i++) {
            ItemStack source = grid.getItem(i);
            if (!source.isEmpty() && nbtSource.test(source)) {
                result.applyComponents(source.getComponentsPatch());
                if (repair) result.setDamageValue(0);
                return result;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRegistry.TREMOR_RECIPE.get();
    }

    public static final class Serializer implements RecipeSerializer<NbtInheritingShapedRecipe> {
        private static final MapCodec<NbtInheritingShapedRecipe> CODEC =
                com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(instance -> instance.group(
                        ShapedRecipe.Serializer.CODEC.forGetter((NbtInheritingShapedRecipe recipe) -> recipe),
                        Ingredient.CODEC_NONEMPTY.fieldOf("nbt_source").forGetter(recipe -> recipe.nbtSource),
                        com.mojang.serialization.Codec.BOOL.optionalFieldOf("repair", false).forGetter(recipe -> recipe.repair)
                ).apply(instance, NbtInheritingShapedRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, NbtInheritingShapedRecipe> STREAM_CODEC =
                StreamCodec.composite(ShapedRecipe.Serializer.STREAM_CODEC, recipe -> recipe,
                        Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.nbtSource,
                        net.minecraft.network.codec.ByteBufCodecs.BOOL, recipe -> recipe.repair,
                        NbtInheritingShapedRecipe::new);

        @Override
        public MapCodec<NbtInheritingShapedRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, NbtInheritingShapedRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
