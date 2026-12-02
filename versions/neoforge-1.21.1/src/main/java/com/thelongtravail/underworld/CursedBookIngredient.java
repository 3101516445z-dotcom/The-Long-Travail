package com.thelongtravail.underworld;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thelongtravail.TheLongTravail;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public record CursedBookIngredient(HolderGetter<Enchantment> enchantments) implements ICustomIngredient {
    private static final MapCodec<CursedBookIngredient> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(RegistryOps.retrieveGetter(Registries.ENCHANTMENT))
                    .apply(instance, CursedBookIngredient::new));
    private static final DeferredRegister<IngredientType<?>> INGREDIENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, TheLongTravail.MODID);
    private static final Supplier<IngredientType<CursedBookIngredient>> TYPE =
            INGREDIENTS.register("cursed_book", () -> new IngredientType<>(CODEC));

    public static void register(IEventBus bus) {
        INGREDIENTS.register(bus);
    }

    @Override
    public boolean test(ItemStack stack) {
        return stack.is(Items.ENCHANTED_BOOK) && EnchantmentHelper.getEnchantmentsForCrafting(stack)
                .keySet().stream().anyMatch(effect -> effect.is(EnchantmentTags.CURSE));
    }

    @Override
    public Stream<ItemStack> getItems() {
        return enchantments.get(EnchantmentTags.CURSE).stream()
                .flatMap(set -> set.stream())
                .map(effect -> EnchantedBookItem.createForEnchantment(new EnchantmentInstance(effect, 1)));
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return TYPE.get();
    }
}
