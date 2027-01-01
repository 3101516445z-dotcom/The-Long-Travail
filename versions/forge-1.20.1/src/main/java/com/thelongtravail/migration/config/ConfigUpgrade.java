package com.thelongtravail.migration.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.thelongtravail.config.storage.ConfigFileIO;
import com.thelongtravail.config.storage.ConfigValidation;

import net.minecraftforge.common.ForgeConfigSpec;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

public final class ConfigUpgrade {
    record FileState(Path path, byte[] original, CommentedConfig values) {
        static FileState read(Path path) throws IOException {
            return read(path.getParent().getParent(), path);
        }

        static FileState read(Path root, Path path) throws IOException {
            byte[] original = Files.exists(path) ? Files.readAllBytes(path) : null;
            return new FileState(path, original, ConfigFileIO.readForMigration(root, path, original));
        }

        void save() throws IOException {
            ConfigFileIO.writeChecked(path, values, original);
        }
    }

    public static void beforeRegistration(Path root) throws IOException {
        witnessRewards(root.resolve("aspects"));
        EffectMigration.migrate(root);
        PoolMigration.migrate(root);
        migrateLooting(root.resolve("aspects"));
    }

    private static void migrateLooting(Path aspects) throws IOException {
        String oldKey = "items.sun_chaser.lootingBonusPerLevel";
        String newKey = "items.wuchang.lootingBonusPerLevel";
        var source = FileState.read(aspects.resolve("far_reach.toml"));
        if (!source.values().contains(oldKey)) return;
        var target = FileState.read(aspects.resolve("underworld.toml"));
        if (!target.values().contains(newKey)) {
            migrate107Default(source.values(), "items.sun_chaser.strikeCooldownSeconds", oldKey, .05, .025);
            target.values().set(newKey, source.values().getRaw(oldKey));
            target.save();
        }
        removeKey(source.values(), oldKey);
        source.save();
    }

    public static void witnessRewards(Path aspects) throws IOException {
        Path underworldFile = aspects.resolve("underworld.toml");
        Path boundlessFile = aspects.resolve("boundless.toml");
        if (!Files.exists(underworldFile) && !Files.exists(boundlessFile)) return;
        var underworld = ConfigFileIO.readForMigration(underworldFile);
        var boundless = ConfigFileIO.readForMigration(boundlessFile);
        String fishing = "travail.witness.fishing.";
        String slot = "travail.witness.extraGenericCurioSlots";
        Map<String, Object> rewards = new LinkedHashMap<>();
        for (String key : List.of("fishingSpecialItemChance", "fishingSpecialItems"))
            if (underworld.contains(fishing + key))
                rewards.put(fishing + key, underworld.getRaw(fishing + key));

        // 较早版本把联动标记存在 compatInitialization；较新的显式值优先。
        boolean changed = false;
        for (String group : List.of("travail.witness.compatInitialization", "presets.witness")) {
            if (!(underworld.getRaw(group) instanceof CommentedConfig presets)) continue;
            for (String namespace : List.copyOf(presets.valueMap().keySet())) {
                String suffix = namespace + ".fishingItemsAdded";
                if (underworld.contains(group + "." + suffix))
                    rewards.put(
                            "presets.witness." + suffix, underworld.getRaw(group + "." + suffix));
                removeKey(underworld, group + "." + suffix);
                changed |= removeKey(underworld, group + "." + namespace + ".fishingEntitiesAdded");
            }
        }
        // 先提交目标文件，再清理来源；中途退出可在下次启动重试。
        if (!rewards.isEmpty()) {
            Path abyssFile = aspects.resolve("abyss.toml");
            var abyss = ConfigFileIO.readForMigration(abyssFile);
            for (var entry : rewards.entrySet())
                if (!abyss.contains(entry.getKey())) abyss.set(entry.getKey(), entry.getValue());
            ConfigFileIO.write(abyssFile, abyss);
        }
        changed |= !rewards.isEmpty();
        for (String key :
                List.of(
                        "fishingSpecialItemChance",
                        "fishingSpecialItems",
                        "fishingEntityChance",
                        "fishingEntities")) changed |= removeKey(underworld, fishing + key);
        if (boundless.contains(slot)) {
            if (!underworld.contains(slot)) underworld.set(slot, boundless.getRaw(slot));
            ConfigFileIO.write(underworldFile, underworld);
            removeKey(boundless, slot);
            ConfigFileIO.write(boundlessFile, boundless);
        } else if (changed) {
            ConfigFileIO.write(underworldFile, underworld);
        }
    }

    // 只收起由本次迁移清空的分组；同组的其他自定义键留给原配置流程。
    static boolean removeKey(CommentedConfig config, String key) {
        if (!config.contains(key)) return false;
        while (true) {
            config.removeComment(key);
            config.remove(key);
            int dot = key.lastIndexOf('.');
            if (dot < 0) break;
            key = key.substring(0, dot);
            if (!(config.getRaw(key) instanceof CommentedConfig group) || !group.isEmpty()) break;
        }
        return true;
    }

    public static void beforeValidation(
            CommentedConfig config, ForgeConfigSpec spec, List<String> issues) {
        if (spec.getSpec().getRaw("travail.witness.cleanseOrGrantCount") != null)
            removeKey(config, "travail.witness.grantedEffectDurationSeconds");
        for (String group : List.of("items.spring_corner", "items.affection", "items.tokaido")) {
            if (spec.getSpec().contains(group)) removeKey(config, group + ".slots");
        }
        if (spec.getSpec().contains("items.kagotsurube.physicalBonus"))
            migrate107Default(config, "items.kagotsurube.physicalBonus", "items.kagotsurube.insight", 15, 12);
        migrateFireSettings(config, spec, issues);
        ConfigPresetMigration.migrate(config, spec);
        migrateEnvironmentPeak(
                config, spec, "items.icarus.", "sunnyPeak", "sunnyExtraPeak", issues);
        migrateEnvironmentPeak(
                config,
                spec,
                "items.midnight_lafite.",
                "shelteredNonClearPeak",
                "shelteredNonClearExtraPeak",
                issues);
    }

    // 同组的 1.0.8 新键由后续校验补齐；已有新键时保留用户选择的旧数值。
    private static void migrate107Default(
            CommentedConfig config,
            String newKey,
            String key,
            double oldDefault,
            double newDefault) {
        if (!config.contains(newKey)
                && config.getRaw(key) instanceof Number value
                && value.doubleValue() == oldDefault) config.set(key, newDefault);
    }

    private static void renameKey(
            CommentedConfig config,
            ForgeConfigSpec spec,
            String oldKey,
            String newKey,
            List<String> issues) {
        if (!spec.getSpec().contains(newKey) || !config.contains(oldKey)) return;
        if (!config.contains(newKey)) config.set(newKey, config.getRaw(oldKey));
        removeKey(config, oldKey);
        issues.add(oldKey + " -> " + newKey + ": 配置键已迁移 / Setting renamed");
    }

    private static void migrateFireSettings(
            CommentedConfig config, ForgeConfigSpec spec, List<String> issues) {
        renameKey(
                config,
                spec,
                "items.icarus.ignitionAffectsCreativeAndSpectator",
                "items.icarus.erosionAffectsCreativeAndSpectator",
                issues);
        for (String group : List.of("items.sun_chaser.", "items.relics.king.")) {
            renameKey(
                    config, spec, group + "burningBonus", group + "ragingEnvironmentBonus", issues);
        }

        // 旧点燃与旧减伤没有对应的新数值，交由校验流程移除并补齐新默认值。
        String key = "items.spring_corner.flowers.torchflower.igniteSeconds";
        if (!spec.getSpec().contains(key) || !config.contains(key)) return;
        Object raw = config.getRaw(key);
        if (raw instanceof Integer) return;
        try {
            double seconds = ConfigValidation.number(raw).doubleValue();
            if (seconds >= 0 && seconds <= 3600) {
                config.set(key, (int) seconds);
                issues.add(key + ": 点燃秒数已向下取整 / Ignition duration converted to whole seconds");
            }
        } catch (IllegalArgumentException ignored) {
            // 无效值由后续校验按默认值或上次有效值恢复。
        }
    }

    private static void migrateEnvironmentPeak(
            CommentedConfig config,
            ForgeConfigSpec spec,
            String prefix,
            String oldKey,
            String newKey,
            List<String> issues) {
        if (spec.getSpec().getRaw(prefix + newKey) == null
                || config.getRaw(prefix + newKey) != null
                || config.getRaw(prefix + oldKey) == null) return;
        try {
            double peak = ConfigValidation.number(config.getRaw(prefix + oldKey)).doubleValue();
            Object base = config.getRaw(prefix + "malicePeak");
            // 旧文件可能只设置了环境总峰值。缺失的基础值与校验阶段补入的默认值保持一致。
            if (base == null) {
                var definition = spec.getSpec().getRaw(prefix + "malicePeak");
                if (!(definition instanceof ForgeConfigSpec.ValueSpec value)) return;
                base = value.getDefault();
            }
            double ordinary = ConfigValidation.number(base).doubleValue();
            double extra =
                    BigDecimal.valueOf(peak).subtract(BigDecimal.valueOf(ordinary)).doubleValue();
            config.set(prefix + newKey, Math.max(.01, Math.min(1000, extra)));
            issues.add(
                    prefix
                            + oldKey
                            + " -> "
                            + newKey
                            + ": 环境总峰值已迁移为额外增量，下限0.01 / Total peak migrated to additional bonus,"
                            + " minimum 0.01");
        } catch (IllegalArgumentException ignored) {
            // 旧值无效时不生成新值；后续补齐默认值并清理旧键，问题原文由恢复流程归档。
        }
    }

    private ConfigUpgrade() {}
}
