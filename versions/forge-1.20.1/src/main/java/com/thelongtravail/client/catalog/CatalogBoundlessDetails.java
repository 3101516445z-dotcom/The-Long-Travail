package com.thelongtravail.client.catalog;

import com.thelongtravail.boundless.BoundlessTooltips;
import com.thelongtravail.boundless.delay.LordsDelayItem;
import com.thelongtravail.config.BoundlessItemsConfig;
import com.thelongtravail.network.TooltipConfigSync;

import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// 数值从服务端同步的配置快照读取。
public final class CatalogBoundlessDetails {
    private static Component line(String key, Object... args) {
        return com.thelongtravail.client.TooltipTranslations.text(
                "gui.the_long_travail.catalog.boundless." + key, args);
    }

    private static double value(String key) {
        return TooltipConfigSync.decimal("boundlessItem." + key, BoundlessItemsConfig.get(key));
    }

    private static String n(String key, int multiplier) {
        return number(value(key), multiplier);
    }

    private static String number(double value, int multiplier) {
        return BigDecimal.valueOf(value)
                .multiply(BigDecimal.valueOf(multiplier))
                .stripTrailingZeros()
                .toPlainString();
    }

    private static Component landingText(String key, Object... args) {
        return com.thelongtravail.client.TooltipTranslations.text(
                "gui.the_long_travail.catalog.glossary.safe_landing." + key, args);
    }

    private static boolean landingCheck(String key, boolean fallback) {
        return TooltipConfigSync.integer("boundlessItem.dream." + key, fallback ? 1 : 0) != 0;
    }

    static Component safeLandingCard() {
        var checks = new ArrayList<Component>(3);
        if (landingCheck("preventBelowWorld", BoundlessItemsConfig.PREVENT_BELOW_WORLD.get()))
            checks.add(landingText("below_world"));
        if (landingCheck("preventSuffocation", BoundlessItemsConfig.PREVENT_SUFFOCATION.get()))
            checks.add(landingText("suffocation"));
        if (landingCheck("preventLava", BoundlessItemsConfig.PREVENT_LAVA.get()))
            checks.add(landingText("lava"));

        var body = Component.empty();
        // 由各语言决定并列条件的语序和连接词。
        switch (checks.size()) {
            case 1 -> body.append(landingText("one", checks.get(0)));
            case 2 -> body.append(landingText("two", checks.get(0), checks.get(1)));
            case 3 -> body.append(landingText("three", checks.get(0), checks.get(1), checks.get(2)));
        }
        double distance = value("dream.maxAirborneDistance");
        if (distance == 1) {
            body.append(landingText("distance_one"));
        } else if (distance > 0) {
            String blocks = BigDecimal.valueOf(distance).stripTrailingZeros().toPlainString();
            body.append(landingText("distance", blocks));
        } else if (checks.isEmpty()) {
            body.append(landingText("bounds"));
        }
        return body.append(landingText("fall"));
    }

    private static void heading(List<Component> out, String key) {
        out.add(CatalogTextStyle.heading(line(key)));
    }

    private static void section(List<Component> out, String key) {
        out.add(Component.empty());
        heading(out, key);
    }

    private static void bullets(List<Component> out, Component... lines) {
        CatalogTextStyle.bullets(
                out, java.util.Arrays.asList(lines), CatalogBoundlessDetails::line);
    }

    public record DelayRates(double day, double random, double blocks, double entities, double spawn) {
        boolean local() {
            return random > 1 || spawn > 1;
        }
    }

    // 昼夜不占局部预算，随机刻与自然生成使用不同的半径。1 倍表示不额外更新。
    public static DelayRates delayRates() {
        double day = value("delay.maxTimeMultiplier");
        boolean local = day > 1 && value("delay.tickBudgetMillis") > 0;
        double random = local && value("delay.radius") > 0 ? day : 1;
        double spawn = local && value("delay.spawnRadius") > 0 ? day : 1;
        return new DelayRates(day, random,
                Math.min(random, value("delay.blockEntityMultiplier")),
                Math.min(random, value("delay.entityMultiplier")),
                Math.min(spawn, value("delay.spawnMultiplier")));
    }

    private static void delayAcceleration(List<Component> out, DelayRates rates) {
        out.add(line("delay.intro", n("delay.accelerationSeconds", 1)));
        section(out, "delay.speed");
        var speeds = new ArrayList<Component>();
        speeds.add(line("delay.day", number(rates.day(), 1)));
        if (rates.random() > 1) {
            String radius = n("delay.radius", 1);
            speeds.add(line("delay.random", radius, number(rates.random(), 1)));
            if (rates.blocks() > 1) speeds.add(line("delay.blocks", radius, number(rates.blocks(), 1)));
            if (rates.entities() > 1) speeds.add(line("delay.entities", radius, number(rates.entities(), 1)));
        }
        if (rates.spawn() > 1)
            speeds.add(line("delay.spawn", n("delay.spawnRadius", 1), number(rates.spawn(), 1)));
        CatalogTextStyle.bullets(out, speeds, CatalogBoundlessDetails::line);
        if (rates.local()) {
            section(out, "delay.rules");
            var rules = new ArrayList<Component>();
            rules.add(line("delay.range"));
            if (rates.random() > 1) rules.add(line("delay.exempt"));
            if (rates.spawn() > 1) rules.add(line("delay.cap"));
            if (rates.random() > 1) {
                rules.add(line("delay.redstone"));
                rules.add(line("delay.stop"));
            }
            CatalogTextStyle.bullets(out, rules, CatalogBoundlessDetails::line);
        }
        section(out, "delay.limits");
        bullets(out, line("delay.cycle"), line("delay.owner"), line("delay.end"));
        if (rates.local()) {
            out.add(Component.empty());
            out.add(line("delay.load").copy().withStyle(s -> s.withColor(CatalogTextStyle.MUTED)));
        }
    }

    private static Component delayMode(LordsDelayItem.Mode mode, DelayRates rates) {
        var label = CatalogTextStyle.goldName("tooltip.the_long_travail.summary.lords_delay.mode." + mode.key())
                .copy().append(line("delay.colon"));
        if (mode != LordsDelayItem.Mode.TIME) return line("delay." + mode.key(), label);
        return rates.day() > 1 ? line("delay.time", label, CatalogTextStyle.action("hold_use"))
                : line("delay.normal", label);
    }

    private static void delayDetails(List<Component> out) {
        var modes = LordsDelayItem.modes();
        var rates = delayRates();
        if (modes.contains(LordsDelayItem.Mode.TIME) && rates.day() > 1)
            delayAcceleration(out, rates);
        if (modes.size() == 1) {
            var only = modes.get(0);
            if (only == LordsDelayItem.Mode.TIME) {
                if (rates.day() <= 1) out.add(delayMode(only, rates));
                return;
            }
            if (only == LordsDelayItem.Mode.DISABLED) {
                out.add(line("delay.disabled"));
                return;
            }
            out.add(line("delay." + only.key() + "_single"));
        } else {
            if (!out.isEmpty()) out.add(Component.empty());
            heading(out, "delay.modes");
            out.add(line("delay.switch", CatalogTextStyle.action("use"),
                    CatalogTextStyle.goldName("item.the_long_travail.lords_delay")));
            var rows = modes.stream().map(mode -> delayMode(mode, rates)).toList();
            CatalogTextStyle.bullets(out, rows, CatalogBoundlessDetails::line);
            if (LordsDelayItem.GOETY) out.add(line("delay.keep"));
        }
        out.add(line(modes.size() == 1 ? "delay.bonus_single" : "delay.bonus",
                n("delay.castTimeReduction", 100), n("delay.cooldownReduction", 100)));
    }

    public static List<Component> details(String id) {
        if (id.equals("holy_fool"))
            return CatalogThemeItemDetails.details(id, CatalogEntries.byId(id).stack());
        var out = new ArrayList<Component>();
        switch (id) {
            case "free_and_easy_wandering" -> {
                heading(out, "dream.skill");
                bullets(
                        out,
                        line("dream.0", BoundlessTooltips.dreamKey.get(), n("dream.duration", 1)),
                        line("dream.1"),
                        line("dream.2", n("dream.cooldown", 1)));
                section(out, "dream.landing");
                bullets(out, line("dream.3"), line("dream.4"), line("dream.5"));
            }
            case "star_voice" -> {
                heading(out, "malice");
                out.add(line("star.0", n("star.maliceChance", 100), n("star.maliceDuration", 1)));
                out.add(line("star.interval", n("star.maliceInterval", 1)));
                section(out, "witness");
                out.add(line("star.1", n("star.witnessChance", 100), n("star.witnessDuration", 1)));
                out.add(line("star.interval", n("star.witnessInterval", 1)));
                out.add(line("star.2", n("star.witnessCooldown", 1)));
                section(out, "star.heading");
                out.add(line("star.7"));
                out.add(line("star.3", n("star.radius", 1)));
                out.add(line("star.4"));
                section(out, "star.group_heading");
                out.add(line("star.5"));
                out.add(line("star.6", n("star.groupLimit", 1)));
                out.add(line("star.8"));
                out.add(line("star.9"));
            }
            case "little_prince" -> {
                out.add(CatalogTextStyle.heading(line("prince.0")));
                bullets(out, line("prince.flight"), line("prince.step", n("prince.stepHeight", 1)));
            }
            case "lorentz_fantasy" -> {
                out.add(CatalogTextStyle.heading(line("lorentz.0")));
                bullets(
                        out,
                        line("lorentz.gravity"),
                        line("lorentz.piercing", n("lorentz.pierce", 1)));
                out.add(line("lorentz.1"));
                section(out, "malice");
                bullets(
                        out,
                        line("lorentz.2", n("lorentz.critical", 100)),
                        line("lorentz.3", n("lorentz.damage", 100)),
                        line("lorentz.4", n("lorentz.headshot", 100)));
                section(out, "witness");
                out.add(line("lorentz.5", n("lorentz.voidRatio", 100)));
                out.add(line("lorentz.6", n("lorentz.interval", 1)));
            }
            case "lords_delay" -> delayDetails(out);
            case "ancient_strange_tales" -> {
                out.add(line("tales.0"));
                out.add(line("tales.1"));
                out.add(Component.empty());
                out.add(CatalogTextStyle.heading(line("tales.levels")));
                bullets(out, line("tales.2"), line("tales.3"));
                out.add(Component.empty());
                out.add(CatalogTextStyle.heading(line("tales.materials")));
                bullets(out, line("tales.4"), line("tales.5"), line("tales.6"));
                out.add(Component.empty());
                out.add(line("tales.7"));
                out.add(line("tales.8"));
                section(out, "tales.filter");
                bullets(out, line("tales.9"), line("tales.10"));
                section(out, "tales.limits");
                bullets(out, line("tales.11"), line("tales.12"), line("tales.13"));
            }
            default -> throw new IllegalArgumentException(id);
        }
        return out;
    }

    private CatalogBoundlessDetails() {}
}
