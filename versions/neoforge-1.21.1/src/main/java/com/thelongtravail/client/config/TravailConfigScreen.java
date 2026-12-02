package com.thelongtravail.client.config;

import com.thelongtravail.config.storage.ConfigDraft;
import com.thelongtravail.config.storage.ConfigFiles;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class TravailConfigScreen extends Screen {
    private final Screen parent;
    private final List<String> files = List.copyOf(ConfigFiles.registered().keySet());
    private ConfigDraft draft;
    private ConfigDraft.Field field;
    private String file;
    private String input;
    private int page;
    private int filePage;
    private int fieldPage;

    private TravailConfigScreen(Screen parent) {
        super(Component.translatable("travail.config.title"));
        this.parent = parent;
    }

    public static void register(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class, (mod, parent) -> new TravailConfigScreen(parent));
    }

    @Override
    protected void init() {
        int left = width / 2 - Math.min(200, (width - 20) / 2);
        int span = width - left * 2;
        if (field != null) {
            var box =
                    addRenderableWidget(
                            new MultiLineEditBox(
                                    font,
                                    left,
                                    38,
                                    span,
                                    Math.max(28, height - 80),
                                    Component.empty(),
                                    Component.literal(field.name())));
            box.setValue(input);
            box.setValueListener(value -> input = value);
            button(left, height - 32, span / 3 - 2, CommonComponents.GUI_CANCEL, this::onClose);
            button(
                    left + span / 3,
                    height - 32,
                    span / 3 - 2,
                    tr("default"),
                    () -> box.setValue(ConfigDraft.format(field.rule().getDefault())));
            button(
                    left + span * 2 / 3,
                    height - 32,
                    span / 3,
                    CommonComponents.GUI_DONE,
                    () -> {
                        try {
                            draft.edit(field, input);
                            onClose();
                        } catch (RuntimeException failure) {
                            alert(tr("invalid"));
                        }
                    });
            setInitialFocus(box);
            return;
        }
        int rows = Math.max(1, (height - 93) / 22);
        int size = draft == null ? files.size() : draft.fields().size();
        int last = Math.max(0, (size - 1) / rows);
        page = Math.clamp(page, 0, last);
        for (int i = page * rows; i < Math.min(size, (page + 1) * rows); i++) {
            int y = 32 + (i % rows) * 22;
            if (draft == null) {
                String name = files.get(i);
                button(
                        left,
                        y,
                        span,
                        Component.literal(name),
                        () -> {
                            try {
                                draft = ConfigFiles.registered().get(name).openDraft();
                                file = name;
                                filePage = page;
                                page = 0;
                                rebuildWidgets();
                            } catch (IOException failure) {
                                alert(tr("failed"));
                            }
                        });
            } else {
                var option = draft.fields().get(i);
                var label = Component.literal(option.name());
                var row =
                        button(
                                left,
                                y,
                                span,
                                label,
                                () -> {
                                    fieldPage = page;
                                    input = draft.text(option);
                                    field = option;
                                    rebuildWidgets();
                                });
                row.setTooltip(
                        Tooltip.create(
                                Component.literal(
                                        option.name()
                                                + "\n"
                                                + java.util.Objects.toString(
                                                        option.rule().getComment(), ""))));
            }
        }
        button(left, height - 55, 44, Component.literal("<"), () -> turn(-1)).active = page > 0;
        button(width - left - 44, height - 55, 44, Component.literal(">"), () -> turn(1)).active =
                page < last;
        if (draft == null) {
            button(left, height - 30, span, CommonComponents.GUI_BACK, this::onClose);
        } else {
            button(left, height - 30, span / 2 - 2, CommonComponents.GUI_CANCEL, this::onClose);
            button(
                    width / 2 + 2,
                    height - 30,
                    span / 2 - 2,
                    tr("save"),
                    () -> {
                        try {
                            draft.save();
                            onClose();
                        } catch (IOException | RuntimeException failure) {
                            com.thelongtravail.TheLongTravail.LOGGER.warn(
                                    "Cannot save {}", file, failure);
                            alert(tr("failed"));
                        }
                    });
        }
    }

    private void turn(int delta) {
        page += delta;
        rebuildWidgets();
    }

    private void alert(Component message) {
        minecraft.setScreen(new AlertScreen(() -> minecraft.setScreen(this), title, message));
    }

    private static Component tr(String key) {
        return Component.translatable("travail.config." + key);
    }

    private Button button(int x, int y, int w, Component label, Runnable action) {
        return addRenderableWidget(
                Button.builder(label, ignored -> action.run()).bounds(x, y, w, 20).build());
    }

    @Override
    public void onClose() {
        if (field != null) {
            field = null;
            page = fieldPage;
        } else if (draft != null) {
            draft = null;
            page = filePage;
        } else {
            minecraft.setScreen(parent);
            return;
        }
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics graphics, int x, int y, float partialTick) {
        super.render(graphics, x, y, partialTick);
        String header = field != null ? field.name() : draft != null ? file : title.getString();
        graphics.drawCenteredString(
                font, font.plainSubstrByWidth(header, width - 12), width / 2, 12, 0xffffff);
        if (field == null)
            graphics.drawCenteredString(
                    font, Integer.toString(page + 1), width / 2, height - 49, 0xffffff);
    }
}
