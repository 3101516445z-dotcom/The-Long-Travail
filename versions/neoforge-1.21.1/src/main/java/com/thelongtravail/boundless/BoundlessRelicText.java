package com.thelongtravail.boundless;

import com.thelongtravail.config.BoundlessItemsConfig;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.text.DisplayNumbers;
import com.thelongtravail.text.TooltipStyle;

import net.minecraft.network.chat.Component;

import java.util.*;

public final class BoundlessRelicText {
    static String number(String key, double scale) {
        double value =
                TooltipConfigSync.decimal("boundlessItem." + key, BoundlessItemsConfig.get(key));
        return DisplayNumbers.number(value * scale);
    }

    public static String dreamDuration() {
        return number("dream.duration", 1);
    }

    public static Component princeHeight() {
        String height = number("prince.stepHeight", 1);
        return height.equals("1")
                ? Component.translatable("tooltip.the_long_travail.little_prince.one")
                : Component.translatable("tooltip.the_long_travail.little_prince.height", height);
    }

    public static Component toggleMessage(boolean enabled) {
        return TooltipStyle.coloredLine(
                Component.translatable(
                                "message.the_long_travail.lorentz." + (enabled ? "on" : "off"))
                        .withStyle(style -> style.withColor(TooltipStyle.BODY_COLOR)));
    }

    private BoundlessRelicText() {}
}
