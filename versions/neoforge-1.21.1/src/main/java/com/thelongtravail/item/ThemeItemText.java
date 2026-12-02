package com.thelongtravail.item;

import static com.thelongtravail.text.DisplayNumbers.number;

import com.thelongtravail.config.ThemeItemConfig;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ThemeItemText {
    public static java.util.function.Supplier<Component> whisperKey = Component::empty;

    public static void summary(String id, ItemStack stack, List<Component> lines) {
        Object[] args =
                switch (id) {
                    case "sea_in_a_bottle" -> new Object[] {(int) value(id + ".extraSlots")};
                    case "holy_fool" ->
                            new Object[] {whisperKey.get(), number(value(id + ".durationSeconds"))};
                    case "last_affairs" ->
                            new Object[] {
                                Component.translatable(
                                        "tooltip.the_long_travail.last_affairs.destination."
                                                + (LastAffairsItem.spawn(stack)
                                                        ? "spawn"
                                                        : "death"))
                            };
                    default -> new Object[] {};
                };
        appendLines(
                com.thelongtravail.text.TooltipStyle.coloredLine(
                        Component.translatable(
                                        "tooltip.the_long_travail.summary.theme_items." + id, args)
                                .withStyle(
                                        style ->
                                                style.withColor(
                                                        com.thelongtravail.text.TooltipStyle
                                                                .BODY_COLOR))),
                lines);
    }

    private static double value(String key) {
        return ThemeItemConfig.display(key);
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

    private ThemeItemText() {}
}
