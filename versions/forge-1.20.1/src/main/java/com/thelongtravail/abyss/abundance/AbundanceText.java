package com.thelongtravail.abyss.abundance;

import com.thelongtravail.text.TooltipStyle;

import net.minecraft.network.chat.Component;

import java.util.*;

public final class AbundanceText {
    private static Component text(String key, Object... args) {
        return Component.translatable("tooltip.the_long_travail.abundance." + key, args);
    }

    public static List<Component> summary() {
        return List.of(
                text("summary").copy().withStyle(style -> style.withColor(TooltipStyle.BODY_COLOR)),
                text("summary_switch")
                        .copy()
                        .withStyle(style -> style.withColor(TooltipStyle.BODY_COLOR)));
    }

    private AbundanceText() {}
}
