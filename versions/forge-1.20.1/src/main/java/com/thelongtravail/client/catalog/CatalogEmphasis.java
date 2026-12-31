package com.thelongtravail.client.catalog;

import net.minecraft.network.chat.Style;

import java.util.List;
import java.util.regex.Pattern;

// 仅强调拾遗详情，札记和术语卡正文保留原有样式。
final class CatalogEmphasis {
    private static final Pattern QUOTES = Pattern.compile("「[^「」\\r\\n]+」");

    // 叙述中的名称可能不同于原版翻译。饱和度、移动速度和幸运值等属性不作效果处理。
    private static final Pattern EFFECT =
            Pattern.compile(
                    "(?:凋零(?!玫瑰)|中毒|抗性提升|虚弱|虛弱|缓慢|緩慢|緩速|反胃|黑暗|失明|迅捷"
                            + "|伤害吸收|傷害吸收|生命恢复|生命恢復|饱和(?=效果)|飽和(?=效果)"
                            + "|饥饿(?=与漂浮)|饑餓(?=與漂浮)|漂浮"
                            + "|海盐侵蚀|海鹽侵蝕|假日狂欢|假日狂歡|阳炎侵蚀|陽炎侵蝕|恨火|僵硬|视觉剥夺|視覺剝奪|波旬变生|波旬變生"
                            + "|我于万物之中|我於萬物之中|槲寄生|还魂|還魂|物理肃正|物理肅正|魔法肃正|魔法肅正"
                            + "|\\b(?:Wither(?! Rose)|Poison|Resistance|Weakness|Slowness|Nausea|Darkness"
                            + "|Absorption|Blindness|Speed(?=\\h*[Ⅰ-ⅯIVXLCDM0-9])"
                            + "|Regeneration|Saturation(?= level)"
                            + "|Hunger(?= and Levitation)|Levitation"
                                    + "|Solar Flame Erosion|Sea Salt Erosion|Holiday Carnival|Hatred Fire|Stiff"
                            + "|Visual Deprivation|Mara Transformation|Among All Things|Mistletoe|Revival"
                            + "|Physical Purification|Magic Purification)(?![a-zA-Z]))"
                            + "(?:\\h*(?:[Ⅰ-Ⅿ]+|[IVXLCDM]+\\b|[0-9]+(?![0-9%％])))?");

    static void apply(CharSequence text, List<Style> styles) {
        var effects = EFFECT.matcher(text);
        while (effects.find()) {
            for (int i = effects.start(); i < effects.end(); i++) {
                Style style = styles.get(i);
                if (plain(style)) styles.set(i, style.withColor(CatalogTextStyle.GOLD));
            }
        }

        var quotes = QUOTES.matcher(text);
        while (quotes.find()) {
            int left = quotes.start(), right = quotes.end() - 1;
            Style name = styles.get(left + 1);
            int color = plain(name) ? CatalogTextStyle.GOLD : name.getColor().getValue();
            for (int i = left; i <= right; i++) {
                // 只扩展外观，术语链接和专名渲染标记仍留在原文字上。
                Style style = styles.get(i);
                if (i == left || i == right) {
                    styles.set(i, style.withColor(color).withBold(name.isBold()));
                } else if (plain(style)) {
                    styles.set(i, style.withColor(color));
                }
            }
        }
    }

    private static boolean plain(Style style) {
        return style.getColor() == null || style.getColor().getValue() == CatalogTextStyle.BODY;
    }

    private CatalogEmphasis() {}
}
