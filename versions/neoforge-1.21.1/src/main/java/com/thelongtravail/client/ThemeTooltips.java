package com.thelongtravail.client;

import com.thelongtravail.common.ItemCustomData;
import com.thelongtravail.client.catalog.*;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.equipment.AccessoryEquipRules;
import com.thelongtravail.equipment.TravailCurios;
import com.thelongtravail.journey.JourneyState;
import com.thelongtravail.abyss.holiday.HolidayCollection;
import com.thelongtravail.boundless.delay.LordsDelayItem;
import com.thelongtravail.compat.goety.GoetyBrewCompat;
import com.thelongtravail.config.HolidayConfig;
import com.thelongtravail.network.TooltipConfigSync;
import com.thelongtravail.farreach.icarus.IcarusFlight;
import com.thelongtravail.flourishing.*;
import com.thelongtravail.flourishing.newworld.NewWorldItem;
import com.thelongtravail.flourishing.newworld.NewWorldRecipe;
import com.thelongtravail.text.TooltipStyle;
import com.thelongtravail.valley.canopy.CanopyBlock;
import com.thelongtravail.valley.canopy.CanopyItem;
import com.thelongtravail.valley.lantern.LanternSources;

import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.*;
import java.util.function.Predicate;

public final class ThemeTooltips {
    private static final String PREFIX = "tooltip.the_long_travail.summary.";
    private static final Set<String> FLOURISHING_SUMMARIES =
            Set.of("spring_corner", "affection", "mistletoe", "everlasting_flower", "immortal_bud",
                    "from_the_new_world");
    private static final Set<String> BOUNDLESS_SUMMARIES =
            Set.of(
                    "free_and_easy_wandering",
                    "star_voice",
                    "little_prince",
                    "lorentz_fantasy",
                    "lords_delay",
                    "ancient_strange_tales");
    private static final Set<String> UNDERWORLD_SUMMARIES =
            Set.of(
                    "a_thousand_years_later",
                    "book_of_the_dead",
                    "demon_king_of_the_sixth_heaven",
                    "myriad_souls_banner",
                    "kagotsurube",
                    "wuchang");
    private static final Set<String> VALLEY_SUMMARIES =
            Set.of(
                    "azrael",
                    "sword_and_lantern",
                    "phosphophyllite",
                    "underground_velvet",
                    CanopyBlock.ID,
                    "high_frequency_tremor");
    private static final Set<String> FAR_REACH_SUMMARIES =
            Set.of("golden_age", "icarus", "don_quixote", "tower_of_babel", "sun_chaser", "prime_mover");
    private static final Set<String> ABYSS_SUMMARIES =
            Set.of("eki", "tokaido", "perfect_fluid", "midnight_lafite", "liquefied_abundance",
                    "sea_salt_holiday");

    private static boolean utility(String id) {
        return Set.of("homecoming", "renewal", "wayguide", "coloring").contains(id)
                || id.endsWith("_stone")
                || id.endsWith("_essence");
    }

    private static boolean key(Component c, Predicate<String> test) {
        return c.getContents() instanceof TranslatableContents t && test.test(t.getKey())
                || c.getSiblings().stream().anyMatch(s -> key(s, test));
    }

    private static boolean blank(Component c) {
        return c.getString().isBlank();
    }

    private static List<Component> take(List<Component> lines, Predicate<Component> predicate) {
        List<Component> found = new ArrayList<>();
        for (int i = 0; i < lines.size(); ) {
            if (!predicate.test(lines.get(i))) {
                i++;
                continue;
            }
            found.add(lines.remove(i));
            if (i > 0 && blank(lines.get(i - 1))) lines.remove(--i);
        }
        return found;
    }

    private static final String SUMMARY_BLOCK = "the_long_travail:summary_block";

    private static boolean summaryLine(Component line) {
        return SUMMARY_BLOCK.equals(line.getStyle().getInsertion());
    }

    public static void append(ItemStack stack, List<Component> lines) {
        // 在私有列表内完成生成，调用者从不接触占位内容。
        if (lines.stream().anyMatch(ThemeTooltips::summaryLine)) return;
        var generated = new ArrayList<Component>();
        generated.add(Component.empty().withStyle(s -> s.withInsertion(SUMMARY_BLOCK)));
        rebuild(stack, net.minecraft.client.Minecraft.getInstance().player, generated);
        lines.addAll(generated);
    }

    public static void finish(ItemStack stack, Player viewer, List<Component> lines) {
        if (ImmortalBud.marked(stack)
                && lines.stream()
                        .noneMatch(
                                c ->
                                        key(
                                                c,
                                                "tooltip.the_long_travail.immortal_bud.mark"
                                                        ::equals))) {
            lines.add(
                    Math.min(1, lines.size()),
                    com.thelongtravail.AspectTheme.FLOURISHING.name(
                            com.thelongtravail.client.TooltipTranslations.text(
                                    "tooltip.the_long_travail.immortal_bud.mark")));
        }
        rebuild(stack, viewer, lines);
        if (stack.getItem() instanceof net.minecraft.world.item.TieredItem) {
            int end = lines.size();
            while (end > 0 && !summaryLine(lines.get(end - 1))) end--;
            if (end > 0
                    && end < lines.size()
                    && key(
                            lines.get(end),
                            k ->
                                    k.startsWith("item.modifiers.")
                                            || k.startsWith("attribute.modifier.")
                                            || k.startsWith("neoforge.modifier."))) {
                separateAt(lines, end);
            }
        }
    }

    private static void separateAt(List<Component> lines, int index) {
        if (index > 0
                && !blank(lines.get(index - 1))
                && (index == lines.size() || !blank(lines.get(index))))
            lines.add(index, Component.empty());
    }

    private static void rebuild(ItemStack stack, Player viewer, List<Component> lines) {
        if (lines.stream().noneMatch(ThemeTooltips::summaryLine)) return;
        var entry = CatalogEntries.forStack(stack).orElse(null);
        if (entry == null) {
            lines.removeIf(ThemeTooltips::summaryLine);
            return;
        }
        Set<Component> attributeLines = Collections.newSetFromMap(new IdentityHashMap<>());
        boolean curiosGroup = false;
        for (Component line : lines) {
            if (key(line, k -> k.startsWith("curios.modifiers."))) {
                curiosGroup = true;
                attributeLines.add(line);
            } else if (curiosGroup && key(line, k -> k.startsWith("attribute.modifier."))) {
                attributeLines.add(line);
            } else if (!blank(line)) curiosGroup = false;
        }
        var attributes = take(lines, attributeLines::contains);
        int at = 0;
        while (at < lines.size() && !summaryLine(lines.get(at))) at++;
        lines.removeIf(ThemeTooltips::summaryLine);
        while (at > 0 && blank(lines.get(at - 1))) lines.remove(--at);
        var block = new ArrayList<Component>();
        String flavorKey = "tooltip.the_long_travail.flavor." + entry.id();
        if (net.minecraft.locale.Language.getInstance().has(flavorKey)) {
            for (String prose :
                    com.thelongtravail.client.TooltipTranslations.text(flavorKey)
                            .getString()
                            .split("\\n")) {
                var flavor =
                        Component.literal(prose)
                                .withStyle(
                                        style ->
                                                style.withColor(0xC4AD75)
                                                        .withBold(false)
                                                        .withItalic(false));
                int width =
                        Math.max(
                                1, net.minecraft.client.Minecraft.getInstance().font.width(flavor));
                block.add(
                        flavor.withStyle(
                                style ->
                                        style.withInsertion(
                                                "the_long_travail:prose:flavor:" + width)));
            }
        }
        String warningKey = CarryingConditions.diaryWarningKey(entry.id());
        if (warningKey != null && viewer != null && !AccessoryEquipRules.hasDiary(viewer))
            block.add(CarryingConditions.diaryWarning(warningKey, false));
        block.addAll(summary(entry.id(), stack, viewer));
        if (entry.id().equals("liquefied_abundance"))
            block.add(
                    text(
                            "liquefied_abundance.state",
                            com.thelongtravail.abyss.abundance.LiquefiedAbundance.modeName(
                                    AbundanceUseClient.selectedMode())));
        block.addAll(attributes);
        if (CarryingConditions.hasCarryingHint(entry.id()))
            block.add(carryingHint("carrying_active"));
        if (CarryingConditions.hasNonStackingHint(entry.id()))
            block.add(carryingHint("carrying_non_stacking"));
        if (warningKey != null) block.removeIf(ThemeTooltips::blank);
        if (stack.getItem() instanceof com.thelongtravail.item.ThemedFoodItem
                && block.stream().anyMatch(line -> key(line, "potion.whenDrank"::equals)))
            separateAt(block, block.size());
        block.add(catalogPrompt());
        lines.addAll(
                at,
                block.stream()
                        .map(
                                line ->
                                        (Component)
                                                Component.empty()
                                                        .withStyle(
                                                                style ->
                                                                        style.withInsertion(
                                                                                SUMMARY_BLOCK))
                                                        .append(line))
                        .toList());
    }

    private static Component carryingHint(String key) {
        return com.thelongtravail.client.TooltipTranslations.text(PREFIX + key)
                .withStyle(style -> style.withColor(0x555555).withBold(false).withItalic(false));
    }

    public static Component catalogPrompt() {
        return com.thelongtravail.client.TooltipTranslations.text(
                        PREFIX + "open",
                        keyName(CatalogSession.OPEN)
                                .copy()
                                .withStyle(s -> s.withColor(TooltipStyle.ACCENT_COLOR)))
                .withStyle(s -> s.withColor(0x555555));
    }

    public static Component keyName(KeyMapping binding) {
        return binding.isUnbound()
                ? com.thelongtravail.client.TooltipTranslations.text(PREFIX + "unbound")
                : TravailClientEvents.holdKeyLabel(binding);
    }

    private static Component flowerName(com.thelongtravail.flourishing.Flower flower) {
        var item = flower.item();
        return item == net.minecraft.world.item.Items.AIR
                ? text("flower_unavailable")
                : item.getDescription();
    }

    public static Component incubationMaterial() {
        return NewWorldRecipe.incubationMaterial(TooltipConfigSync.acquisitionEnabled("mistletoe"))
                .getDescription();
    }

    public static Component text(String suffix, Object... args) {
        String value =
                com.thelongtravail.client.TooltipTranslations.text(PREFIX + suffix, args)
                        .getString();
        var result = Component.empty();
        var run = new StringBuilder();
        Style[] previous = {null};
        net.minecraft.util.StringDecomposer.iterateFormatted(
                value,
                Style.EMPTY.withColor(suffix.equals("open") ? 0x555555 : TooltipStyle.BODY_COLOR),
                (i, style, point) -> {
                    if (style.getColor() != null) {
                        int color = style.getColor().getValue();
                        if (color == 0x55FF55) style = style.withColor(TooltipStyle.ACCENT_COLOR);
                        else if (color == 0xFFAA00)
                            style = style.withColor(TooltipStyle.TITLE_COLOR);
                        else if (color == 0xFF55FF)
                            style = style.withColor(TooltipStyle.STATE_CONDITION_COLOR);
                    }
                    style = style.withBold(false).withObfuscated(false);
                    if (!style.equals(previous[0]) && run.length() > 0) {
                        appendRun(result, run.toString(), previous[0]);
                        run.setLength(0);
                    }
                    previous[0] = style;
                    run.appendCodePoint(point);
                    return true;
                });
        if (run.length() > 0) appendRun(result, run.toString(), previous[0]);
        return result;
    }

    private static void appendRun(MutableComponent target, String text, Style style) {
        String revival =
                com.thelongtravail.client.TooltipTranslations.text(
                                "tooltip.the_long_travail.book_of_dead.revival_name")
                        .getString();
        String quoted = "「" + revival + "」";
        if (text.contains(quoted)) revival = quoted;
        int at = text.indexOf(revival);
        if (at < 0) {
            target.append(Component.literal(text).setStyle(style));
            return;
        }
        target.append(Component.literal(text.substring(0, at)).setStyle(style));
        target.append(
                Component.literal(revival).setStyle(style.withColor(0xDC143C).withBold(true)));
        target.append(Component.literal(text.substring(at + revival.length())).setStyle(style));
    }

    public static List<Component> summary(String id, ItemStack stack, Player viewer) {
        if (stack.getItem() instanceof com.thelongtravail.item.ThemedFoodItem)
            return FoodTooltips.summary(stack);
        if (Set.of(
                        "moon_toad_pastry",
                        "sea_in_a_bottle",
                        "horizon_theory",
                        "last_affairs",
                        "living_flesh",
                        "holy_fool")
                .contains(id)) {
            var result = new ArrayList<Component>();
            com.thelongtravail.item.ThemeItemText.summary(id, stack, result);
            return result;
        }
        var lines = summaryParts(id, stack, viewer);
        if (!FLOURISHING_SUMMARIES.contains(id)
                && !BOUNDLESS_SUMMARIES.contains(id)
                && !UNDERWORLD_SUMMARIES.contains(id)
                && !VALLEY_SUMMARIES.contains(id)
                && !FAR_REACH_SUMMARIES.contains(id)
                && !ABYSS_SUMMARIES.contains(id)
                && !CarryingConditions.hasNonStackingHint(id)
                && !utility(id)) return lines;
        // 将文案中的显式换行拆成独立悬浮行，同时保留各片段的语义染色。
        var result = new ArrayList<Component>();
        for (Component line : lines) {
            MutableComponent[] current = {Component.empty()};
            line.visit(
                    (style, fragment) -> {
                        String[] parts = fragment.split("\\n", -1);
                        for (int i = 0; i < parts.length; i++) {
                            if (i > 0) {
                                result.add(current[0]);
                                current[0] = Component.empty();
                            }
                            if (!parts[i].isEmpty())
                                current[0].append(Component.literal(parts[i]).setStyle(style));
                        }
                        return Optional.empty();
                    },
                    Style.EMPTY);
            result.add(current[0]);
        }
        return result;
    }

    private static void essenceSummary(
            List<Component> out, String theme, String name, Player viewer) {
        int limit = TooltipConfigSync.essenceUseLimit();
        if (limit != 0) out.add(text("utility.essence", name));
        if (limit > 0 && viewer != null) {
            var root = JourneyState.root(TravailCurios.stack(viewer));
            var aspect = TravailAspect.valueOf(theme.toUpperCase(Locale.ROOT));
            if (root.getBoolean("Initialized") && !JourneyState.hasWitness(root, aspect)) {
                int left = Math.max(0, limit - JourneyState.essenceUses(root, aspect));
                out.add(text("utility.essence_remaining", (left == 0 ? "§c" : "§6") + left, limit));
            }
        }
        out.add(text("utility.essence_witness", name));
    }

    private static List<Component> summaryParts(String id, ItemStack stack, Player viewer) {
        var out = new ArrayList<Component>();
        if (utility(id)) {
            if (id.endsWith("_stone") || id.endsWith("_essence")) {
                String theme = id.substring(0, id.lastIndexOf('_'));
                String name = TooltipTranslations.text("aspect.the_long_travail." + theme).getString();
                if (id.endsWith("_stone")) out.add(text("utility.stone", name));
                else essenceSummary(out, theme, name, viewer);
            } else if (id.equals("wayguide")) {
                out.add(
                        text(
                                "utility.wayguide",
                                com.thelongtravail.network.TooltipConfigSync.integer(
                                        "wayguide.radius",
                                        com.thelongtravail.config.TravailConfig.WAYGUIDE_RADIUS
                                                .get())));
            } else out.add(text("utility." + id));
            return out;
        }
        if (id.equals("immortal_bud")) {
            out.add(text(id + ".0"));
            out.add(text(id + ".1"));
            return out;
        }
        switch (id) {
            case "eki" -> {
                if (viewer == null
                        || !viewer.level()
                                .dimension()
                                .equals(net.minecraft.world.level.Level.OVERWORLD)
                        || !com.thelongtravail.runtime.environment.WeatherChecks
                                .hasPrecipitationWeather(viewer.level()))
                    out.add(CarryingConditions.warning(text("eki.weather"), false));
                out.add(text("eki.0"));
                out.add(text("eki.1"));
            }
            case "prime_mover" -> {
                var push = CatalogFarReachDetails.knockback();
                if (push.disabled()) {
                    out.add(text(id + ".disabled"));
                    break;
                }
                out.add(text(id + ".0"));
                if (push.scales()) out.add(text(id + ".punch"));
                out.add(text(id + ".1"));
                out.add(text(id + ".2"));
            }
            case "sun_chaser", "kagotsurube" -> out.add(text(id + ".0"));
            case "demon_king_of_the_sixth_heaven", "myriad_souls_banner" -> {
                out.add(text(id + ".0"));
                out.add(text(id + ".1"));
                if (id.equals("myriad_souls_banner")) out.add(text(id + ".2"));
                if (id.equals("myriad_souls_banner"))
                    out.add(
                            text(
                                    id + ".state",
                                    Math.min(
                                            stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)
                                                    ? Math.max(
                                                            0,
                                                            ItemCustomData.read(stack)
                                                                    .getCompound(
                                                                            "the_long_travail:soul_banner")
                                                                    .getInt("Souls"))
                                                    : 0,
                                            (int)
                                                    com.thelongtravail.underworld
                                                            .UnderworldRelicText.shown(
                                                            "banner.capacity")),
                                    com.thelongtravail.underworld.UnderworldRelicText.number(
                                            com.thelongtravail.underworld.UnderworldRelicText.shown(
                                                    "banner.capacity"))));
            }
            case "book_of_the_dead" -> {
                for (int i = 0; i < 3; i++) out.add(text(id + "." + i));
            }
            case "mistletoe" -> out.add(text(id + ".0"));
            case "everlasting_flower" -> {
                for (int i = 0; i < 3; i++) out.add(text(id + "." + i));
                out.add(
                        text(
                                id + ".state",
                                com.thelongtravail.client.TooltipTranslations.text(
                                        PREFIX
                                                + (EverlastingFlower.growthEnabled(stack)
                                                        ? "enabled"
                                                        : "disabled"))));
            }
            case "perfect_fluid" -> {
                out.add(text("perfect_fluid.0"));
                out.add(text("perfect_fluid.1"));
            }
            case "high_frequency_tremor" -> {
                for (int i = 0; i < 3; i++) out.add(text(id + "." + i));
            }
            case "phosphophyllite", "underground_velvet" -> {
                for (int i = 0; i < (id.equals("underground_velvet") ? 3 : 2); i++)
                    out.add(
                            text(
                                    id
                                            + "."
                                            + i
                                            + (id.equals("phosphophyllite")
                                                            && i == 1
                                                            && com.thelongtravail.config
                                                                    .DeepValleyItemsConfig
                                                                    .healingRequiresHealthLossDisplay()
                                                    ? ".health_loss"
                                                    : "")));
            }
            case CanopyBlock.ID -> {
                out.add(text(id + ".0"));
                out.add(text(id + ".state", CanopyItem.mode(stack).label()));
            }
            case "from_the_new_world" -> {
                var description = NewWorldItem.describe(stack);
                String key = id + "." + description.state();
                boolean blank = description.state().equals("blank");
                out.add(blank ? text(key, incubationMaterial()) : text(key));
                if (!blank) out.add(text(id + ".clear"));
                if (description.state().equals("entity")) out.add(text(id + ".warning"));
                out.add(description.name() == null
                        ? text(key + ".state") : text(key + ".state", description.name()));
            }
            case "lords_delay" -> {
                var mode = LordsDelayItem.mode(stack);
                String key = mode.key();
                boolean switchable = LordsDelayItem.modes().size() > 1;
                if (mode == LordsDelayItem.Mode.SPELL || mode == LordsDelayItem.Mode.FOCUS)
                    out.add(text(id + ".casting"));
                if (mode == LordsDelayItem.Mode.TIME) {
                    var rates = CatalogBoundlessDetails.delayRates();
                    out.add(text(id + (rates.day() > 1 ? ".time" : ".normal")));
                    if (rates.random() > 1) out.add(text(id + (rates.blocks() > 1 ? ".blocks" : ".growth")));
                    if (rates.entities() > 1) out.add(text(id + ".entities"));
                    if (rates.spawn() > 1) out.add(text(id + ".spawn"));
                } else out.add(text(id + "." + key));
                if (switchable) {
                    if (mode == LordsDelayItem.Mode.FOCUS) out.add(text(id + ".keep"));
                    out.add(text(id + ".state", text(id + ".mode." + key)));
                }
            }
            case "ancient_strange_tales" -> {
                out.add(text(id + ".0"));
                out.add(text(id + ".1"));
            }
            case "sea_salt_holiday" -> {
                int harmful = TooltipConfigSync.integer("holiday.harmful", HolidayConfig.HARMFUL.get());
                int beneficial = TooltipConfigSync.integer("holiday.beneficial", HolidayConfig.BENEFICIAL.get());
                out.add(text(id + ".craft"));
                out.add(text(id + (GoetyBrewCompat.loaded() ? ".brew" : ".0")));
                out.add(text(id + ".wash"));
                out.add(text(id + ".equipped"));
                out.add(text(id + ".1", harmful, beneficial));
                out.add(text(id + ".state", HolidayCollection.total(stack)));
            }
            case "liquefied_abundance" ->
                    out.addAll(
                            com.thelongtravail.abyss.abundance.AbundanceText.summary().stream()
                                    .map(TooltipStyle::coloredLine)
                                    .toList());
            case "midnight_lafite" -> out.addAll(com.thelongtravail.abyss.AbyssItemText.summary());
            case "spring_corner" -> {
                out.add(text(id + ".0"));
                out.add(text(id + ".1"));
                var flowers = FlowerData.read(stack);
                if (flowers.isEmpty()) out.add(text("main_flower_missing"));
                else {
                    out.add(text("main_flower", flowerName(flowers.get(0))));
                    var secondary = Component.empty();
                    for (int i = 1; i < flowers.size(); i++) {
                        if (i > 1)
                            secondary.append(
                                    com.thelongtravail.client.TooltipTranslations.text(
                                            PREFIX + "list_separator"));
                        secondary.append(flowerName(flowers.get(i)));
                    }
                    out.add(
                            text(
                                    "secondary_flower",
                                    flowers.size() == 1
                                            ? com.thelongtravail.client.TooltipTranslations.text(
                                                    PREFIX + "none")
                                            : secondary));
                }
            }
            case "affection" -> {
                out.add(text(id + ".0"));
                out.add(text(id + ".1"));
                if (viewer != null && !Affection.ownerAllowed(stack, viewer))
                    out.add(text("owner_mismatch"));
                else if (!stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA) || !ItemCustomData.read(stack).hasUUID(Affection.TARGET))
                    out.add(text("companion_unbound"));
                if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA) && ItemCustomData.read(stack).hasUUID(Affection.TARGET))
                    out.add(text("bound", ItemCustomData.read(stack).getString("BoundName")));
            }
            case "tokaido" -> {
                out.add(text(id + ".0"));
                out.add(text(id + ".1", keyName(RainClient.CAST)));
            }
            case "icarus", "sword_and_lantern", "wuchang" -> {
                out.add(text(id + ".0"));
                out.add(text(id + ".1"));
                if (id.equals("wuchang")) {
                    var treasure = CatalogUnderworldDetails.treasure();
                    if (treasure.enabled()) out.add(text(id + ".treasure"));
                    if (treasure.scales()) out.add(text(id + ".looting"));
                }
                if (id.equals("icarus") || id.equals("wuchang")) out.add(text(id + ".witness"));
                boolean enabled =
                        switch (id) {
                            case "icarus" -> IcarusFlight.enabled(stack);
                            case "wuchang" ->
                                    com.thelongtravail.item.WuchangItem.collecting(
                                            stack, TooltipConfigSync.integer("wuchang.collection", 1) != 0);
                            default -> LanternSources.enabled(stack);
                        };
                out.add(
                        text(
                                id + ".state",
                                com.thelongtravail.client.TooltipTranslations.text(
                                        PREFIX + (enabled ? "enabled" : "disabled"))));
            }
            case "free_and_easy_wandering" -> {
                out.add(
                        text(
                                id + ".0",
                                keyName(BoundlessClient.DREAM),
                                com.thelongtravail.boundless.BoundlessRelicText.dreamDuration()));
                out.add(text(id + ".1"));
            }
            case "little_prince" -> {
                out.add(
                        text(
                                id + ".0",
                                com.thelongtravail.boundless.BoundlessRelicText.princeHeight()));
            }
            case "lorentz_fantasy" -> {
                for (int i = 0; i < 3; i++) out.add(text(id + "." + i));
                boolean enabled =
                        !stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA) || !ItemCustomData.read(stack).getBoolean("LorentzGravityDisabled");
                out.add(
                        text(
                                id + ".state",
                                com.thelongtravail.client.TooltipTranslations.text(
                                        PREFIX + (enabled ? "enabled" : "disabled"))));
            }
            case "don_quixote", "tower_of_babel" -> {
                out.add(text(id + ".0"));
                out.add(text(id + ".1"));
                out.add(text(id + ".2"));
            }
            default -> {
                out.add(text(id + ".0"));
                out.add(text(id + ".1"));
            }
        }
        return out;
    }

    private ThemeTooltips() {}
}
