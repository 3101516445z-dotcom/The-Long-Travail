package com.thelongtravail.client.catalog;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.StringDecomposer;

import java.util.*;
import java.util.regex.Pattern;

// 按详情页标记术语，与段落语义染色分别处理。
public final class CatalogGlossary {
    private static final String PREFIX = "gui.the_long_travail.catalog.glossary.";
    private static final String MARKER = "catalog_glossary:";
    private static final List<String> IDS =
            List.of(
                    "solar_flame",
                    "raging_environment",
                    "direct_strike",
                    "other_entity_damage",
                    "execution",
                    "insight",
                    "critical",
                    "overlord",
                    "flowers",
                    "missing_health",
                    "separation",
                    "growth",
                    "additional_damage",
                    "counter_damage",
                    "flower_repeat",
                    "evergreen",
                    "abyss_night",
                    "random_potion",
                    "damage_bonus",
                    "damage_reduction",
                    "gold_panning",
                    "delicacy",
                    "daytime",
                    "size_ratio",
                    "lantern_alone",
                    "lantern_enemies",
                    "lantern_undead",
                    "lantern_combat",
                    "eligible_attributes",
                    "souls",
                    "safe_landing",
                    "high_altitude",
                    "magic_damage",
                    "physical_damage",
                    "independent_invulnerability",
                    "height_difference",
                    "reapplication",
                    "magic_purification",
                    "physical_purification",
                    "mara_transformation",
                    "revival",
                    "among_all_things");

    private static final List<String> DIARY_IDS =
            List.of(
                    "hatred_fire",
                    "visual_deprivation",
                    "stiff",
                    "true_damage",
                    "aquatic",
                    "death_stance");

    private record Match(int start, int end, String id) {}

    public static List<Component> annotate(List<Component> paragraphs) {
        return annotate(paragraphs, "");
    }

    public static List<Component> annotate(List<Component> paragraphs, String item) {
        return annotate(
                paragraphs,
                IDS.stream().filter(id -> enabled(id, item)).toList(),
                new HashSet<>(),
                true);
    }

    public static List<Component> annotate(
            List<Component> paragraphs, List<String> ids, Set<String> seen) {
        return annotate(paragraphs, ids, seen, false);
    }

    private static List<Component> annotate(
            List<Component> paragraphs,
            List<String> ids,
            Set<String> seen,
            boolean colorCatalogTerms) {
        if (ids.isEmpty()) return paragraphs;
        List<Component> out = new ArrayList<>();
        for (Component paragraph : paragraphs) {
            StringBuilder text = new StringBuilder();
            List<Style> styles = new ArrayList<>();
            paragraph.visit(
                    (style, fragment) -> {
                        StringDecomposer.iterateFormatted(
                                fragment,
                                style,
                                (index, current, cp) -> {
                                    text.appendCodePoint(cp);
                                    for (int n = 0; n < Character.charCount(cp); n++)
                                        styles.add(current);
                                    return true;
                                });
                        return Optional.empty();
                    },
                    Style.EMPTY);
            List<Match> matches = new ArrayList<>();
            for (String id : ids) {
                for (String alias :
                        com.thelongtravail.client.TooltipTranslations.text(PREFIX + id + ".aliases")
                                .getString()
                                .split("\\|")) {
                    if (alias.isBlank()) continue;
                    String boundary = alias.charAt(0) < 128 ? "\\b" : "";
                    var matcher =
                            Pattern.compile(
                                            boundary + Pattern.quote(alias) + boundary,
                                            Pattern.CASE_INSENSITIVE)
                                    .matcher(text);
                    while (matcher.find())
                        matches.add(new Match(matcher.start(), matcher.end(), id));
                }
            }
            matches.sort(
                    Comparator.comparingInt(Match::start)
                            .thenComparing(Comparator.comparingInt(Match::end).reversed()));
            int end = -1;
            for (Match match : matches) {
                if (match.start < end) continue;
                boolean first = seen.add(match.id);
                if (!first && !colorCatalogTerms) continue;
                end = match.end;
                for (int i = match.start; i < match.end; i++) {
                    Style style = styles.get(i);
                    if (first) {
                        if (colorCatalogTerms && !CatalogTextStyle.purple(style))
                            style = style.withColor(CatalogTextStyle.GOLD);
                        styles.set(i, style.withUnderlined(false).withInsertion(MARKER + match.id));
                    } else if (style.getInsertion() == null
                            && style.getColor() != null
                            && style.getColor().getValue() == CatalogTextStyle.GOLD) {
                        styles.set(i, style.withColor(CatalogTextStyle.BODY));
                    }
                }
            }
            if (colorCatalogTerms) CatalogEmphasis.apply(text, styles);
            var line = Component.empty();
            for (int start = 0; start < text.length(); ) {
                int stop = start + 1;
                while (stop < text.length() && styles.get(start).equals(styles.get(stop))) stop++;
                line.append(
                        Component.literal(text.substring(start, stop)).setStyle(styles.get(start)));
                start = stop;
            }
            out.add(line);
        }
        return List.copyOf(out);
    }

    private static boolean enabled(String id, String item) {
        return switch (id) {
            case "solar_flame" -> item.equals("icarus");
            case "raging_environment" ->
                    item.equals("sun_chaser") || item.equals("demon_king_of_the_sixth_heaven");
            case "safe_landing" -> item.equals("free_and_easy_wandering");
            case "magic_damage" -> item.equals("sea_in_a_bottle") || item.equals("icarus");
            case "reapplication" -> item.equals("sea_in_a_bottle");
            case "physical_damage" -> item.equals("kagotsurube");
            case "independent_invulnerability", "height_difference" ->
                    item.equals("horizon_theory");
            case "magic_purification" -> item.equals("moon_toad_pastry");
            case "physical_purification", "mara_transformation" -> item.equals("living_flesh");
            case "revival" -> item.equals("last_affairs");
            case "among_all_things" -> item.equals("holy_fool");
            case "damage_reduction" ->
                    Set.of(
                                    "affection",
                                    "mistletoe",
                                    "everlasting_flower",
                                    "spring_corner",
                                    "don_quixote",
                                    "demon_king_of_the_sixth_heaven")
                            .contains(item);
            case "damage_bonus" ->
                    Set.of(
                                    "horizon_theory",
                                    "lorentz_fantasy",
                                    "a_thousand_years_later",
                                    "demon_king_of_the_sixth_heaven",
                                    "sword_and_lantern",
                                    "eki",
                                    "midnight_lafite",
                                    "spring_corner",
                                    "affection",
                                    "mistletoe",
                                    "everlasting_flower",
                                    "icarus",
                                    "don_quixote",
                                    "sea_in_a_bottle",
                                    "kagotsurube",
                                    "sun_chaser")
                            .contains(item);
            case "lantern_alone", "lantern_enemies", "lantern_undead", "lantern_combat" ->
                    item.equals("sword_and_lantern");
            case "eligible_attributes" -> item.equals("phosphophyllite");
            case "high_altitude" -> item.equals("free_and_easy_wandering");
            case "souls" -> item.equals("myriad_souls_banner");
            case "daytime" -> item.equals("icarus");
            case "size_ratio" -> item.equals("don_quixote");
            case "gold_panning", "delicacy" -> item.equals("golden_age");
            case "abyss_night" -> item.equals("midnight_lafite");
            case "random_potion" -> item.equals("liquefied_abundance");
            case "flowers" -> item.equals("spring_corner");
            case "missing_health" -> item.equals("affection");
            case "separation" -> item.equals("mistletoe");
            case "additional_damage" ->
                    Set.of("sun_chaser", "don_quixote", "lorentz_fantasy", "everlasting_flower")
                            .contains(item);
            case "counter_damage" -> item.equals("spring_corner");
            case "growth", "flower_repeat" -> item.equals("everlasting_flower");
            case "evergreen" -> item.equals("immortal_bud");
            default -> true;
        };
    }

    public static Component body(String id) {
        if (id.equals("death_stance"))
            return Component.translatable(
                    PREFIX + "death_stance.body",
                    com.thelongtravail.item.LongTravailItem.witnessAbsorptionCap());
        if (id.equals("aquatic")) return aquaticBody();
        if (id.equals("safe_landing")) return CatalogBoundlessDetails.safeLandingCard();
        if (id.equals("lantern_enemies") || id.equals("lantern_combat"))
            return CatalogValleyDetails.card(id);
        if (id.equals("gold_panning") || id.equals("delicacy"))
            return CatalogFarReachCards.body(id);
        return id.equals("growth")
                ? CatalogFlourishingDetails.growthCard()
                : com.thelongtravail.client.TooltipTranslations.text(PREFIX + id + ".body");
    }

    public static String term(Style style) {
        if (style == null
                || style.getInsertion() == null
                || !style.getInsertion().startsWith(MARKER)) return null;
        String id = style.getInsertion().substring(MARKER.length());
        return IDS.contains(id) || DIARY_IDS.contains(id) ? id : null;
    }

    // 连续术语仅绘制一次下划线，线宽保持一个帧缓冲像素。
    public static void drawUnderlines(
            GuiGraphics g, Font font, net.minecraft.util.FormattedCharSequence text, int alpha) {
        List<float[]> spans = new ArrayList<>();
        float[] cursor = {0, -1};
        String[] previous = {null};
        text.accept(
                (index, style, cp) -> {
                    String id = term(style);
                    if (!Objects.equals(id, previous[0])) {
                        if (previous[0] != null) spans.add(new float[] {cursor[1], cursor[0]});
                        cursor[1] = id == null ? -1 : cursor[0];
                        previous[0] = id;
                    }
                    cursor[0] +=
                            font.getSplitter()
                                    .stringWidth(
                                            net.minecraft.util.FormattedCharSequence.forward(
                                                    new String(Character.toChars(cp)), style));
                    return true;
                });
        if (previous[0] != null) spans.add(new float[] {cursor[1], cursor[0]});
        double guiScale = net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScale();
        var matrix = g.pose().last().pose();
        float pixel = (float) (1 / (guiScale * Math.abs(matrix.m11())));
        float y =
                (float)
                        ((Math.round((matrix.m31() + font.lineHeight * matrix.m11()) * guiScale)
                                                / guiScale
                                        - matrix.m31())
                                / matrix.m11());
        for (float[] span : spans) {
            g.pose().pushPose();
            g.pose().translate(span[0], y, 0);
            g.pose().scale(span[1] - span[0], pixel, 1);
            g.fill(0, 0, 1, 1, (Math.round(alpha * 0.7F) << 24) | 0xAD8754);
            g.pose().popPose();
        }
    }

    private static Component aquaticBody() {
        var ids =
                com.thelongtravail.network.TooltipConfigSync.pool(
                        "abyss.aquaticEntities", List.of());
        if (ids.isEmpty()) return Component.translatable(PREFIX + "aquatic.body");

        var groups = new LinkedHashMap<String, List<String>>();
        for (String value : ids) {
            var key = net.minecraft.resources.ResourceLocation.tryParse(value);
            if (key == null) continue;
            var entities = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES;
            var type = entities.containsKey(key) ? entities.getValue(key) : null;
            String name =
                    type != null
                                    && net.minecraft.locale.Language.getInstance()
                                            .has(type.getDescriptionId())
                            ? type.getDescription().getString()
                            : value;
            groups.computeIfAbsent(key.getNamespace(), ignored -> new ArrayList<>()).add(name);
        }

        var vanilla = groups.remove("minecraft");
        var body = Component.empty();
        String separator = Component.translatable(PREFIX + "aquatic.separator").getString();
        if (vanilla != null) appendAquaticGroup(body, "minecraft", vanilla, separator);
        groups.forEach((mod, names) -> appendAquaticGroup(body, mod, names, separator));
        return body.getSiblings().isEmpty()
                ? Component.translatable(PREFIX + "aquatic.body")
                : body;
    }

    private static void appendAquaticGroup(
            net.minecraft.network.chat.MutableComponent body,
            String mod,
            List<String> names,
            String separator) {
        if (!body.getSiblings().isEmpty()) body.append("\n\n");
        String titleKey = PREFIX + "aquatic.mod." + mod;
        Component title =
                net.minecraft.locale.Language.getInstance().has(titleKey)
                        ? Component.translatable(titleKey)
                        : Component.literal(
                                net.minecraftforge.fml.ModList.get()
                                        .getModContainerById(mod)
                                        .map(container -> container.getModInfo().getDisplayName())
                                        .orElse(mod));
        body.append(
                Component.literal("│ ")
                        .append(title)
                        .withStyle(style -> style.withColor(0xB0BDC8)));
        body.append("\n").append(String.join(separator, names));
    }

    private static final int CARD_WIDTH = 280;
    private static final int CARD_HEIGHT = 120;
    private static final int PADDING = 10;
    private static final int LINE_HEIGHT = 12;
    private static final int SCROLL_DELAY_MS = 1500;
    private static final int SCROLL_MS_PER_PIXEL = 65;

    public static final class Scroll {
        private String term;
        private long started;

        public void reset() {
            term = null;
        }

        int offset(String id, int maxScroll) {
            long now = net.minecraft.Util.getMillis();
            if (!id.equals(term)) {
                term = id;
                started = now;
            }
            long elapsed = Math.max(0, now - started - SCROLL_DELAY_MS);
            return (int) Math.min(maxScroll, elapsed / SCROLL_MS_PER_PIXEL);
        }
    }

    record CardBody(
            List<net.minecraft.util.FormattedCharSequence> lines,
            List<Integer> indents,
            BitSet bulletRows) {
        int height(Font font) {
            return lines.isEmpty() ? 0 : (lines.size() - 1) * LINE_HEIGHT + font.lineHeight;
        }
    }

    private static final Pattern DISTANCE = Pattern.compile("[0-9]+(?:\\.[0-9]+)?");

    // 原版换行可能把悬空距离拆成两行，仅在数字被拆开时将它移至下一行。
    private static String wrapLandingDistance(Font font, String text, int width) {
        var distance = DISTANCE.matcher(text);
        if (!distance.find() || font.width(text) <= width) return text;
        for (var line : font.getSplitter().splitLines(text, width, Style.EMPTY)) {
            if (line.getString().contains(distance.group())) return text;
        }
        return text.substring(0, distance.start()) + "\n" + text.substring(distance.start());
    }

    static CardBody layoutBody(Font font, String id, int textWidth) {
        var lines = new ArrayList<net.minecraft.util.FormattedCharSequence>();
        var indents = new ArrayList<Integer>();
        var bulletRows = new java.util.BitSet();
        var content = body(id);
        String text = content.getString();
        if (id.equals("safe_landing")) text = wrapLandingDistance(font, text, textWidth);
        boolean structured =
                !id.equals("aquatic") && (text.contains("\n") || text.startsWith("- "));
        if (structured) {
            for (String paragraph : text.split("\n", -1)) {
                boolean bullet = paragraph.startsWith("- ");
                int indent = bullet ? 7 : 0;
                String line = bullet ? paragraph.substring(2) : paragraph;
                if (bullet) bulletRows.set(lines.size());
                if (line.isEmpty()) {
                    lines.add(net.minecraft.util.FormattedCharSequence.EMPTY);
                    indents.add(indent);
                } else {
                    for (var row : font.split(Component.literal(line), textWidth - indent)) {
                        lines.add(row);
                        indents.add(indent);
                    }
                }
            }
        } else {
            for (var row : font.split(content, textWidth)) {
                lines.add(row);
                indents.add(0);
            }
        }
        return new CardBody(lines, indents, bulletRows);
    }

    public static void render(
            GuiGraphics g,
            Font font,
            String id,
            int mouseX,
            int mouseY,
            int width,
            int height,
            float scale,
            Scroll scroll) {
        int boxWidth = Math.min(CARD_WIDTH, (int) ((width - 8) / scale));
        int textWidth = Math.max(1, boxWidth - PADDING * 2);
        int bodyTop = PADDING + font.lineHeight + 10;
        int cardLimit = Math.min(CARD_HEIGHT, (int) ((height - 8) / scale));
        var title = com.thelongtravail.client.TooltipTranslations.text(PREFIX + id + ".title");
        CardBody body = layoutBody(font, id, textWidth);
        int bodyHeight = Math.min(body.height(font), Math.max(0, cardLimit - bodyTop - PADDING));
        int boxHeight = bodyTop + bodyHeight + PADDING;
        int offset = scroll.offset(id, body.height(font) - bodyHeight);
        int visualWidth = (int) Math.ceil(boxWidth * scale);
        int visualHeight = (int) Math.ceil(boxHeight * scale);
        int cursorGap = 6;
        int x = mouseX + cursorGap;
        int y = mouseY + cursorGap;
        if (x + visualWidth > width - 4) x = mouseX - visualWidth - cursorGap;
        if (y + visualHeight > height - 4) y = mouseY - visualHeight - cursorGap;
        x = Math.max(4, Math.min(x, width - visualWidth - 4));
        y = Math.max(4, Math.min(y, height - visualHeight - 4));
        g.pose().pushPose();
        g.pose().translate(x, y, 200);
        g.pose().scale(scale, scale, 1);
        CatalogFrame.rect(g, 3, 3, boxWidth, boxHeight, 0xA0000000);
        CatalogFrame.rect(g, 0, 0, boxWidth, boxHeight, 0xFF35312C);
        CatalogFrame.outline(g, 0, 0, boxWidth, boxHeight, 0xFF796B56);
        CatalogFrame.outline(g, 1, 1, boxWidth - 2, boxHeight - 2, 0xFF211E1A);
        g.drawString(font, title, PADDING, PADDING, 0xC5B695, false);
        CatalogFrame.rect(g, PADDING, PADDING + font.lineHeight + 4, textWidth, 1, 0xFF625747);
        g.pose().popPose();

        int clipTop = y + (int) Math.ceil(bodyTop * scale);
        int clipBottom = y + (int) Math.floor((bodyTop + bodyHeight) * scale);
        if (clipBottom <= clipTop) return;
        // 拾遗在缩放后的页面中绘制术语卡，札记则直接使用屏幕坐标。
        var pose = g.pose().last().pose();
        var start = pose.transformPosition(x, clipTop, 0, new org.joml.Vector3f());
        var end = pose.transformPosition(x + visualWidth, clipBottom, 0, new org.joml.Vector3f());
        g.enableScissor(
                (int) Math.floor(start.x),
                (int) Math.floor(start.y),
                (int) Math.ceil(end.x),
                (int) Math.ceil(end.y));
        g.pose().pushPose();
        try {
            g.pose().translate(x, y, 200);
            g.pose().scale(scale, scale, 1);
            int firstRow = offset / LINE_HEIGHT;
            for (int i = firstRow; i < body.lines().size(); i++) {
                int lineY = bodyTop + i * LINE_HEIGHT - offset;
                if (lineY >= bodyTop + bodyHeight) break;
                if (body.bulletRows().get(i))
                    CatalogFrame.rect(g, PADDING + 1, lineY + 3, 2, 2, 0xFFB6AA94);
                g.drawString(
                        font,
                        body.lines().get(i),
                        PADDING + body.indents().get(i),
                        lineY,
                        0xB6AA94,
                        false);
            }
        } finally {
            g.pose().popPose();
            g.disableScissor();
        }
    }

    private CatalogGlossary() {}
}
