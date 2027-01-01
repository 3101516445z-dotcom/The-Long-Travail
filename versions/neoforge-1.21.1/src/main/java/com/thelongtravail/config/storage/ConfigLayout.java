package com.thelongtravail.config.storage;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableCommentedConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.thelongtravail.config.Ability;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

final class ConfigLayout {
    static CommentedConfig arrange(Path file, UnmodifiableCommentedConfig source) {
        String name = file.endsWith("pools/effects.toml")
                ? "pools/effects.toml"
                : file.getFileName().toString();
        return arrange(name, List.of(), source);
    }

    private static CommentedConfig arrange(
            String file, List<String> path, UnmodifiableCommentedConfig source) {
        CommentedConfig result = CommentedConfig.of(LinkedHashMap::new, TomlFormat.instance());
        List<String> keys = new ArrayList<>(preferred(file, path));
        for (String key : source.valueMap().keySet()) {
            if (!keys.contains(key)) keys.add(key);
        }
        if (file.equals("flourishing.toml") && path.equals(List.of("items"))
                && keys.remove("spring_corner")) keys.add("spring_corner");
        for (String key : keys) {
            if (!source.valueMap().containsKey(key)) continue;
            Object value = source.valueMap().get(key);
            if (value instanceof UnmodifiableCommentedConfig child) {
                List<String> childPath = new ArrayList<>(path);
                childPath.add(key);
                value = arrange(file, childPath, child);
            }
            // 仅重排配置节；列表顺序、未知字段及其注释均保持原样。
            List<String> entryPath = List.of(key);
            result.set(entryPath, value);
            String comment = source.getComment(entryPath);
            if (comment != null) result.setComment(entryPath, comment);
        }
        return result;
    }

    private static List<String> preferred(String file, List<String> path) {
        if (file.equals("travail_abilities.toml")) return Ability.configOrder(path);
        if (path.isEmpty()) {
            return switch (file) {
                case "exploration.toml" ->
                        List.of("flourishing", "abyss", "far_reach", "deep_valley", "underworld", "boundless");
                case "rewards.toml" -> List.of("abyss", "boundless");
                case "pools/effects.toml" -> List.of("far_reach", "deep_valley");
                case "effects.toml" -> List.of(
                        "solar_flame", "sea_salt_erosion", "mistletoe", "physical_purification",
                        "magic_purification", "mara_transformation", "hatred_fire", "revival",
                        "among_all_things", "visual_deprivation");
                case "general.toml" ->
                        List.of(
                                "starter",
                                "requirements",
                                "malice",
                                "receivedMalice",
                                "carrying",
                                "journeyDetection",
                                "effectLimits",
                                "rewardDelivery",
                                "compatibility");
                case "client.toml" ->
                        List.of("nameEffects", "visualDeprivation", "messages", "timeStop");
                default -> List.of("travail", "items", "presets");
            };
        }
        if (path.equals(List.of("presets"))) {
            return List.of("exploration", "witness", "golden_age", "perfect_fluid");
        }
        if (path.equals(List.of("travail"))) {
            return List.of("requirements", "malice", "witness", "visualDeprivation");
        }
        if (path.equals(List.of("items", "phosphophyllite"))) {
            return List.of(
                    "maliceAttributes",
                    "maliceDamage",
                    "witnessAttributes",
                    "witnessDamage",
                    "healTrigger",
                    "healChance",
                    "healFraction",
                    "healCooldownTicks",
                    "healExcludedDamageTypes",
                    "excludedAttributes",
                    "damageAffectsCreativeAndSpectator");
        }
        if (path.equals(List.of("items", "azrael"))) {
            return List.of(
                    "maliceChance",
                    "targetChance",
                    "selfChance",
                    "selfExecutionAffectsCreativeAndSpectator",
                    "targetExecutionAffectsCreativeAndSpectator",
                    "executionWatchSeconds",
                    "damageAttempts",
                    "genericKillFallback",
                    "directDeathFallback");
        }
        if (path.equals(List.of("items", "boundless", "star"))) {
            return List.of(
                    "maliceChance",
                    "maliceDuration",
                    "maliceInterval",
                    "witnessChance",
                    "witnessDuration",
                    "witnessInterval",
                    "witnessCooldown",
                    "radius",
                    "groupLimit",
                    "maxFieldsPerChunk",
                    "affectCreativeAndSpectator");
        }
        return List.of();
    }

    private ConfigLayout() {}
}
