package com.thelongtravail.client;

import com.thelongtravail.item.ThemedFoodItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.ArrayList;
import java.util.List;

// 缺少可选食品显示模组时，补充效果文字与营养图示。
@EventBusSubscriber(modid = "the_long_travail", value = Dist.CLIENT)
public final class FoodTooltips {
    public static List<Component> summary(ItemStack stack) {
        var lines = new ArrayList<Component>();
        if (com.thelongtravail.registry.ModRegistry.MOON_TOAD_PASTRY.isBound()
                && stack.is(com.thelongtravail.registry.ModRegistry.MOON_TOAD_PASTRY.get()))
            lines.add(ThemeTooltips.text("moon_toad_pastry.obtain"));
        if (com.thelongtravail.compat.farmersdelight.FarmersDelightTooltips.append(stack, lines))
            return lines;
        var mc = Minecraft.getInstance();
        var effects =
                stack.getFoodProperties(mc.player).effects().stream()
                        .map(FoodProperties.PossibleEffect::effect)
                        .toList();
        float tickRate = mc.level == null ? 20F : mc.level.tickRateManager().tickrate();
        PotionContents.addPotionTooltip(effects, lines::add, 1F, tickRate);
        return lines;
    }

    @SubscribeEvent
    public static void gather(
            net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents event) {
        if (event.getItemStack().getItem() instanceof ThemedFoodItem
                && !ModList.get().isLoaded("appleskin"))
            event.getTooltipElements()
                    .add(
                            com.mojang.datafixers.util.Either.right(
                                    new FoodIcons(event.getItemStack())));
    }

    @EventBusSubscriber(
            modid = "the_long_travail",
            bus = EventBusSubscriber.Bus.MOD,
            value = Dist.CLIENT)
    public static final class Factories {
        @SubscribeEvent
        public static void register(
                net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent
                        event) {
            event.register(FoodIcons.class, component -> component);
        }
    }

    private static final class FoodIcons
            implements net.minecraft.world.inventory.tooltip.TooltipComponent,
                    net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent {
        private static final ResourceLocation EMPTY =
                ResourceLocation.withDefaultNamespace("hud/food_empty");
        private static final ResourceLocation EMPTY_HUNGER =
                ResourceLocation.withDefaultNamespace("hud/food_empty_hunger");
        private static final ResourceLocation HALF =
                ResourceLocation.withDefaultNamespace("hud/food_half");
        private static final ResourceLocation HALF_HUNGER =
                ResourceLocation.withDefaultNamespace("hud/food_half_hunger");
        private static final ResourceLocation FULL =
                ResourceLocation.withDefaultNamespace("hud/food_full");
        private static final ResourceLocation FULL_HUNGER =
                ResourceLocation.withDefaultNamespace("hud/food_full_hunger");
        private static final ResourceLocation SATURATION =
                ResourceLocation.fromNamespaceAndPath(
                        "the_long_travail", "textures/gui/food-saturation.png");
        private final int hunger;
        private final float saturation;
        private final boolean rotten;

        private FoodIcons(ItemStack stack) {
            var food = stack.getFoodProperties(Minecraft.getInstance().player);
            hunger = food.nutrition();
            saturation = food.saturation();
            rotten =
                    food.effects().stream()
                            .anyMatch(
                                    pair ->
                                            pair.effect().getEffect().value().getCategory()
                                                    == net.minecraft.world.effect.MobEffectCategory
                                                            .HARMFUL);
        }

        @Override
        public int getHeight() {
            return 20;
        }

        @Override
        public int getWidth(net.minecraft.client.gui.Font font) {
            return Math.max(
                            (int) Math.ceil(hunger / 2.0) * 9,
                            (int) Math.ceil(saturation / 2.0) * 7)
                    + 2;
        }

        @Override
        public void renderImage(
                net.minecraft.client.gui.Font font, int x, int y, GuiGraphics graphics) {
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            int hungerIcons = (hunger + 1) / 2;
            for (int i = 0; i < hungerIcons; i++) {
                int px = x + (hungerIcons - 1 - i) * 9;
                graphics.blitSprite(rotten ? EMPTY_HUNGER : EMPTY, px, y, 9, 9);
                boolean half = hunger - i * 2 == 1;
                var fill = rotten ? (half ? HALF_HUNGER : FULL_HUNGER) : (half ? HALF : FULL);
                graphics.blitSprite(fill, px, y, 9, 9);
            }
            int saturationIcons = (int) Math.ceil(saturation / 2);
            for (int i = 0; i < saturationIcons; i++) {
                float part = (saturation - i * 2) / 2;
                float u = part >= 1 ? 21 : part > .5 ? 14 : part > .25 ? 7 : 0;
                graphics.blit(
                        SATURATION,
                        x + (saturationIcons - 1 - i) * 7,
                        y + 10,
                        0,
                        u,
                        27f,
                        7,
                        7,
                        256,
                        256);
            }
            com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        }
    }
}
