package com.thelongtravail.migration.config;

import com.thelongtravail.migration.config.ConfigUpgrade.FileState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// 仅搬移已知的效果参数。来源的施加条件、持续时间、效果池和第三方字段不参与。
final class EffectMigration {
    private final Path root;
    private final List<FileState> changed = new ArrayList<>();
    private FileState target;

    static void migrate(Path root) throws IOException {
        EffectMigration migration = new EffectMigration(root);
        migration.collect("general.toml", "effects.amongAllThings.", "among_all_things.", "immuneToKill");
        migration.collect("aspects/flourishing.toml", "items.mistletoe.", "mistletoe.",
                "maxLevel", "speedBonusPerLevel", "damageBonusPerLevel", "damageReductionPerLevel",
                "expiryDamagePerLevel", "lootChancePerLevel");
        migration.collect("aspects/abyss.toml", "items.sea_salt_holiday.", "sea_salt_erosion.",
                "erosionSlowdown");
        migration.collect("aspects/deep_valley.toml", "travail.visualDeprivation.", "visual_deprivation.",
                "visualDeprivationFadeInTicks", "visualDeprivationFadeOutTicks",
                "worldDarkening", "peripheralOpacity", "clearRadius", "edgeSoftness",
                "distanceVeilStart", "distanceVeilEnd", "pulsePeriodSeconds", "pulseDepth",
                "distanceVeilEnabled", "pulseAffectsRadius", "refreshBlendTicks", "clearFadeOutTicks");
        migration.commit();
    }

    private EffectMigration(Path root) {
        this.root = root;
    }

    private void collect(String file, String from, String to, String... fields) throws IOException {
        Path path = root.resolve(file);
        if (!Files.exists(path)) return;
        FileState source = FileState.read(root, path);
        boolean moved = false;
        for (String field : fields) {
            String oldKey = from + field;
            if (!source.values().contains(oldKey)) continue;
            if (target == null) target = FileState.read(root, root.resolve("effects.toml"));
            String newKey = to + switch (field) {
                case "erosionSlowdown" -> "slowdownPerLevel";
                case "visualDeprivationFadeInTicks" -> "fadeInTicks";
                case "visualDeprivationFadeOutTicks" -> "fadeOutTicks";
                default -> field;
            };
            // 显式写入的新值优先，特别是 false 和 0。重试时只补缺失的键。
            if (!target.values().contains(newKey)) {
                target.values().set(newKey, source.values().getRaw(oldKey));
                String comment = source.values().getComment(oldKey);
                if (comment != null) target.values().setComment(newKey, comment);
            }
            moved |= ConfigUpgrade.removeKey(source.values(), oldKey);
        }
        if (moved) changed.add(source);
    }

    private void commit() throws IOException {
        if (changed.isEmpty()) return;
        Path backup = Files.createTempDirectory(root, "before-effect-split-");
        for (FileState source : changed) {
            Path copy = backup.resolve(root.relativize(source.path()));
            Files.createDirectories(copy.getParent());
            Files.write(copy, source.original());
        }
        if (target.original() != null) Files.write(backup.resolve("effects.toml"), target.original());
        // 目标写入失败时不得清理旧字段。源文件若被并发修改，保留其新内容以便下次启动重试。
        target.save();
        for (FileState source : changed) source.save();
    }
}
