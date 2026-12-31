package com.thelongtravail.client;

import com.thelongtravail.abyss.holiday.HolidayCollection;
import com.thelongtravail.compat.goety.GoetyBrewCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class HolidayBook {
    // BookViewScreen 只显示前 14 行。分册页为标题、留白和目录链接预留四行。
    private static final int WIDTH = 114, HEIGHT = 14, BODY = HEIGHT - 4;

    private record Section(String key, ChatFormatting color, int count, List<Component> lines) {
        MutableComponent title() {
            return text("count", text(key), count).withStyle(color);
        }

        MutableComponent title(int page, int pages) {
            return pages == 1 ? title() : text("page", text(key), page, pages).withStyle(color);
        }
    }

    public static void open(ItemStack stack) {
        var client = Minecraft.getInstance();
        var pages = pages(stack, client.font);
        client.setScreen(new BookViewScreen(new Pages(pages)));
    }

    private static List<Component> pages(ItemStack stack, Font font) {
        var sections = List.of(
                section(stack, font, MobEffectCategory.BENEFICIAL, "beneficial", ChatFormatting.DARK_GREEN),
                section(stack, font, MobEffectCategory.HARMFUL, "harmful", ChatFormatting.DARK_RED),
                section(stack, font, MobEffectCategory.NEUTRAL, "other", ChatFormatting.DARK_GRAY));
        int total = sections.stream().mapToInt(Section::count).sum();
        if (total == 0) return List.of(text("empty"));

        var single = Component.empty();
        for (var section : sections) {
            if (section.count == 0) continue;
            if (section.lines.size() > HEIGHT) return indexed(sections, total);
            if (!single.getSiblings().isEmpty()) single.append("\n\n");
            single.append(section.title());
            for (var line : section.lines) single.append("\n").append(line);
        }
        return font.split(single, WIDTH).size() <= HEIGHT ? List.of(single) : indexed(sections, total);
    }

    private static List<Component> indexed(List<Section> sections, int total) {
        var pages = new ArrayList<Component>();
        var index = Component.empty().append(text("title").withStyle(ChatFormatting.BOLD))
                .append("\n\n").append(text("total", total));
        pages.add(index);
        for (var section : sections) {
            index.append("\n\n");
            if (section.count == 0) {
                index.append(section.title());
                continue;
            }
            index.append(link(section.title(), pages.size() + 1));
            int count = (section.lines.size() + BODY - 1) / BODY;
            for (int i = 0; i < count; i++) {
                var page = Component.empty().append(section.title(i + 1, count)).append("\n\n");
                for (int row = 0; row < BODY; row++) {
                    int j = i * BODY + row;
                    if (j < section.lines.size()) page.append(section.lines.get(j));
                    page.append("\n");
                }
                pages.add(page.append(link(text("back").withStyle(ChatFormatting.DARK_BLUE), 1)));
            }
        }
        return pages;
    }

    private static Section section(ItemStack stack, Font font, MobEffectCategory category,
            String key, ChatFormatting color) {
        var ids = HolidayCollection.entries(stack, category);
        var lines = new ArrayList<Component>();
        var line = Component.empty();
        String separator = text("separator").getString();
        for (String id : ids) {
            String name = name(id);
            if (!line.getSiblings().isEmpty()) {
                if (font.width(line) + font.width(separator) + font.width(name) <= WIDTH)
                    line.append(separator);
                else {
                    lines.add(line);
                    line = Component.empty();
                }
            }
            // 只有单个名称超出整行时才拆分，保留每一段的悬停 ID。
            var hover = new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(id));
            while (!name.isEmpty()) {
                String part = font.plainSubstrByWidth(name, WIDTH);
                if (part.isEmpty()) part = name.substring(0, name.offsetByCodePoints(0, 1));
                line.append(Component.literal(part).withStyle(s -> s.withHoverEvent(hover)));
                name = name.substring(part.length());
                if (name.isEmpty()) break;
                lines.add(line);
                line = Component.empty();
            }
        }
        if (!line.getSiblings().isEmpty()) lines.add(line);
        return new Section(key, color, ids.size(), lines);
    }

    private static String name(String id) {
        String key = GoetyBrewCompat.descriptionId(id);
        if (key == null) {
            var location = ResourceLocation.tryParse(id);
            if (location == null) return id;
            var effect = ForgeRegistries.MOB_EFFECTS.getValue(location);
            if (effect == null) return id;
            key = effect.getDescriptionId();
        }
        String name = Component.translatableWithFallback(key, id).getString();
        return name.isBlank() ? id : name.replace('\n', ' ').replace('\r', ' ');
    }

    private static MutableComponent link(MutableComponent label, int page) {
        return label.withStyle(style -> style.withUnderlined(true).withClickEvent(
                new ClickEvent(ClickEvent.Action.CHANGE_PAGE, Integer.toString(page))));
    }

    private static MutableComponent text(String key, Object... args) {
        return Component.translatable("gui.the_long_travail.holiday." + key, args);
    }

    private record Pages(List<Component> pages) implements BookViewScreen.BookAccess {
        @Override
        public int getPageCount() {
            return pages.size();
        }

        @Override
        public Component getPageRaw(int page) {
            return pages.get(page);
        }
    }

    private HolidayBook() {}
}
