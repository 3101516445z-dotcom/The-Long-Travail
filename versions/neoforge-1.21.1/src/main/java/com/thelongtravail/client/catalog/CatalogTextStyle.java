package com.thelongtravail.client.catalog;

import static com.thelongtravail.client.catalog.CatalogHighlightRules.KEYS;
import static com.thelongtravail.client.catalog.CatalogHighlightRules.STACK_SCOPE;
import static com.thelongtravail.client.catalog.CatalogHighlightRules.TERMS;
import static com.thelongtravail.client.catalog.CatalogHighlightRules.UTILITY_TERMS;
import static com.thelongtravail.client.catalog.CatalogHighlightRules.UTILITY_VALUES;
import static com.thelongtravail.client.catalog.CatalogHighlightRules.VALUES;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.StringDecomposer;

import java.util.*;
import java.util.regex.Pattern;

public final class CatalogTextStyle {
    public static final int BODY = 0xB88750,
            FLOWER_NAME = 0xD1B596,
            BULLET = 0xB8B8B8,
            CONDITION = 0xC9B8FF,
            GOLD = 0xFFD84D,
            VALUE = 0x55D6B0,
            WARNING = 0xFF5555,
            MUTED = 0x555555;

    private static final String EMPHASIS = "gui.the_long_travail.catalog.emphasis.";

    // 仅保护调用方显式标注的翻译参数，正文仍使用原有的自动染色规则。
    private static Component highlight(String key, int color) {
        return com.thelongtravail.client.TooltipTranslations.text(key).withStyle(style ->
                style.withColor(color).withInsertion("the_long_travail:catalog_highlight"));
    }

    static Component action(String key) {
        return highlight(EMPHASIS + key, VALUE);
    }

    static Component gold(String key) {
        return highlight(EMPHASIS + key, GOLD);
    }

    static Component goldName(String translationKey) {
        return highlight(translationKey, GOLD);
    }

    static Component heading(Component title) {
        return title.copy().withStyle(style -> style.withColor(CONDITION));
    }

    static void bullets(
            List<Component> out,
            List<Component> rows,
            java.util.function.BiFunction<String, Component, Component> line) {
        for (int i = 0; i < rows.size(); i++)
            out.add(line.apply(i == rows.size() - 1 ? "last" : "row", rows.get(i)));
    }

    private record Flat(String text, List<Style> styles) {}

    private record TermMatch(int start, int end, String term) {}

    private static final class HighlightState {
        final Set<String> seen = new HashSet<>();
        int sentenceCount;
        boolean afterLineBreak;

        void reset() {
            seen.clear();
            sentenceCount = 0;
            afterLineBreak = false;
        }

        void advance(String text, int start, int end) {
            for (int i = start; i < end; i++) {
                char c = text.charAt(i);
                if (c == '\r') continue;
                if (c == '\n') {
                    if (afterLineBreak) reset();
                    afterLineBreak = true;
                } else if (!Character.isWhitespace(c)) {
                    afterLineBreak = false;
                }
                boolean decimal =
                        c == '.'
                                && i > 0
                                && i + 1 < text.length()
                                && Character.isDigit(text.charAt(i - 1))
                                && Character.isDigit(text.charAt(i + 1));
                if ("。！？!?".indexOf(c) >= 0 || c == '.' && !decimal) sentenceCount = 0;
            }
        }
    }

    private static void highlightTerms(
            String text,
            List<Style> original,
            Style[] result,
            HighlightState state,
            List<String> terms) {
        List<TermMatch> matches = new ArrayList<>();
        for (String term : terms) {
            var matcher =
                    Pattern.compile(
                                    (term.charAt(0) < 128 ? "\\b" : "")
                                            + Pattern.quote(term)
                                            + (term.charAt(0) < 128 ? "\\b" : ""),
                                    Pattern.CASE_INSENSITIVE)
                            .matcher(text);
            while (matcher.find())
                matches.add(
                        new TermMatch(
                                matcher.start(), matcher.end(), term.toLowerCase(Locale.ROOT)));
        }
        matches.sort(
                Comparator.comparingInt(TermMatch::start)
                        .thenComparing(Comparator.comparingInt(TermMatch::end).reversed()));
        int cursor = 0;
        for (TermMatch match : matches) {
            if (match.start < cursor) continue;
            state.advance(text, cursor, match.start);
            boolean protectedRange = false;
            for (int i = match.start; i < match.end; i++)
                protectedRange |= protectedName(original.get(i));
            if (!protectedRange && !state.seen.contains(match.term) && state.sentenceCount < 2) {
                paint(result, original, match.start, match.end, GOLD);
                state.seen.add(match.term);
                state.sentenceCount++;
            }
            state.advance(text, match.start, match.end);
            cursor = match.end;
        }
        state.advance(text, cursor, text.length());
    }

    private static Flat flatten(Component source) {
        StringBuilder text = new StringBuilder();
        List<Style> styles = new ArrayList<>();
        source.visit(
                (style, fragment) -> {
                    StringDecomposer.iterateFormatted(
                            fragment,
                            style,
                            (index, current, codePoint) -> {
                                text.appendCodePoint(codePoint);
                                for (int n = 0; n < Character.charCount(codePoint); n++)
                                    styles.add(current);
                                return true;
                            });
                    return Optional.empty();
                },
                Style.EMPTY);
        return new Flat(text.toString(), styles);
    }

    public static String plain(Component source) {
        return flatten(source).text;
    }

    private static int color(Style s) {
        return s.getColor() == null ? BODY : s.getColor().getValue();
    }

    static boolean purple(Style s) {
        return color(s) == 0xC9B8FF || color(s) == CONDITION;
    }

    private static boolean protectedName(Style s) {
        return s.getInsertion() != null
                        && s.getInsertion().startsWith("the_long_travail:")
                        && !s.getInsertion().startsWith("the_long_travail:prose:")
                || color(s) == 0xDC143C;
    }

    private static boolean conditionRow(Component source) {
        // 拾遗的项目符号包在外层，实际条目的翻译键在参数中。
        return source.getContents() instanceof TranslatableContents wrapper
                && wrapper.getArgs().length == 1
                && wrapper.getArgs()[0] instanceof Component row
                && row.getContents() instanceof TranslatableContents translation
                && CatalogHighlightRules.CONDITION_ROWS.contains(translation.getKey());
    }

    // 这些条目让机制入口承担强调；保留数值、条件和专名各自的颜色。
    private static boolean usesGlossaryEmphasis(Component source) {
        if ("the_long_travail:dandelion_name".equals(source.getStyle().getInsertion())) return true;
        if (!(source.getContents() instanceof TranslatableContents translation)) return false;
        String key = translation.getKey();
        if (key.equals("gui.the_long_travail.catalog.far.quixote.3")
                || key.equals("gui.the_long_travail.catalog.valley.lantern.2")
                || key.equals("gui.the_long_travail.catalog.underworld.blade.extend")) return true;
        for (Object arg : translation.getArgs())
            if (arg instanceof Component child && usesGlossaryEmphasis(child)) return true;
        return false;
    }

    public static List<Component> apply(List<Component> paragraphs) {
        List<Component> out = new ArrayList<>();
        HighlightState highlights = new HighlightState();
        for (Component source : paragraphs) {
            // 整行灰字说明保留原色，避免正文关键词再次染色。
            if (color(source.getStyle()) == MUTED) {
                highlights.reset();
                out.add(source);
                continue;
            }
            boolean abyss =
                    source.getContents()
                                    instanceof
                                    net.minecraft.network.chat.contents.TranslatableContents
                                                    abyssTranslation
                            && (abyssTranslation
                                            .getKey()
                                            .startsWith("gui.the_long_travail.catalog.abyss.")
                                    || abyssTranslation
                                            .getKey()
                                            .startsWith("gui.the_long_travail.catalog.far.")
                                    || abyssTranslation
                                            .getKey()
                                            .startsWith("gui.the_long_travail.catalog.valley.")
                                    || abyssTranslation
                                            .getKey()
                                            .startsWith("gui.the_long_travail.catalog.underworld.")
                                    || abyssTranslation
                                            .getKey()
                                            .startsWith("gui.the_long_travail.catalog.boundless."));
            boolean floral =
                    source.getContents()
                                    instanceof
                                    net.minecraft.network.chat.contents.TranslatableContents
                                                    floralTranslation
                            && floralTranslation
                                    .getKey()
                                    .startsWith("gui.the_long_travail.catalog.floral.");
            boolean utility =
                    source.getContents()
                                    instanceof
                                    net.minecraft.network.chat.contents.TranslatableContents
                                                    utilityTranslation
                            && utilityTranslation
                                    .getKey()
                                    .startsWith("gui.the_long_travail.catalog.details.");
            boolean hasCondition = conditionRow(source);
            Flat f = flatten(source);
            String text = f.text;
            // 高频战栗的基础能力列表逐项重置句内强调额度。
            if (text.startsWith("- ")
                    && Pattern.compile(
                                    "采掘能力|採掘能力|挖掘速度|掘速|不会损耗耐久|不會損耗耐久|不損耐久|出现在持有者脚边|出現在持有者腳邊|皆至持者足下|Harvests"
                                            + " like a netherite pickaxe|Mines at twice|Loses no"
                                            + " durability|appear at your feet",
                                    Pattern.CASE_INSENSITIVE)
                            .matcher(text)
                            .find()) highlights.sentenceCount = 0;
            if (text.isBlank()) {
                out.add(Component.literal(text));
                highlights.reset();
                continue;
            }
            boolean condition = f.styles.stream().anyMatch(CatalogTextStyle::purple);
            if (condition) {
                highlights.reset();
                out.add(
                        Component.literal(text)
                                .withStyle(s -> s.withColor(CONDITION).withBold(true)));
                continue;
            }
            Style[] result = new Style[text.length()];
            for (int i = 0; i < result.length; i++) {
                Style old = f.styles.get(i);
                int c = color(old);
                result[i] =
                        protectedName(old)
                                ? old
                                : Style.EMPTY.withColor(
                                        c == WARNING ? WARNING : c == MUTED ? MUTED : BODY);
            }
            boolean heading =
                    (text.endsWith("：") || text.endsWith(":")) && !VALUES.matcher(text).find();
            if (heading) Arrays.fill(result, Style.EMPTY.withColor(GOLD));
            if (!heading) {
                highlightTerms(
                        text,
                        f.styles,
                        result,
                        highlights,
                        abyss
                                ? java.util.stream.Stream.concat(
                                                TERMS.stream(),
                                                List.of(
                                                        "黄金时代", "伊卡洛斯", "堂吉诃德", "巴别塔", "逐日", "体型倍率",
                                                        "佳肴", "仇恨保护", "鞘翅飞行", "魔法伤害", "火焰、岩浆伤害",
                                                        "直击伤害", "駅", "东海道五十三次", "午夜拉菲", "液化丰饶",
                                                        "随机药水", "逍遥游", "逍遙遊", "小王子", "洛伦兹幻想",
                                                        "洛倫茲幻想", "古今语怪", "古今語怪", "回响碎片", "回響碎片",
                                                        "下界之星", "附魔之瓶", "高空", "死者之书", "死者之書",
                                                        "死者苏生", "死者蘇生", "万魂幡", "萬魂幡", "籠釣瓶", "火焰伤害",
                                                        "生命值", "唤雨", "伤害加成", "移动速度", "饱食度", "饱和度")
                                                        .stream())
                                        .toList()
                                : floral
                                        ? java.util.stream.Stream.concat(
                                                        TERMS.stream(),
                                                        List.of(
                                                                "春日一隅",
                                                                "喜欢的心情",
                                                                "永生芽",
                                                                "缔约",
                                                                "解除契约",
                                                                "恒久长青",
                                                                "已损失生命比例",
                                                                "伤害加成",
                                                                "受到的伤害",
                                                                "移动速度",
                                                                "攻击速度",
                                                                "游泳速度",
                                                                "最大生命值",
                                                                "治疗量",
                                                                "投射物伤害",
                                                                "摔落伤害",
                                                                "饱食度",
                                                                "饱和度",
                                                                "重力",
                                                                "击退抗性",
                                                                "护甲韧性",
                                                                "负面效果",
                                                                "凋零",
                                                                "末地",
                                                                "方块交互距离",
                                                                "近战攻击距离",
                                                                "直击伤害",
                                                                "Spring Corner",
                                                                "Affection",
                                                                "Immortal Bud",
                                                                "Evergreen",
                                                                "damage bonus",
                                                                "movement speed",
                                                                "missing-health fraction")
                                                                .stream())
                                                .toList()
                                        : utility
                                                ? UTILITY_TERMS
                                                : hasCondition
                                                        ? CatalogHighlightRules.CONDITION_ROW_TERMS
                                                        : TERMS);
            } else if (heading) highlights.sentenceCount = 0;
            else highlights.advance(text, 0, text.length());
            {
                var values = VALUES.matcher(text);
                while (values.find()) paint(result, f.styles, values.start(), values.end(), VALUE);
                var keys = KEYS.matcher(text);
                while (keys.find()) paint(result, f.styles, keys.start(), keys.end(), VALUE);
                var scope = STACK_SCOPE.matcher(text);
                while (scope.find()) paint(result, f.styles, scope.start(), scope.end(), VALUE);
            }
            if (hasCondition) {
                var conditions = CatalogHighlightRules.ROW_CONDITIONS.matcher(text);
                while (conditions.find())
                    paint(result, f.styles, conditions.start(), conditions.end(), VALUE);
            }
            if (utility) {
                var translation =
                        (net.minecraft.network.chat.contents.TranslatableContents)
                                source.getContents();
                if (translation
                        .getKey()
                        .startsWith("gui.the_long_travail.catalog.details.wayguide.")) {
                    var spans = CatalogHighlightRules.WAYGUIDE_VALUES.matcher(text);
                    while (spans.find()) paint(result, f.styles, spans.start(), spans.end(), VALUE);
                }
                var values = UTILITY_VALUES.matcher(text);
                while (values.find()) paint(result, f.styles, values.start(), values.end(), VALUE);
            }
            if (floral || abyss) {
                var values =
                        Pattern.compile(
                                        "点按右键|长按右键|潜行右键|右键|无序合成|生命值未满|同一维度|白天且露天|在水中|一朵|两朵|三朵|\\b(?:right-click|sneak-right-click)\\b",
                                        Pattern.CASE_INSENSITIVE)
                                .matcher(text);
                while (values.find()) paint(result, f.styles, values.start(), values.end(), VALUE);
            }
            // 条件阈值覆盖术语强调，数值与完整单位连续着色。
            if (!heading) {
                var conditions =
                        Pattern.compile(
                                        "高度差(?:超过|超過|逾)[0-9.]+格|height difference from the"
                                                + " (?:attacker|target) exceeds [0-9.]+ blocks"
                                                + "|目标(?:没有|已有)同种附魔|目標(?:沒有|已有|未有)同種附魔|the target"
                                                + " (?:does not have|already has) the enchantment",
                                        Pattern.CASE_INSENSITIVE)
                                .matcher(text);
                while (conditions.find())
                    paint(result, f.styles, conditions.start(), conditions.end(), VALUE);
                if (text.contains("高度差")
                        || text.toLowerCase(java.util.Locale.ROOT).contains("height difference")) {
                    // 卡片引用词使用机制金色，条件阈值仍为青色。
                    var heightTerm =
                            Pattern.compile("高度差|height difference", Pattern.CASE_INSENSITIVE)
                                    .matcher(text);
                    while (heightTerm.find())
                        paint(result, f.styles, heightTerm.start(), heightTerm.end(), GOLD);
                    var immunity =
                            Pattern.compile(
                                            "免疫其造成的伤害|免疫其造成的傷害|免疫其所致傷害|immune to damage",
                                            Pattern.CASE_INSENSITIVE)
                                    .matcher(text);
                    while (immunity.find())
                        paint(result, f.styles, immunity.start(), immunity.end(), GOLD);
                }
            }
            if (text.contains("twice the speed of a netherite pickaxe")) {
                int start = text.indexOf("twice");
                paint(result, f.styles, start, start + "twice".length(), VALUE);
            }
            // 苦旅物品名统一强调；红色警告保持其优先级。
            var diaryName =
                    Pattern.compile("苦旅|The Long Travail", Pattern.CASE_INSENSITIVE).matcher(text);
            while (diaryName.find()) {
                if (color(f.styles.get(diaryName.start())) != WARNING)
                    paint(result, f.styles, diaryName.start(), diaryName.end(), GOLD);
            }
            if (usesGlossaryEmphasis(source)) {
                for (int i = 0; i < result.length; i++) {
                    if (!protectedName(f.styles.get(i)) && color(result[i]) == GOLD)
                        result[i] = result[i].withColor(BODY);
                }
            }
            // 食物效果由原版或模组提供，直接使用本行的本地化名称和实际等级。
            if (source.getContents() instanceof TranslatableContents food
                    && food.getKey().startsWith("gui.the_long_travail.catalog.theme_items.food.effect")
                    && food.getArgs().length >= 2
                    && food.getArgs()[0] instanceof Component effect) {
                String label = effect.getString() + food.getArgs()[1];
                int start = text.indexOf(label);
                if (start >= 0) paint(result, f.styles, start, start + label.length(), GOLD);
            }
            MutableComponent line = Component.empty();
            for (int start = 0; start < result.length; ) {
                int end = start + 1;
                while (end < result.length && result[start].equals(result[end])) end++;
                line.append(Component.literal(text.substring(start, end)).withStyle(result[start]));
                start = end;
            }
            out.add(line);
        }
        return List.copyOf(out);
    }

    private static void paint(Style[] result, List<Style> original, int start, int end, int color) {
        for (int i = start; i < end; i++)
            if (!protectedName(original.get(i))) result[i] = Style.EMPTY.withColor(color);
    }

    private CatalogTextStyle() {}
}
