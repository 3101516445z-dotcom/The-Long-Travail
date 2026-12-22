package com.thelongtravail.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.thelongtravail.config.storage.ConfigFileIO;
import com.thelongtravail.config.storage.ConfigFilesDescription;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

enum ItemSwitchFile {
    REGISTRATION,
    ACQUISITION;

    Set<String> read(Path file) {
        try {
            var config = ConfigFileIO.read(file);
            var disabled = new LinkedHashSet<String>();
            boolean changed = false;
            for (var group : ItemRegistrationConfig.GROUPS.entrySet()) {
                Object section = config.get(group.getKey());
                if (section != null && !(section instanceof UnmodifiableConfig))
                    throw new IllegalArgumentException("Expected a table: " + group.getKey());
                String heading =
                        switch (group.getKey()) {
                            case "flourishing" -> "繁茂\nFlourishing";
                            case "abyss" -> "归墟\nAbyss";
                            case "far_reach" -> "穷遐\nFar Reach";
                            case "deep_valley" -> "幽谷\nDeep Valley";
                            case "underworld" -> "冥府\nUnderworld";
                            case "boundless" -> "无垠\nBoundless";
                            default -> throw new IllegalArgumentException(group.getKey());
                        };
                if (group.getKey().equals("flourishing") && this == ACQUISITION)
                    heading =
                            "主题物品的内置获取方式，修改后重启生效。不会关闭物品注册或使用功能。\n"
                                    + "Built-in sources of theme items. Restart after editing. "
                                    + "Registration and use are unaffected.\n\n"
                                    + heading;
                if (group.getKey().equals("flourishing") && this == REGISTRATION)
                    heading =
                            "主题物品开关\n"
                                    + "Theme item registration\n"
                                    + "修改后需重启游戏或服务器；联机双方的设置必须一致。\n"
                                    + "Restart the game or server after editing; both sides must"
                                    + " match.\n"
                                    + "关闭注册可能使旧存档中的对应物品丢失，请先备份世界。\n"
                                    + "Disabling registration may remove saved items; back up the world"
                                    + " first.\n\n"
                                    + heading;
                if (!heading.equals(config.getComment(group.getKey()))) {
                    config.setComment(group.getKey(), heading);
                    changed = true;
                }
                for (String id : group.getValue()) {
                    String key = group.getKey() + "." + id;
                    Object value = config.get(key);
                    if (value == null) {
                        config.set(key, true);
                        changed = true;
                    } else if (!(value instanceof Boolean)) {
                        throw new IllegalArgumentException("Expected true or false: " + key);
                    } else if (Boolean.FALSE.equals(value)) disabled.add(id);
                    String comment =
                            ConfigFilesDescription.itemLabel(id)
                                    + "\n"
                                    + (this == ACQUISITION
                                            ? "true：启用苦旅提供的获取方式。false：关闭苦旅提供的获取方式。\n"
                                                    + "true: enable built-in sources. "
                                                    + "false: disable built-in sources."
                                            : "true：启用此物品；false：禁用此物品。\n"
                                                    + "true: register this item; "
                                                    + "false: disable its registration.");
                    if (!comment.equals(config.getComment(key))) {
                        config.setComment(key, comment);
                        changed = true;
                    }
                }
            }
            for (var entry : config.entrySet()) {
                var known = ItemRegistrationConfig.GROUPS.get(entry.getKey());
                if (known == null) warn(entry.getKey());
                else if (entry.getValue() instanceof UnmodifiableConfig section)
                    for (var key : section.entrySet())
                        if (!known.contains(key.getKey()))
                            warn(entry.getKey() + "." + key.getKey());
            }
            if (changed) {
                ConfigFileIO.write(file, config);
            }
            return Collections.unmodifiableSet(disabled);
        } catch (Exception failure) {
            throw new IllegalStateException(
                    "Cannot load startup item switches / 物品开关配置读取失败: "
                            + file
                            + "; repair and restart / 修复后重启",
                    failure);
        }
    }

    private void warn(String key) {
        com.thelongtravail.TheLongTravail.LOGGER.warn(
                "Unknown {} key (preserved): {}", this, key);
    }
}
