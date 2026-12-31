package com.thelongtravail.client.catalog;

import com.thelongtravail.config.*;
import com.thelongtravail.config.SwordLanternConfig;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.valley.canopy.CanopyBlock;
import com.thelongtravail.valley.canopy.CanopyBlockEntity;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

// 幽谷拾遗正文及补充卡片，复用服务端同步配置。
public final class CatalogValleyDetails {
    private static Component line(String key, Object... args) {
        return com.thelongtravail.client.TooltipTranslations.text(
                "gui.the_long_travail.catalog.valley." + key, args);
    }

    private static String number(double value) {
        return BigDecimal.valueOf(value)
                .setScale(6, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();
    }

    private static String percent(double value) {
        return number(value * 100);
    }

    private static double value(String key) {
        return DeepValleyItemsConfig.shown(key);
    }

    private static String stat(String key) {
        return percent(value("phosphophyllite." + key));
    }

    private static double lantern(String key) {
        double fallback =
                switch (key) {
                    case "memory" -> SwordLanternConfig.MEMORY.get();
                    case "timeout" -> SwordLanternConfig.TIMEOUT.get();
                    case "duration" -> SwordLanternConfig.DURATION.get();
                    case "radius" -> SwordLanternConfig.RADIUS.get();
                    case "crowdMinimum" -> SwordLanternConfig.CROWD_MINIMUM.get();
                    case "aloneBonus" -> SwordLanternConfig.ALONE_BONUS.get();
                    case "crowdBonus" -> SwordLanternConfig.CROWD_BONUS.get();
                    case "undeadBonus" -> SwordLanternConfig.UNDEAD_BONUS.get();
                    case "prolongedBonus" -> SwordLanternConfig.PROLONGED_BONUS.get();
                    case "lowHealthBonus" -> SwordLanternConfig.LOW_HEALTH_BONUS.get();
                    case "health" -> SwordLanternConfig.HEALTH.get();
                    default -> throw new IllegalArgumentException(key);
                };
        return TooltipConfigSync.decimal("swordLantern." + key, fallback);
    }

    public static Component card(String id) {
        String key = id.equals("lantern_enemies") ? "memory" : "timeout";
        return com.thelongtravail.client.TooltipTranslations.text(
                "gui.the_long_travail.catalog.glossary." + id + ".body", number(lantern(key)));
    }

    private static void heading(List<Component> out, String key) {
        out.add(CatalogTextStyle.heading(line(key)));
    }

    private static void section(List<Component> out, String key) {
        out.add(Component.empty());
        heading(out, key);
    }

    private static void bullets(List<Component> out, Component... rows) {
        CatalogTextStyle.bullets(out, java.util.Arrays.asList(rows), CatalogValleyDetails::line);
    }

    private static int canopy(String key) {
        return (int) value("canopy." + key);
    }

    private static String area(int radius, int height) {
        int width = 2 * radius + 1;
        return width + "×" + (2 * height + 1) + "×" + width;
    }

    private static void canopyDetails(List<Component> out) {
        int radius = canopy("radius"), height = canopy("verticalRadius");
        int margin = CanopyBlockEntity.COUNT_MARGIN;
        var name = CatalogTextStyle.goldName("block.the_long_travail." + CanopyBlock.ID);
        out.add(line("canopy.intro", canopy("activationRange"), name));
        out.add(line("canopy.use", CatalogTextStyle.action("empty_use"),
                CatalogTextStyle.action("empty_sneak_use")));
        section(out, "canopy.spawn");
        bullets(out, line("canopy.area", area(radius, height)),
                line("canopy.attempts", 2 * canopy("attempts"), 2 * canopy("darkAttempts")),
                line("canopy.pool"), line("canopy.attract", name));
        out.add(line("canopy.dark", canopy("darknessThreshold")));
        section(out, "canopy.fixed");
        bullets(out, line("canopy.spawner"), line("canopy.ignore"), line("canopy.resume"));
        out.add(line("canopy.type"));
        section(out, "canopy.limits");
        bullets(out, line("canopy.conditions"), line("canopy.exempt", name), line("canopy.invalid"),
                line("canopy.cap", area(radius + margin, height + margin), canopy("maxNearbyMobs")),
                line(CatalogGlossary.maidType() == null ? "canopy.count" : "canopy.count_maid"));
        out.add(line("canopy.overlap", name));
        section(out, "canopy.redstone");
        bullets(out, line("canopy.pause"), line("canopy.comparator"));
        out.add(Component.empty());
        out.add(line("canopy.load").copy().withStyle(s -> s.withColor(CatalogTextStyle.MUTED)));
    }

    public static List<Component> details(String id) {
        if (id.equals("last_affairs"))
            return CatalogThemeItemDetails.details(id, CatalogEntries.byId(id).stack());
        var out = new ArrayList<Component>();
        switch (id) {
            case "azrael" -> {
                heading(out, "malice");
                out.add(
                        line(
                                "azrael.0",
                                percent(
                                        TooltipConfigSync.decimal(
                                                "azrael.malice", AzraelConfig.MALICE.get()))));
                out.add(line("azrael.1"));
                section(out, "witness");
                out.add(
                        line(
                                "azrael.2",
                                percent(
                                        TooltipConfigSync.decimal(
                                                "azrael.target", AzraelConfig.targetChance())),
                                percent(
                                        TooltipConfigSync.decimal(
                                                "azrael.self", AzraelConfig.selfChance()))));
                out.add(line("azrael.3"));
            }
            case "sword_and_lantern" -> {
                out.add(line("lantern.0"));
                out.add(line("lantern.1"));
                out.add(line("lantern.2"));
                section(out, "lantern.heading");
                bullets(
                        out,
                        line("lantern.3", percent(lantern("aloneBonus"))),
                        line(
                                "lantern.4",
                                number(lantern("crowdMinimum")),
                                percent(lantern("crowdBonus"))),
                        line("lantern.5", percent(lantern("undeadBonus"))),
                        line(
                                "lantern.6",
                                number(lantern("duration") / 60),
                                percent(lantern("prolongedBonus"))),
                        line(
                                "lantern.7",
                                percent(lantern("health")),
                                percent(lantern("lowHealthBonus"))));
                out.add(line("lantern.8", number(lantern("radius"))));
            }
            case "phosphophyllite" -> {
                out.add(line("phos.intro"));
                out.add(Component.empty());
                heading(out, "malice");
                out.add(line("phos.malice", stat("maliceAttributes"), stat("maliceDamage")));
                section(out, "witness");
                bullets(
                        out,
                        line("phos.stats", stat("witnessAttributes"), stat("witnessDamage")),
                        line(
                                "phos.heal"
                                        + (com.thelongtravail.config.DeepValleyItemsConfig
                                                        .healingRequiresHealthLossDisplay()
                                                ? ".health_loss"
                                                : ""),
                                stat("healChance"),
                                stat("healFraction")));
                out.add(line("phos.end"));
            }
            case CanopyBlock.ID -> canopyDetails(out);
            case "underground_velvet" -> {
                double ore = value("underground_velvet.oreChance"),
                        mine = value("underground_velvet.mineshaftChance"),
                        city = value("underground_velvet.cityChance"),
                        divisor = Math.max(1, mine + city);
                heading(out, "velvet.0");
                bullets(
                        out,
                        line("velvet.ore", percent(ore)),
                        line("velvet.ingot", percent(1 - ore)));
                section(out, "with_malice");
                out.add(line("velvet.roll"));
                bullets(
                        out,
                        line("velvet.mine", percent(mine / divisor)),
                        line("velvet.city", percent(city / divisor)),
                        line("velvet.none", percent(Math.max(0, 1 - (mine + city) / divisor))));
                section(out, "with_witness");
                out.add(line("velvet.exp"));
            }
            case "high_frequency_tremor" -> {
                heading(out, "tremor.0");
                bullets(
                        out,
                        line("tremor.durability"),
                        line("tremor.harvest"),
                        line("tremor.speed"),
                        line("tremor.collection"));
                out.add(line("tremor.1"));
                section(out, "malice");
                out.add(line("tremor.2"));
                out.add(line("tremor.3"));
                section(out, "witness");
                out.add(line("tremor.4"));
                var ids =
                        TooltipConfigSync.pool(
                                "deepValley.tremorBlacklist",
                                DeepValleyItemsConfig.TREMOR_BLACKLIST.get());
                var names = Component.empty();
                for (String raw : ids) {
                    if (!names.getSiblings().isEmpty()) names.append(line("separator"));
                    var key = ResourceLocation.tryParse(raw);
                    Component name =
                            key != null && ForgeRegistries.BLOCKS.containsKey(key)
                                    ? ForgeRegistries.BLOCKS.getValue(key).getName()
                                    : Component.literal(raw);
                    names.append(
                            name.copy()
                                    .withStyle(
                                            s ->
                                                    s.withColor(CatalogTextStyle.WARNING)
                                                            .withInsertion(
                                                                    "the_long_travail:blacklist_name")));
                }
                if (ids.isEmpty()) names.append(line("none"));
                out.add(line("tremor.blacklist", names));
            }
            default -> throw new IllegalArgumentException(id);
        }
        return out;
    }

    private CatalogValleyDetails() {}
}
