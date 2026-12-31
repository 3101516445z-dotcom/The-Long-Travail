package com.thelongtravail.client.catalog;

import com.thelongtravail.config.*;
import com.thelongtravail.network.TooltipConfigSync;

import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.util.*;

// 穷遐拾遗正文复用服务端同步参数。
public final class CatalogFarReachDetails {
    private static Component line(String key, Object... args) {
        return com.thelongtravail.client.TooltipTranslations.text(
                "gui.the_long_travail.catalog.far." + key, args);
    }

    private static void section(List<Component> out, String key) {
        out.add(Component.empty());
        out.add(CatalogTextStyle.heading(line(key)));
    }

    private static double value(String key) {
        double fallback =
                key.startsWith("sun_chaser.")
                        ? SunBladeConfig.value(key)
                        : key.startsWith("don_quixote.") || key.startsWith("babel.")
                                ? FarReachRelicsConfig.value(key)
                                : key.equals("icarus.erosionSeconds")
                                        ? FarReachItemsConfig.EROSION_SECONDS.get()
                                        : FarReachItemsConfig.get(key);
        return TooltipConfigSync.decimal(
                (key.startsWith("sun_chaser.") ? "sunBlade." : "farItem.") + key, fallback);
    }

    private static String n(String key, int scale) {
        return number(value(key), scale);
    }

    private static String number(double value, int scale) {
        return BigDecimal.valueOf(value)
                .multiply(BigDecimal.valueOf(scale))
                .stripTrailingZeros()
                .toPlainString();
    }

    public record Knockback(double base, double perLevel, double cap) {
        public boolean disabled() {
            return cap <= 0 || (base <= 0 && perLevel <= 0);
        }

        public boolean scales() {
            return perLevel > 0 && base < cap;
        }
    }

    public static Knockback knockback() {
        return new Knockback(value("prime_mover.baseDistance"),
                value("prime_mover.distancePerKnockback"), value("prime_mover.maxDistance"));
    }

    private static void bullets(List<Component> out, Component... rows) {
        CatalogTextStyle.bullets(out, java.util.Arrays.asList(rows), CatalogFarReachDetails::line);
    }

    public static List<Component> details(String id) {
        if (id.equals("horizon_theory"))
            return CatalogThemeItemDetails.details(id, CatalogEntries.byId(id).stack());
        var out = new ArrayList<Component>();
        switch (id) {
            case "golden_age" -> {
                out.add(line("gold.0"));
                out.add(Component.empty());
                out.add(line("gold.1"));
                out.add(line("gold.2", n("golden_age.waterTime", 1), n("golden_age.range", 1)));
                section(out, "gold.malice");
                out.add(line("gold.3", n("golden_age.enchantmentChance", 100)));
                section(out, "gold.witness");
                out.add(line("gold.4", n("golden_age.foodChance", 100)));
            }
            case "icarus" -> {
                out.add(CatalogTextStyle.heading(line("icarus.0")));
                bullets(
                        out,
                        line("icarus.1"),
                        line("icarus.2"),
                        line("icarus.3", n("icarus.erosionSeconds", 1)));
                out.add(line("icarus.4"));
                section(out, "malice");
                out.add(line("icarus.5", n("icarus.malicePeak", 100)));
                String peak =
                        new BigDecimal(n("icarus.malicePeak", 100))
                                .add(new BigDecimal(n("icarus.sunnyExtraPeak", 100)))
                                .stripTrailingZeros()
                                .toPlainString();
                out.add(line("icarus.6", peak));
                section(out, "witness");
                bullets(out, line("icarus.7"), line("icarus.8", n("icarus.witnessBonus", 100)));
            }
            case "don_quixote" -> {
                out.add(CatalogTextStyle.heading(line("quixote.0")));
                bullets(
                        out,
                        line("quixote.1", n("don_quixote.sizeFactor", 100)),
                        line("quixote.size_cap", n("don_quixote.maxBonus", 100)));
                section(out, "malice");
                bullets(
                        out,
                        line(
                                "quixote.2",
                                n("don_quixote.healthRatio", 1),
                                n("don_quixote.trueFraction", 100)),
                        line("quixote.4", n("don_quixote.strikeInterval", 1)));
                section(out, "witness");
                bullets(
                        out,
                        line(
                                "quixote.3",
                                n("don_quixote.witnessThreshold", 100),
                                n("don_quixote.reduction", 100),
                                n("don_quixote.duration", 1)),
                        line("quixote.4", n("don_quixote.cooldown", 1)));
            }
            case "tower_of_babel" -> {
                out.add(line("babel.0"));
                out.add(line("babel.1"));
                section(out, "malice");
                bullets(
                        out,
                        line("babel.2", n("babel.priceFactor", 100)),
                        line(
                                "babel.3",
                                n("babel.restockRange", 1),
                                n("babel.restockSeconds", 1),
                                n("babel.restocksPerDay", 1)));
                out.add(line("babel.4"));
                out.add(line("babel.5"));
            }
            case "prime_mover" -> {
                var push = knockback();
                out.add(CatalogTextStyle.heading(line("prime.0")));
                if (push.disabled()) {
                    out.add(line("prime.disabled"));
                    break;
                }
                Component distance = push.scales()
                        ? line("prime.distance", number(push.base(), 1),
                                number(push.perLevel(), 1), number(push.cap(), 1))
                        : line("prime.fixed", number(Math.min(push.base(), push.cap()), 1));
                bullets(out, line("prime.1"), distance, line("prime.draw"), line("prime.exempt"));
                section(out, "malice");
                bullets(out, line("prime.malice"), line("prime.double", n("prime_mover.doublingDistance", 1)));
                section(out, "witness");
                bullets(out, line("prime.witness"), line("prime.impact", n("prime_mover.impactFraction", 100)),
                        line("prime.vertical"));
            }
            case "sun_chaser" -> {
                out.add(CatalogTextStyle.heading(line("sun.0")));
                bullets(out, line("sun.1", CatalogTextStyle.gold("fire_lava")),
                        line("sun.2", n("sun_chaser.healing", 1), CatalogTextStyle.gold("health")));
                section(out, "malice");
                bullets(
                        out,
                        line("sun.4", n("sun_chaser.projectileBonus", 100)),
                        line("sun.5", n("sun_chaser.ragingEnvironmentBonus", 100)));
                section(out, "witness");
                bullets(
                        out,
                        line("sun.6", n("sun_chaser.suppressionSeconds", 1)),
                        line(
                                "sun.7",
                                n("sun_chaser.strikeFraction", 100),
                                n("sun_chaser.strikeCooldownSeconds", 1)));
            }
            default -> throw new IllegalArgumentException(id);
        }
        return out;
    }

    private CatalogFarReachDetails() {}
}
