package com.thelongtravail.client.catalog;

import static com.thelongtravail.text.DisplayNumbers.number;

import com.thelongtravail.config.ThemeItemConfig;
import com.thelongtravail.item.ThemeItemText;
import com.thelongtravail.item.ThemedFoodItem;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

// 六件补充主题物品的正文共用配置读取和食物效果格式，保持同步数值与效果顺序一致。
final class CatalogThemeItemDetails {
    private static double value(String key) {
        return ThemeItemConfig.display(key);
    }

    public static List<Component> details(String id, ItemStack stack) {
        var lines = new java.util.ArrayList<Component>();
        Object[] args =
                switch (id) {
                    case "sea_in_a_bottle" ->
                            new Object[] {
                                (int) value(id + ".extraSlots"),
                                value(id + ".healingBonus") * 100,
                                value(id + ".magicBonus") * 100
                            };
                    case "horizon_theory" ->
                            new Object[] {
                                value(id + ".damageCap") * 100,
                                value(id + ".invulnerabilitySeconds"),
                                value(id + ".maliceHeightDifference"),
                                value(id + ".witnessHeightDifference"),
                                value(id + ".heightDamageBonus") * 100
                            };
                    case "last_affairs" ->
                            new Object[] {
                                value(id + ".holdSeconds"), value(id + ".revivalSeconds")
                            };
                    case "holy_fool" ->
                            new Object[] {
                                value(id + ".durationSeconds"),
                                value(id + ".cooldownSeconds"),
                                ThemeItemText.whisperKey.get()
                            };
                    default ->
                            new Object[] {
                                (int) value(id + ".nutrition"), value(id + ".saturation")
                            };
                };
        for (int i = 0; i < args.length; i++) if (args[i] instanceof Double n) args[i] = number(n);
        var text =
                com.thelongtravail.text.TooltipStyle.coloredLine(
                        Component.translatable(
                                "gui.the_long_travail.catalog.theme_items." + id + ".details",
                                args));
        boolean foodHeading = id.equals("moon_toad_pastry") || id.equals("living_flesh");
        if (foodHeading) lines.add(CatalogTextStyle.heading(text));
        else appendLines(text, lines);
        if (foodHeading) {
            var food = ((ThemedFoodItem) stack.getItem()).food(true);
            var effects = food.effects();
            for (int i = 0; i < effects.size(); i++) {
                var effect = effects.get(i).effect();
                String rank =
                        effect.getAmplifier() == 0
                                ? ""
                                : com.thelongtravail.flourishing.FlowerDescriptions.effectLevel(
                                        effect.getAmplifier() + 1);
                lines.add(
                        Component.translatable(
                                "gui.the_long_travail.catalog.theme_items.food.effect"
                                        + (i == effects.size() - 1 ? ".last" : ""),
                                effect.getEffect().value().getDisplayName(),
                                rank,
                                number(effect.getDuration() / 20.0)));
            }
            lines.add(Component.empty());
            lines.add(
                    Component.translatable(
                            "gui.the_long_travail.catalog.theme_items.food.always_edible"));
            if (id.equals("moon_toad_pastry")) {
                lines.add(Component.empty());
                lines.add(
                        Component.translatable(
                                "gui.the_long_travail.catalog.theme_items.moon_toad_pastry.harvest"));
            }
        }
        return lines;
    }

    private static void appendLines(Component text, List<Component> lines) {
        net.minecraft.network.chat.MutableComponent[] current = {Component.empty()};
        text.visit(
                (style, fragment) -> {
                    String[] parts = fragment.split("\\n", -1);
                    for (int i = 0; i < parts.length; i++) {
                        if (i > 0) {
                            lines.add(current[0]);
                            current[0] = Component.empty();
                        }
                        current[0].append(Component.literal(parts[i]).setStyle(style));
                    }
                    return java.util.Optional.empty();
                },
                net.minecraft.network.chat.Style.EMPTY);
        lines.add(current[0]);
    }

    private CatalogThemeItemDetails() {}
}
