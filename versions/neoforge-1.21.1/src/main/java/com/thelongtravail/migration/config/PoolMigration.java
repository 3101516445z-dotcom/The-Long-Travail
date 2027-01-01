package com.thelongtravail.migration.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.config.PoolFiles;
import com.thelongtravail.migration.config.ConfigUpgrade.FileState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// 旧主题文件拆分。先提交全部候选池，随后清理来源，允许中途退出后重试。
final class PoolMigration {
    static void migrate(Path root) throws IOException {
        Map<String, FileState> targets = new LinkedHashMap<>();
        List<FileState> changed = new ArrayList<>();
        for (var aspect : TravailAspect.values()) {
            Path path = root.resolve("aspects/" + aspect.id() + ".toml");
            if (!Files.exists(path)) continue;
            FileState source = FileState.read(path);
            var split = new PoolMigration(root, aspect.id(), source.values(), targets);
            split.move(PoolFiles.EXPLORATION, "travail.requirements.biomes", "biomes");
            split.structures(aspect);
            split.markers(PoolFiles.EXPLORATION, "exploration", "requirements");
            switch (aspect) {
                case ABYSS -> {
                    split.witness(PoolFiles.REWARDS, "fishing.fishingSpecialItems");
                    split.witness(PoolFiles.REWARDS, "aquatic.entityTypes");
                    split.witness(PoolFiles.REWARDS, "aquatic.rewards");
                    split.markers(PoolFiles.REWARDS, "witness", "witness");
                }
                case BOUNDLESS -> {
                    split.witness(PoolFiles.REWARDS, "phantom.phantomDrops");
                    split.markers(PoolFiles.REWARDS, "witness", "witness");
                }
                case FAR_REACH, DEEP_VALLEY -> {
                    split.witness(PoolFiles.EFFECTS, "positiveEffects");
                    split.markers(PoolFiles.EFFECTS, "witness", "witness");
                }
                default -> {}
            }
            if (split.changed) changed.add(source);
        }
        if (changed.isEmpty()) return;
        Path backup = Files.createTempDirectory(root, "before-pool-split-");
        for (var source : changed)
            Files.write(backup.resolve(source.path().getFileName()), source.original());
        for (var target : targets.values()) target.save();
        for (var source : changed) source.save();
    }

    private final Path root;
    private final String aspect;
    private final CommentedConfig source;
    private final Map<String, FileState> targets;
    private boolean changed;

    private PoolMigration(Path root, String aspect, CommentedConfig source, Map<String, FileState> targets) {
        this.root = root;
        this.aspect = aspect;
        this.source = source;
        this.targets = targets;
    }

    // 只在拆分时识别旧版原样名单，留空的键由现行配置规范补齐。新文件里的显式值不动。
    private void structures(TravailAspect theme) throws IOException {
        String key = "travail.requirements.structures";
        Object value = source.getRaw(key);
        if (value == null) return;
        boolean useDefault = switch (theme) {
            case FLOURISHING -> List.of(
                    "minecraft:village_plains|@structure.minecraft.village_plains|1",
                    "minecraft:mansion|@structure.minecraft.mansion|1").equals(value);
            case ABYSS -> List.of(
                    "minecraft:monument|@structure.minecraft.monument|1",
                    "minecraft:ruined_portal_ocean|@structure.minecraft.ruined_portal_ocean|1").equals(value);
            default -> false;
        };
        if (useDefault) changed |= ConfigUpgrade.removeKey(source, key);
        else move(PoolFiles.EXPLORATION, key, "structures");
    }

    private void witness(String file, String key) throws IOException {
        move(file, "travail.witness." + key, key);
    }

    private void markers(String file, String group, String legacy) throws IOException {
        String key = "presets." + group;
        move(file, key, key);
        move(file, "travail." + legacy + ".compatInitialization", key);
    }

    private void move(String file, String from, String to) throws IOException {
        Object value = source.getRaw(from);
        if (value == null) return;
        if (!targets.containsKey(file)) targets.put(file, FileState.read(root.resolve(file)));
        var target = targets.get(file).values();
        String key = aspect + "." + to;
        Object current = target.getRaw(key);
        // 优先保留新文件的显式值，包括空名单和 false。预设记录逐项补缺。
        if (current == null) {
            target.set(key, value);
            String comment = source.getComment(from);
            if (comment != null) target.setComment(key, comment);
        } else if (current instanceof CommentedConfig group && value instanceof CommentedConfig old) {
            ConfigPresetMigration.mergeMissing(group, old);
        }
        ConfigUpgrade.removeKey(source, from);
        changed = true;
    }
}
