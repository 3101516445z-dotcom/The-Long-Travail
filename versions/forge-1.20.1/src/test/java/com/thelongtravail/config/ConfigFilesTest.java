package com.thelongtravail.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.thelongtravail.config.storage.ConfigFileIO;
import com.thelongtravail.config.storage.ConfigFilesDescription;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

// 校验实际配置规范与两份启动开关文件，布局样例另存，避免覆盖规范输出。
public final class ConfigFilesTest {
    private static final boolean FORGE = true;
    private static final List<String> THEMES =
            List.of("flourishing", "abyss", "far_reach", "deep_valley", "underworld", "boundless");

    public static void verify(Path root, Set<String> files) throws IOException {
        var expected = new HashSet<>(List.of(
                "general.toml", "effects.toml", "travail_abilities.toml",
                "utility_items.toml", "client.toml",
                "pools/exploration.toml", "pools/effects.toml", "pools/rewards.toml"));
        for (String theme : THEMES) expected.add("aspects/" + theme + ".toml");
        require(files.equals(expected), "Unexpected config layout " + files);
        for (var kind : ItemSwitchFile.values()) {
            String name = kind == ItemSwitchFile.REGISTRATION
                    ? "item-registration.toml" : "item-acquisition.toml";
            var path = root.resolve(name);
            kind.read(path);
            var before = Files.readString(path);
            kind.read(path);
            require(before.equals(Files.readString(path)), name);
            var switches = ConfigFileIO.read(path);
            ItemRegistrationConfig.GROUPS.forEach((theme, ids) -> {
                for (String id : ids) require(switches.contains(theme + "." + id), name + ": " + id);
            });
            expected.add(name);
        }
        require(expected.size() == 16, "File count");
        for (String guide : List.of(ConfigFilesDescription.GUIDE, ConfigFilesDescription.GUIDE_EN)) {
            for (String file : expected) require(guide.contains(file), "Missing guide path " + file);
            var paths = Pattern.compile("(?:pools|aspects)/[a-z_]+\\.toml").matcher(guide);
            while (paths.find()) require(expected.contains(paths.group()), paths.group());
            var keys = Pattern.compile("(?m)^([a-z_/-]+\\.toml) → ([a-zA-Z_.]+)$").matcher(guide);
            String aquatic = guide.substring(guide.indexOf("\n[P05] "), guide.indexOf("\n[P06] "));
            require(aquatic.contains("alexsmobs") == FORGE && aquatic.contains("alexscaves") == FORGE,
                    "Aquatic guide sources");
            require(guide.contains("attributeslib") == FORGE
                    && guide.contains("apothic_attributes") != FORGE
                    && !guide.contains("enigmaticlegacyplus:astral_fruit")
                    && guide.contains("RSI") == FORGE,
                    "Platform-specific guide sources");
            int checked = 0;
            while (keys.find()) {
                require(ConfigFileIO.read(root.resolve(keys.group(1))).contains(keys.group(2)), keys.group());
                checked++;
            }
            require(checked == 12, "Common settings index");
            require(guide.contains("general.toml → requirements.essenceUseLimit"), "Essence limit index");
        }

        var exploration = pool(root, "exploration", THEMES);
        var effects = pool(root, "effects", List.of("far_reach", "deep_valley"));
        var rewards = pool(root, "rewards", List.of("abyss", "boundless"));
        for (String theme : THEMES) {
            String name = "aspects/" + theme + ".toml";
            var file = root.resolve(name);
            var aspect = ConfigFileIO.read(file);
            require(!aspect.contains("travail.requirements") && !aspect.contains("presets.exploration")
                    && !aspect.contains("presets.witness"), name);
            for (String key : List.of("biomes", "structures", "presets.exploration"))
                require(exploration.contains(theme + "." + key), theme + "." + key);
            if (theme.equals("flourishing")) {
                CommentedConfig items = aspect.get("items");
                var keys = List.copyOf(items.valueMap().keySet());
                require(keys.get(keys.size() - 1).equals("spring_corner"), "Final item");
            }
            if (theme.equals("far_reach") || theme.equals("deep_valley")) {
                require(effects.contains(theme + ".positiveEffects"), theme);
                require(!aspect.contains("travail.witness.positiveEffects"), name);
                String prefix = theme + ".presets.witness.";
                require(effects.contains(prefix + "attributeslib.positiveEffectsAdded") == FORGE
                        && effects.contains(prefix + "apothic_attributes.positiveEffectsAdded") != FORGE,
                        "Attribute namespace " + theme);
                checkLinks(root, name, "pools/effects.toml");
            }
            if (theme.equals("abyss") || theme.equals("boundless")) {
                checkLinks(root, name, "pools/rewards.toml");
                var keys = theme.equals("abyss")
                        ? List.of("fishing.fishingSpecialItems", "aquatic.entityTypes", "aquatic.rewards")
                        : List.of("phantom.phantomDrops");
                for (String key : keys)
                    require(rewards.contains(theme + "." + key)
                            && !aspect.contains("travail.witness." + key), key);
            }
        }
        for (String mod : List.of("alexsmobs", "alexscaves"))
            require(rewards.contains("abyss.presets.witness." + mod + ".aquaticEntityTypesAdded")
                    == FORGE, mod);
        require(ConfigFileIO.read(root.resolve("aspects/far_reach.toml"))
                .contains("presets.golden_age.enigmaticlegacyplus.foodBlacklistAdded") != FORGE,
                "Enigmatic Legacy Plus");
        var general = ConfigFileIO.read(root.resolve("general.toml"));
        require(Integer.valueOf(2).equals(general.get("requirements.essenceUseLimit")), "Default Essence limit");
        checkLinks(root, "general.toml", "pools/exploration.toml");
    }

    private static void checkLinks(Path root, String from, String to) throws IOException {
        require(Files.readString(root.resolve(from)).contains(to), from + " -> " + to);
        require(Files.readString(root.resolve(to)).contains(from), to + " -> " + from);
    }

    private static CommentedConfig pool(Path root, String name, List<String> groups) throws IOException {
        Path path = root.resolve("pools/" + name + ".toml");
        var config = ConfigFileIO.read(path);
        require(List.copyOf(config.valueMap().keySet()).equals(groups), name);
        String text = Files.readString(path);
        int footer = text.indexOf("#Preset injection");
        require(footer > text.indexOf("[" + groups.get(groups.size() - 1) + "]")
                && footer == text.lastIndexOf("#Preset injection"), name + " footer");
        for (String group : groups)
            require(text.indexOf("[" + group + ".presets]") > footer, group);
        return config;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private ConfigFilesTest() {}
}
