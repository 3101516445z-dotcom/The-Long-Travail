package com.thelongtravail.client.catalog;

import static com.thelongtravail.text.DisplayNumbers.number;
import static com.thelongtravail.text.DisplayNumbers.percent;

import com.thelongtravail.client.TooltipTranslations;
import com.thelongtravail.config.EffectConfig;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.network.TooltipConfigSync;

import net.minecraft.network.chat.Component;

final class EffectCards {
    private static final String ROMAN = "ⅠⅡⅢⅣⅤⅥⅦⅧⅨⅩⅪⅫ";

    static Component amongAllThings(String prefix) {
        var body = TooltipTranslations.text(prefix + ".body");
        if (value("effects.among_all_things.immuneToKill",
                TravailConfig.AMONG_ALL_THINGS_IMMUNE_TO_KILL.get() ? 1 : 0) == 0)
            body.append("\n").append(TooltipTranslations.text(prefix + ".kill_exception"));
        return body;
    }

    static Object[] arguments(String id) {
        String prefix = "effects." + id + ".";
        return switch (id) {
            case "solar_flame" -> new Object[] {
                number(value(prefix + "fireWeaknessMultiplier", EffectConfig.FIRE_WEAKNESS.get()))
            };
            case "physical_purification", "magic_purification" -> {
                boolean magic = id.equals("magic_purification");
                yield new Object[] {
                    percent(value(prefix + "reductionPerLevel",
                            (magic ? EffectConfig.MAGIC_PER_LEVEL : EffectConfig.PHYSICAL_PER_LEVEL)
                                    .get())),
                    percent(value(prefix + "maxReduction",
                            (magic ? EffectConfig.MAGIC_CAP : EffectConfig.PHYSICAL_CAP).get()))
                };
            }
            case "mara_transformation" -> new Object[] {
                percent(value(prefix + "damageBonus", EffectConfig.MARA_DAMAGE.get())),
                level((int) value(prefix + "witherLevel", EffectConfig.MARA_WITHER_LEVEL.get())),
                number(value(prefix + "witherSeconds", EffectConfig.MARA_WITHER_SECONDS.get())),
                percent(value(prefix + "healthLossPerSecond", EffectConfig.MARA_LOSS.get()))
            };
            case "hatred_fire" -> new Object[] {
                number(value(prefix + "onHitSeconds", EffectConfig.HATRED_SECONDS.get()))
            };
            case "revival" -> new Object[] {
                percent(value(prefix + "outgoingDamageReduction", EffectConfig.REVIVAL_DAMAGE.get())),
                percent(value(prefix + "speedReduction", EffectConfig.REVIVAL_SPEED.get()))
            };
            default -> new Object[0];
        };
    }

    private static double value(String key, double local) {
        return TooltipConfigSync.decimal(key, local);
    }

    private static String level(int n) {
        return n > 0 && n <= ROMAN.length() ? ROMAN.substring(n - 1, n) : String.valueOf(n);
    }

    private EffectCards() {}
}
