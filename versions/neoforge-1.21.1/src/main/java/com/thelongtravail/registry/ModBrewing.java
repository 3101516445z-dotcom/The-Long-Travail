package com.thelongtravail.registry;

import com.thelongtravail.config.ItemAcquisitionConfig;
import com.thelongtravail.TheLongTravail;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class ModBrewing {
    @SubscribeEvent
    public static void setup(RegisterBrewingRecipesEvent event) {
        if (!ModRegistry.LIQUEFIED_ABUNDANCE.isBound()
                || !ItemAcquisitionConfig.enabled("liquefied_abundance")) return;
        event.getBuilder().addRecipe(
                                Ingredient.of(Items.DRAGON_BREATH),
                                Ingredient.of(Items.AMETHYST_SHARD),
                                new ItemStack(ModRegistry.LIQUEFIED_ABUNDANCE.get()));
    }

    private ModBrewing() {}
}
