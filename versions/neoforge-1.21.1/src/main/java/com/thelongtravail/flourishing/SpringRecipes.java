package com.thelongtravail.flourishing;

import com.thelongtravail.registry.RegisteredItems;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thelongtravail.config.FlourishingItemsConfig;
import com.thelongtravail.registry.ModRegistry;
import net.minecraft.core.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import java.util.*;

public final class SpringRecipes {
    public static final class Crown extends ShapedRecipe {
        public final Flower flower;

        public Crown(ShapedRecipe base, Flower flower) {
            super(
                    base.getGroup(),
                    base.category(),
                    base.pattern,
                    crown(flower),
                    base.showNotification());
            this.flower = flower;
        }

        @Override
        public boolean matches(CraftingInput c, Level level) {
            return enabled(flower, level) && super.matches(c, level);
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return ModRegistry.SPRING_CROWN_RECIPE.get();
        }
    }

    public static ItemStack crown(Flower f) {
        if (!ModRegistry.SPRING_CORNER.isBound()) return ItemStack.EMPTY;
        ItemStack s = new ItemStack(ModRegistry.SPRING_CORNER.get());
        FlowerData.write(s, List.of(f));
        return s;
    }

    private static boolean enabled(Flower f, Level level) {
        return f.craftable()
                && (level.isClientSide
                        ? FlourishingItemsConfig.shownEnabled(f)
                        : FlourishingItemsConfig.ENABLED.get(f).get());
    }

    public static final class CrownSerializer implements RecipeSerializer<Crown> {
        private static final Codec<Flower> FLOWER = Codec.STRING.comapFlatMap(id -> {
            Flower flower = Flower.parse(id);
            return flower == null ? DataResult.error(() -> "Unknown crown flower: " + id)
                    : DataResult.success(flower);
        }, flower -> flower.id);
        private static final MapCodec<Crown> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        ShapedRecipe.Serializer.CODEC.forGetter((Crown recipe) -> recipe),
                        FLOWER.fieldOf("flower").forGetter(recipe -> recipe.flower)
                ).apply(instance, Crown::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, Crown> STREAM_CODEC =
                StreamCodec.of((buffer, recipe) -> {
                    buffer.writeEnum(recipe.flower);
                    ShapedRecipe.Serializer.STREAM_CODEC.encode(buffer, recipe);
                }, buffer -> {
                    Flower flower = buffer.readEnum(Flower.class);
                    return new Crown(ShapedRecipe.Serializer.STREAM_CODEC.decode(buffer), flower);
                });

        @Override
        public MapCodec<Crown> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, Crown> streamCodec() {
            return STREAM_CODEC;
        }
    }

    public static final class Change extends CustomRecipe {
        public Change(CraftingBookCategory category) {
            super(category);
        }

        private record Input(ItemStack crown, Flower flower, boolean wash) {}

        private Input input(CraftingInput c) {
            ItemStack crown = ItemStack.EMPTY;
            Flower flower = null;
            boolean wash = false;
            int other = 0;
            for (int i = 0; i < c.size(); i++) {
                ItemStack s = c.getItem(i);
                if (s.isEmpty()) continue;
                if (RegisteredItems.is(s, ModRegistry.SPRING_CORNER)) {
                    if (!crown.isEmpty()) return null;
                    crown = s;
                } else {
                    other++;
                    if (s.is(Items.WATER_BUCKET)) wash = true;
                    else {
                        flower = Flower.of(s);
                        if (flower == null) return null;
                    }
                }
            }
            return crown.isEmpty() || other != 1 ? null : new Input(crown, flower, wash);
        }

        @Override
        public boolean matches(CraftingInput c, Level level) {
            Input in = input(c);
            if (in == null) return false;
            var flowers = FlowerData.read(in.crown);
            return in.wash
                    ? flowers.size() > 1
                    : enabled(in.flower, level)
                            && flowers.size() < 3
                            && !flowers.contains(in.flower);
        }

        @Override
        public ItemStack assemble(CraftingInput c, HolderLookup.Provider access) {
            Input in = input(c);
            if (in == null) return ItemStack.EMPTY;
            var flowers = FlowerData.read(in.crown);
            if (in.wash && flowers.size() <= 1) return ItemStack.EMPTY;
            if (in.wash) flowers = new ArrayList<>(flowers.subList(0, 1));
            else {
                if (flowers.size() >= 3 || flowers.contains(in.flower)) return ItemStack.EMPTY;
                flowers.add(in.flower);
            }
            ItemStack out = in.crown.copy();
            out.setCount(1);
            FlowerData.write(out, flowers);
            return out;
        }

        @Override
        public boolean canCraftInDimensions(int w, int h) {
            return w * h >= 2;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return ModRegistry.SPRING_CHANGE_RECIPE.get();
        }

        @Override
        public NonNullList<ItemStack> getRemainingItems(CraftingInput c) {
            NonNullList<ItemStack> result =
                    NonNullList.withSize(c.size(), ItemStack.EMPTY);
            for (int i = 0; i < c.size(); i++)
                if (c.getItem(i).is(Items.WATER_BUCKET)) result.set(i, new ItemStack(Items.BUCKET));
            return result;
        }
    }
}
