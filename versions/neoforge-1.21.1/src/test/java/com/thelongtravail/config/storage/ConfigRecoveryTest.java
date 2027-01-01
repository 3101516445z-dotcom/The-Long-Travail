package com.thelongtravail.config.storage;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.thelongtravail.migration.config.ConfigUpgrade;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class ConfigRecoveryTest {
    private static int checks;

    private static void expect(boolean value, String label) {
        if (!value) throw new AssertionError(label);
        checks++;
    }

    private static CommentedConfig parse(String text) {
        return ConfigFileIO.parse(text.getBytes(StandardCharsets.UTF_8));
    }

    private static ModConfigSpec spec() {
        var builder = new ModConfigSpec.Builder();
        builder.defineInRange("chance", .07, 0, 1);
        builder.defineInRange("count", 4, 1, 20);
        builder.define("group.enabled", true);
        return builder.build();
    }

    private static void checkPresetWriteProtection(Path root) throws Exception {
        String name = "preset-write.toml";
        Path path = root.resolve(name);
        var config = new ManagedConfig(spec(), name, root);
        var active = ConfigFileIO.read(path);
        var loadedType = Class.forName("net.neoforged.fml.config.LoadedConfig");
        var constructor =
                loadedType.getDeclaredConstructor(
                        CommentedConfig.class,
                        Path.class,
                        net.neoforged.fml.config.ModConfig.class);
        constructor.setAccessible(true);
        config.acceptConfig(
                (net.neoforged.fml.config.IConfigSpec.ILoadedConfig)
                        constructor.newInstance(active, path, null));

        Files.writeString(path, "# launcher comment\n" + Files.readString(path));
        expect(
                config.update(
                        candidate -> {
                            candidate.set("group.enabled", false);
                            return true;
                        }),
                "Preset applies after comment-only rewrite");
        expect(
                Boolean.FALSE.equals(ConfigFileIO.read(path).get("group.enabled")),
                "Preset reaches the disk");

        String external = Files.readString(path).replace("count = 4", "count = 17");
        Files.writeString(path, external);
        expect(
                !config.update(
                        candidate -> {
                            throw new AssertionError(
                                    "Preset callback ran after an external value change");
                        }),
                "External value change blocks the preset");
        expect(external.equals(Files.readString(path)), "External value is preserved");

        String malformed = "count = [";
        Files.writeString(path, malformed);
        expect(
                !config.update(
                        candidate -> {
                            throw new AssertionError("Preset callback ran on malformed TOML");
                        }),
                "Malformed disk configuration skips the preset without aborting startup");
        expect(
                malformed.equals(Files.readString(path)),
                "Malformed file remains available for recovery");
    }

    private static void balanceDefaults(
            Path root,
            String key,
            double oldValue,
            double newValue,
            String newKey,
            double addedDefault)
            throws Exception {
        var builder = new ModConfigSpec.Builder();
        builder.defineInRange(key, newValue, 0, 100);
        builder.defineInRange(newKey, addedDefault, 0, 100);
        var definition = builder.build();
        for (boolean hasNewKey : List.of(false, true)) {
            for (double original : List.of(oldValue, 0.0, 7.0)) {
                Path directory = root.resolve("balance-" + key + "-" + hasNewKey + "-" + original);
                Path file = directory.resolve("aspect.toml");
                var config = parse("");
                config.set(key, original);
                if (hasNewKey) config.set(newKey, 3.0);
                ConfigFileIO.write(file, config);
                var result = ConfigRecovery.prepare(directory, file, definition);
                double expected = !hasNewKey && original == oldValue ? newValue : original;
                expect(
                        Double.valueOf(expected).equals(result.get(key)),
                        "balance migration " + key);
                expect(
                        Double.valueOf(hasNewKey ? 3.0 : addedDefault).equals(result.get(newKey)),
                        "explicit new setting preserved");
                byte[] once = Files.readAllBytes(file);
                ConfigRecovery.prepare(directory, file, definition);
                expect(
                        Arrays.equals(once, Files.readAllBytes(file)),
                        "repeat balance migration stable");
            }
        }
    }

    private static void fireSettings(Path root) throws Exception {
        var builder = new ModConfigSpec.Builder();
        String icarus = "items.icarus.";
        String flower = "items.spring_corner.flowers.torchflower.";
        String oldMode = icarus + "ignitionAffectsCreativeAndSpectator";
        String mode = icarus + "erosionAffectsCreativeAndSpectator";
        String seconds = flower + "igniteSeconds";
        String sun = "items.sun_chaser.";
        String king = "items.relics.king.";
        builder.define(mode, false);
        builder.defineInRange(icarus + "erosionSeconds", 4, 0, 3600);
        builder.defineInRange(seconds, 6, 0, 3600);
        builder.define(flower + "enabled", true);
        for (String group : List.of(sun, king))
            builder.defineInRange(group + "ragingEnvironmentBonus", .3, 0, 100);
        var definition = builder.build();
        for (int scenario = 0; scenario < 5; scenario++) {
            Path directory = root.resolve("fire-" + scenario);
            Path file = directory.resolve("aspect.toml");
            var config = parse("");
            config.set(oldMode, true);
            config.set(sun + "burningBonus", 0.0);
            config.set(king + "burningBonus", .77);
            config.set(icarus + "igniteSeconds", 0);
            config.set(flower + "bonus", 0.0);
            config.set(flower + "enabled", false);
            if (scenario == 1) {
                config.set(mode, false);
                config.set(king + "ragingEnvironmentBonus", .42);
                config.set(icarus + "erosionSeconds", 9);
                config.set(seconds, 8.9);
            }
            if (scenario == 2) config.set(seconds, 0.0);
            if (scenario == 3) config.set(seconds, 3600);
            if (scenario == 4) config.set(seconds, -1.5);
            ConfigFileIO.write(file, config);
            var result = ConfigRecovery.prepare(directory, file, definition);
            expect(Boolean.valueOf(scenario != 1).equals(result.get(mode)), "mode priority");
            expect(
                    Double.valueOf(0).equals(result.get(sun + "ragingEnvironmentBonus")),
                    "zero bonus");
            expect(
                    Double.valueOf(scenario == 1 ? .42 : .77)
                            .equals(result.get(king + "ragingEnvironmentBonus")),
                    "king bonus");
            expect(
                    Integer.valueOf(scenario == 1 ? 9 : 4)
                            .equals(result.get(icarus + "erosionSeconds")),
                    "erosion default");
            expect(
                    Integer.valueOf(List.of(6, 8, 0, 3600, 6).get(scenario))
                            .equals(result.get(seconds)),
                    "whole seconds");
            expect(Boolean.FALSE.equals(result.get(flower + "enabled")), "flower switch");
            for (String old :
                    List.of(
                            oldMode,
                            sun + "burningBonus",
                            king + "burningBonus",
                            icarus + "igniteSeconds",
                            flower + "bonus")) expect(!result.contains(old), "obsolete key " + old);
            byte[] once = Files.readAllBytes(file);
            ConfigRecovery.prepare(directory, file, definition);
            expect(Arrays.equals(once, Files.readAllBytes(file)), "stable fire migration");
        }
    }

    private static void fixedAccessorySlots(Path root) throws Exception {
        for (String group : List.of("items.spring_corner", "items.affection", "items.tokaido")) {
            var builder = new ModConfigSpec.Builder();
            builder.defineInRange(group + ".amount", 1, 1, 10);
            var definition = builder.build();
            Path directory = root.resolve("fixed-slots").resolve(group);
            Path file = directory.resolve("aspects.toml");
            var original = parse("");
            original.set(group + ".amount", 7);
            original.set(group + ".slots", List.of("custom_slot"));
            original.setComment(group + ".slots", "legacy slots");
            ConfigFileIO.write(file, original);
            ConfigRecovery.prepare(directory, file, definition);
            byte[] migrated = Files.readAllBytes(file);
            var saved = ConfigFileIO.parse(migrated);
            expect(!saved.contains(group + ".slots"), "obsolete slots removed: " + group);
            expect(Integer.valueOf(7).equals(saved.get(group + ".amount")), "sibling preserved");
            expect(!Files.exists(directory.resolve("invalid")), "migration needs no repair");
            ConfigRecovery.prepare(directory, file, definition);
            expect(Arrays.equals(migrated, Files.readAllBytes(file)), "repeat migration stable");
        }
    }

    private static void presetMigration(Path root) throws Exception {
        var oldGroups =
                List.of(
                        "travail.requirements.compatInitialization",
                        "travail.witness.compatInitialization",
                        "items.golden_age.compatInitialization",
                        "items.perfect_fluid.compatInitialization");
        var newGroups = List.of("exploration", "witness", "golden_age", "perfect_fluid");
        var builder = new ModConfigSpec.Builder();
        var original = parse("");
        for (int i = 0; i < oldGroups.size(); i++) {
            String ordinary = oldGroups.get(i).replace("compatInitialization", "pool");
            builder.defineListAllowEmpty(ordinary, List.of(), value -> value instanceof String);
            original.set(ordinary, List.of("last", "first", "last"));
            builder.define("presets." + newGroups.get(i) + ".demo.done", false);
            builder.define("presets." + newGroups.get(i) + ".demo.pending", true);
            original.set(oldGroups.get(i) + ".demo.done", true);
            original.set(oldGroups.get(i) + ".demo.pending", false);
        }
        var definition = builder.build();
        Path file = root.resolve("preset-migration/aspects/demo.toml");
        ConfigFileIO.write(file, original);
        var migrated = ConfigRecovery.prepare(file.getParent(), file, definition);
        for (int i = 0; i < oldGroups.size(); i++) {
            String target = "presets." + newGroups.get(i);
            expect(
                    Boolean.TRUE.equals(migrated.get(target + ".demo.done")),
                    "Processed state survives: " + target);
            expect(
                    Boolean.FALSE.equals(migrated.get(target + ".demo.pending")),
                    "Pending state survives: " + target);
            expect(!migrated.contains(oldGroups.get(i)), "Old section removed: " + target);
            expect(
                    migrated.get(oldGroups.get(i).replace("compatInitialization", "pool"))
                            .equals(List.of("last", "first", "last")),
                    "Ordinary list order and duplicates unchanged");
        }
        expect(
                !Files.exists(file.getParent().resolve("invalid")),
                "Valid migration needs no recovery archive");
        byte[] once = Files.readAllBytes(file);
        ConfigRecovery.prepare(file.getParent(), file, definition);
        expect(
                Arrays.equals(once, Files.readAllBytes(file)),
                "Migration is stable on subsequent starts");

        for (int i = 0; i < oldGroups.size(); i++) {
            String target = "presets." + newGroups.get(i);
            original.set(target + ".demo.done", false);
            original.set(target + ".demo.pending", true);
        }
        var result = ConfigValidation.validate(original, definition, migrated);
        expect(
                !result.rejected() && result.issues().isEmpty(),
                "Mixed old/new paths accepted on reload");
        for (String group : newGroups) {
            expect(
                    Boolean.FALSE.equals(original.get("presets." + group + ".demo.done")),
                    "New false wins: " + group);
            expect(
                    Boolean.TRUE.equals(original.get("presets." + group + ".demo.pending")),
                    "New true wins: " + group);
        }

        var partial = parse("");
        partial.set(oldGroups.get(0) + ".demo.done", true);
        partial.set(oldGroups.get(0) + ".demo.pending", false);
        partial.setComment(oldGroups.get(0) + ".demo.done", "player marker note");
        partial.set("presets.exploration.demo.pending", true);
        ConfigUpgrade.beforeValidation(partial, definition, new java.util.ArrayList<>());
        expect(
                Boolean.TRUE.equals(partial.get("presets.exploration.demo.done")),
                "Partial new group inherits missing old markers");
        expect(
                Boolean.TRUE.equals(partial.get("presets.exploration.demo.pending")),
                "Partial new group keeps explicit markers");
        expect(
                "player marker note".equals(partial.getComment("presets.exploration.demo.done")),
                "Migration retains marker comments");
        partial.set("presets.exploration.demo.done", "invalid");
        expect(
                ConfigValidation.validate(partial, definition, migrated).rejected(),
                "Invalid migrated record still validated");
        expect(
                Boolean.TRUE.equals(partial.get("presets.exploration.demo.done")),
                "Invalid reload record uses previous valid state");
    }

    private static void witnessUpgrade(Path root) throws Exception {
        Path aspects = root.resolve("witness/aspects");
        Path old = aspects.resolve("underworld.toml");
        Path next = aspects.resolve("abyss.toml");
        Path slots = aspects.resolve("boundless.toml");
        String fish = "travail.witness.fishing.";
        String slot = "travail.witness.extraGenericCurioSlots";
        String marker = "presets.witness.demo.fishingItemsAdded";
        var underworld = parse("");
        underworld.set(fish + "fishingSpecialItems", List.of());
        underworld.set(fish + "fishingSpecialItemChance", 0);
        underworld.set(fish + "fishingEntities", List.of("minecraft:cow|1"));
        underworld.set("travail.witness.compatInitialization.demo.fishingItemsAdded", true);
        underworld.set(marker, false);
        underworld.set("presets.witness.demo.fishingEntitiesAdded", true);
        underworld.set("presets.witness.demo.unrelated", false);
        var boundless = parse("");
        boundless.set(slot, 0);
        var abyss = parse("");
        abyss.set(fish + "fishingSpecialItemChance", .37);
        ConfigFileIO.write(old, underworld);
        ConfigFileIO.write(slots, boundless);
        ConfigFileIO.write(next, abyss);
        ConfigUpgrade.witnessRewards(aspects);
        abyss = ConfigFileIO.read(next);
        expect(
                List.of().equals(abyss.get(fish + "fishingSpecialItems")),
                "empty custom pool retained");
        expect(
                Double.valueOf(.37).equals(abyss.get(fish + "fishingSpecialItemChance")),
                "new chance wins");
        expect(Boolean.FALSE.equals(abyss.get(marker)), "explicit pending preset retained");
        expect(Integer.valueOf(0).equals(ConfigFileIO.read(old).get(slot)), "zero slot retained");
        expect(!ConfigFileIO.read(slots).contains(slot), "old slot retired");
        expect(
                !ConfigFileIO.read(old).contains("travail.witness.fishing")
                        && Boolean.FALSE.equals(
                                ConfigFileIO.read(old).get("presets.witness.demo.unrelated")),
                "retired fishing keys removed without touching sibling");
        var files = List.of(old, next, slots);
        var bytes = new ArrayList<byte[]>();
        for (Path file : files) bytes.add(Files.readAllBytes(file));
        ConfigUpgrade.witnessRewards(aspects);
        for (int i = 0; i < files.size(); i++)
            expect(
                    Arrays.equals(bytes.get(i), Files.readAllBytes(files.get(i))),
                    "second run stable");

        underworld = parse("");
        underworld.set("travail.witness.compatInitialization.old.fishingEntitiesAdded", false);
        underworld.set("presets.witness.demo.fishingEntitiesAdded", true);
        ConfigFileIO.write(old, underworld);
        ConfigUpgrade.witnessRewards(aspects);
        expect(ConfigFileIO.read(old).isEmpty(), "retired markers alone removed in both layouts");
        expect(
                Arrays.equals(bytes.get(1), Files.readAllBytes(next)),
                "no reward changes for entity-only markers");

        underworld = parse("");
        underworld.set("travail.witness.compatInitialization.demo.fishingItemsAdded", true);
        underworld.set(fish + "fishingSpecialItemChance", 0);
        ConfigFileIO.write(old, underworld);
        Files.writeString(next, "broken = [");
        ConfigUpgrade.witnessRewards(aspects);
        abyss = ConfigFileIO.read(next);
        expect(
                Integer.valueOf(0).equals(abyss.get(fish + "fishingSpecialItemChance"))
                        && Boolean.TRUE.equals(abyss.get(marker)),
                "older marker and disabled chance inherited");
        try (var archives = Files.walk(aspects.getParent().resolve("invalid"))) {
            Path backup =
                    archives.filter(path -> path.endsWith("abyss.toml")).findFirst().orElseThrow();
            expect(Files.readString(backup).equals("broken = ["), "broken destination archived");
        }
    }

    private static void poolSplit(Path root) throws Exception {
        Path aspects = Files.createDirectories(root.resolve("aspects"));
        Path pools = Files.createDirectories(root.resolve("pools"));
        for (var theme : com.thelongtravail.TravailAspect.values()) {
            Files.writeString(aspects.resolve(theme.id() + ".toml"), """
                    [travail.requirements]
                    biomes = ["minecraft:plains|Custom|27"]
                    structures = []
                    [travail.requirements.compatInitialization]
                    terralithBiomesAdded = true
                    [presets.exploration]
                    terralithBiomesAdded = false
                    """);
        }
        Path abyss = aspects.resolve("abyss.toml");
        Files.writeString(abyss, """
                [travail.witness.fishing]
                fishingSpecialItems = ["minecraft:stone|23|1|2"]
                fishingSpecialItemChance = 0.37
                [travail.witness.aquatic]
                entityTypes = ["minecraft:cod", "minecraft:salmon"]
                rewards = ["minecraft:apple|1|1|1"]
                [presets.witness.demo]
                fishingItemsAdded = true
                aquaticRewardsAdded = true
                [presets.perfect_fluid]
                demo = false
                """, StandardOpenOption.APPEND);
        Files.writeString(aspects.resolve("deep_valley.toml"),
                "[travail.witness]\npositiveEffects = []\n", StandardOpenOption.APPEND);
        Path rewards = pools.resolve("rewards.toml");
        Files.writeString(rewards, """
                abyss.aquatic.rewards = []
                abyss.presets.witness.demo.fishingItemsAdded = false
                """);
        byte[] original = Files.readAllBytes(abyss);
        ConfigUpgrade.beforeRegistration(root);
        var exploration = ConfigFileIO.read(pools.resolve("exploration.toml"));
        for (var theme : com.thelongtravail.TravailAspect.values()) {
            String prefix = theme.id() + ".";
            expect(List.of("minecraft:plains|Custom|27").equals(exploration.getRaw(prefix + "biomes"))
                    && List.of().equals(exploration.getRaw(prefix + "structures")), prefix + "lists");
            expect(Boolean.FALSE.equals(exploration.getRaw(prefix + "presets.exploration.terralithBiomesAdded")),
                    prefix + "current marker wins");
        }
        var r = ConfigFileIO.read(rewards);
        expect(List.of("minecraft:stone|23|1|2").equals(r.getRaw("abyss.fishing.fishingSpecialItems"))
                && List.of("minecraft:cod", "minecraft:salmon").equals(r.getRaw("abyss.aquatic.entityTypes")),
                "Custom reward and entity order");
        expect(List.of().equals(r.getRaw("abyss.aquatic.rewards"))
                && Boolean.FALSE.equals(r.getRaw("abyss.presets.witness.demo.fishingItemsAdded"))
                && Boolean.TRUE.equals(r.getRaw("abyss.presets.witness.demo.aquaticRewardsAdded")),
                "New empty list and false win, missing marker merged");
        expect(List.of().equals(ConfigFileIO.read(pools.resolve("effects.toml"))
                .getRaw("deep_valley.positiveEffects")), "Empty effects survive migration");
        var remaining = ConfigFileIO.read(abyss);
        expect(!remaining.contains("travail.requirements") && !remaining.contains("presets.witness")
                && remaining.contains("presets.perfect_fluid.demo")
                && Double.valueOf(0.37).equals(remaining.getRaw("travail.witness.fishing.fishingSpecialItemChance")),
                "Only pool settings moved");
        byte[] once = Files.readAllBytes(rewards);
        ConfigUpgrade.beforeRegistration(root);
        try (var entries = Files.list(root)) {
            var backups = entries.filter(p -> p.getFileName().toString().startsWith("before-pool-split-")).toList();
            expect(backups.size() == 1
                    && Arrays.equals(original, Files.readAllBytes(backups.get(0).resolve("abyss.toml")))
                    && Arrays.equals(once, Files.readAllBytes(rewards)), "Exact backup and idempotent restart");
        }
        Files.move(rewards, root.resolve("removed.toml"));
        ConfigUpgrade.beforeRegistration(root);
        expect(!Files.exists(rewards), "Do not restore retired keys");
    }

    private static void aspectUpgrade(Path root) throws Exception {
        Path aspects = Files.createDirectories(root.resolve("aspects"));
        Path far = aspects.resolve("far_reach.toml");
        Path underworld = aspects.resolve("underworld.toml");
        String oldKey = "items.sun_chaser.lootingBonusPerLevel";
        String newKey = "items.wuchang.lootingBonusPerLevel";
        for (boolean modern : List.of(false, true)) {
            for (double value : List.of(.05, .073, 0.0)) {
                var old = parse("");
                old.set(oldKey, value);
                if (modern) old.set("items.sun_chaser.strikeCooldownSeconds", 3.0);
                ConfigFileIO.write(far, old);
                ConfigFileIO.write(underworld, parse("items.wuchang.treasureChance = 0.2"));
                ConfigUpgrade.beforeRegistration(root);
                var current = ConfigFileIO.read(underworld);
                double expected = !modern && value == .05 ? .025 : value;
                expect(Double.valueOf(expected).equals(current.get(newKey))
                        && Double.valueOf(.2).equals(current.get("items.wuchang.treasureChance")),
                        "Looting moved without changing other Wuchang settings");
                var remaining = ConfigFileIO.read(far);
                expect(!remaining.contains(oldKey)
                        && modern == remaining.contains("items.sun_chaser.strikeCooldownSeconds"),
                        "Only the old Looting key retired");
            }
        }
        Files.writeString(far, oldKey + " = 0.073");
        Files.writeString(aspects.resolve("flourishing.toml"), """
                [travail.requirements]
                structures = ["minecraft:village_plains|@structure.minecraft.village_plains|1",
                              "minecraft:mansion|@structure.minecraft.mansion|1"]
                """);
        Files.writeString(aspects.resolve("abyss.toml"), """
                [travail.requirements]
                structures = ["minecraft:monument|@structure.minecraft.monument|2",
                              "minecraft:ruined_portal_ocean|@structure.minecraft.ruined_portal_ocean|1"]
                """);
        ConfigUpgrade.beforeRegistration(root);
        expect(Double.valueOf(0).equals(ConfigFileIO.read(underworld).get(newKey)),
                "Explicit zero wins over old Looting");
        Path path = root.resolve("pools/exploration.toml");
        var pool = ConfigFileIO.read(path);
        expect(!pool.contains("flourishing.structures"), "Use the current Flourishing default");
        expect(List.of("minecraft:monument|@structure.minecraft.monument|2",
                "minecraft:ruined_portal_ocean|@structure.minecraft.ruined_portal_ocean|1")
                .equals(pool.getRaw("abyss.structures")), "Custom Abyss weight retained");
        pool.set("flourishing.structures", List.of(
                "minecraft:village_plains|@structure.minecraft.village_plains|1",
                "minecraft:mansion|@structure.minecraft.mansion|1"));
        ConfigFileIO.write(path, pool);
        byte[] once = Files.readAllBytes(path);
        ConfigUpgrade.beforeRegistration(root);
        expect(Arrays.equals(once, Files.readAllBytes(path)), "Never re-add a removed structure");
    }

    private static void effectSplit(Path root) throws Exception {
        Files.createDirectories(root.resolve("aspects"));
        Files.createDirectories(root.resolve("pools"));
        var original = Map.of(
                "general.toml", "[effects.amongAllThings]\nimmuneToKill = false\n",
                "aspects/abyss.toml", """
                        [items.sea_salt_holiday]
                        erosionSlowdown = 0.32
                        erosionDurationSeconds = 13.0
                        """,
                "aspects/flourishing.toml", """
                        [items.mistletoe]
                        durationSeconds = 57.0
                        maxLevel = 23
                        speedBonusPerLevel = 0.04
                        damageBonusPerLevel = 0.13
                        damageReductionPerLevel = 0.07
                        expiryDamagePerLevel = 0.08
                        lootChancePerLevel = 0.12
                        """,
                "aspects/deep_valley.toml", """
                        [travail.visualDeprivation]
                        visualDeprivationDurationSeconds = 17.0
                        visualDeprivationFadeInTicks = 23
                        visualDeprivationFadeOutTicks = 24
                        worldDarkening = 0.52
                        peripheralOpacity = 0.8
                        clearRadius = 0.27
                        edgeSoftness = 0.38
                        distanceVeilStart = 1.5
                        distanceVeilEnd = 4.2
                        pulsePeriodSeconds = 2.5
                        pulseDepth = 0.3
                        distanceVeilEnabled = false
                        pulseAffectsRadius = true
                        refreshBlendTicks = 8
                        clearFadeOutTicks = 9
                        """);
        for (var file : original.entrySet())
            Files.writeString(root.resolve(file.getKey()), file.getValue());
        Path pool = root.resolve("pools/effects.toml");
        String poolText = "# Independent selection pool\n[custom]\nkeep = true\n";
        Files.writeString(pool, poolText);
        ConfigUpgrade.beforeRegistration(root);
        var target = root.resolve("effects.toml");
        var expected = parse("""
                [among_all_things]
                immuneToKill = false
                [sea_salt_erosion]
                slowdownPerLevel = 0.32
                """);
        var actual = ConfigFileIO.read(target);
        for (String key : List.of("among_all_things.immuneToKill", "sea_salt_erosion.slowdownPerLevel"))
            expect(expected.getRaw(key).equals(actual.getRaw(key)), "Migrated " + key);
        for (var file : original.entrySet()) {
            var before = parse(file.getValue());
            var after = ConfigFileIO.read(root.resolve(file.getKey()));
            for (var section : List.of("items.mistletoe", "travail.visualDeprivation",
                    "items.sea_salt_holiday", "effects.amongAllThings")) {
                if (!(before.getRaw(section) instanceof CommentedConfig group)) continue;
                for (String field : group.valueMap().keySet()) {
                    String path = section + "." + field;
                    Object oldValue = before.getRaw(path);
                    if (field.equals("durationSeconds") || field.endsWith("DurationSeconds")) {
                        expect(oldValue.equals(after.getRaw(path)), "Source keeps " + path);
                        continue;
                    }
                    expect(!after.contains(path), "Removed legacy " + path);
                    if (section.equals("items.mistletoe") || section.equals("travail.visualDeprivation")) {
                        String migrated = section.equals("items.mistletoe") ? "mistletoe." + field
                                : "visual_deprivation." + field.replace("visualDeprivationFade", "fade");
                        expect(oldValue.equals(actual.getRaw(migrated)), "Migrated " + migrated);
                    }
                }
            }
        }
        String first = Files.readString(target);
        ConfigUpgrade.beforeRegistration(root);
        expect(first.equals(Files.readString(target)), "Idempotent effect migration");
        expect(poolText.equals(Files.readString(pool)), "Effect pool is independent");
        try (var files = Files.list(root)) {
            var backups = files.filter(f -> f.getFileName().toString().startsWith("before-effect-split-"))
                    .toList();
            expect(backups.size() == 1, "Only one backup after restart");
            for (var file : original.entrySet())
                expect(file.getValue().equals(Files.readString(backups.get(0).resolve(file.getKey()))),
                        "Original bytes preserved for " + file.getKey());
        }
        Files.writeString(target, """
                [among_all_things]
                immuneToKill = false
                [sea_salt_erosion]
                slowdownPerLevel = 0.0
                [solar_flame]
                fireWeaknessMultiplier = 3.75
                """);
        Files.writeString(root.resolve("general.toml"), "[effects.amongAllThings]\nimmuneToKill = true\n");
        Files.writeString(root.resolve("aspects/abyss.toml"), original.get("aspects/abyss.toml"));
        ConfigUpgrade.beforeRegistration(root);
        actual = ConfigFileIO.read(target);
        expect(Boolean.FALSE.equals(actual.get("among_all_things.immuneToKill")), "Explicit false wins");
        expect(Double.valueOf(0).equals(actual.get("sea_salt_erosion.slowdownPerLevel")),
                "Explicit zero wins");
        expect(Double.valueOf(3.75).equals(actual.get("solar_flame.fireWeaknessMultiplier")),
                "Keep new settings");
        Files.writeString(target, "[broken");
        Files.writeString(root.resolve("general.toml"), original.get("general.toml"));
        ConfigUpgrade.beforeRegistration(root);
        expect(Boolean.FALSE.equals(ConfigFileIO.read(target).get("among_all_things.immuneToKill")),
                "Migrate into repaired effects");
        expect(Files.isDirectory(root.resolve("invalid")), "Invalid target archived at config root");
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory(Path.of(args[0]), "config-recovery-");
        effectSplit(root.resolve("effect-split"));
        poolSplit(root.resolve("pool-split"));
        fixedAccessorySlots(root);
        fireSettings(root);
        aspectUpgrade(root.resolve("aspect-upgrade"));
        balanceDefaults(
                root, "items.kagotsurube.insight", 15, 12, "items.kagotsurube.physicalBonus", .10);
        presetMigration(root);
        witnessUpgrade(root);
        ModConfigSpec spec = spec();
        for (String text :
                List.of(
                        "chance = \n",
                        "items = [\"a\", \"b\"\n",
                        "items = [\"a]\n",
                        "chance = hello\n",
                        "chance = 0.07\nchance = 0.1\n")) {
            try {
                parse(text);
                throw new AssertionError("Malformed input accepted");
            } catch (ParsingException expected) {
                checks++;
            }
        }
        expect((double) parse("\ufeffchance = 0.07\n").get("chance") == .07, "UTF8 BOM");
        for (byte[] bytes :
                List.of(
                        "# 概率\nchance = 0.07\n".getBytes(java.nio.charset.Charset.forName("GBK")),
                        "\ufeffchance = 0.07\n".getBytes(StandardCharsets.UTF_16LE))) {
            try {
                ConfigFileIO.parse(bytes);
                throw new AssertionError("Invalid encoding accepted");
            } catch (ParsingException expected) {
                checks++;
            }
        }
        Path file = root.resolve("aspects/test.toml");
        Files.createDirectories(file.getParent());
        byte[] broken = "chance = \n".getBytes(StandardCharsets.UTF_8);
        Files.write(file, broken);
        var recovered = ConfigRecovery.prepare(root, file, spec);
        expect((double) recovered.get("chance") == .07, "default recovery");
        try (var files = Files.walk(root.resolve("invalid"))) {
            var backups = files.filter(p -> p.endsWith("test.toml")).toList();
            expect(backups.size() == 1, "one backup per file");
            expect(
                    Arrays.equals(Files.readAllBytes(backups.get(0)), broken),
                    "backup byte identity");
        }
        long before;
        try (var dirs = Files.list(root.resolve("invalid"))) {
            before = dirs.count();
        }
        ConfigRecovery.prepare(root, file, spec);
        try (var dirs = Files.list(root.resolve("invalid"))) {
            expect(before == dirs.count(), "valid launch no backup");
        }
        var old = parse("chance = 0.2\ncount = 9\n[group]\nenabled = false\n");
        var candidate = parse("chance = \"bad\"\ncount = 8\n[group]\nenabled = false\n");
        var result = ConfigValidation.validate(candidate, spec, old);
        expect(result.rejected(), "invalid value rejected");
        expect((double) candidate.get("chance") == .2, "runtime previous value");
        expect((int) candidate.get("count") == 8, "valid neighbor applied");
        candidate = parse("chance = \"0.08\"\ncount = \"12\"\n[group]\nenabled = false\n");
        result = ConfigValidation.validate(candidate, spec, old);
        expect(!result.rejected(), "numeric strings accepted");
        expect(
                (double) candidate.get("chance") == .08 && (int) candidate.get("count") == 12,
                "numeric types");
        for (String invalid : List.of("2", "-1", "nan", "inf", "\"hello\"")) {
            candidate = parse("chance = " + invalid + "\n");
            result = ConfigValidation.validate(candidate, spec, null);
            expect(
                    result.rejected() && (double) candidate.get("chance") == .07,
                    "no clamping " + invalid);
        }
        candidate = parse("count = \"1.5\"\n");
        expect(
                ConfigValidation.validate(candidate, spec, old).rejected()
                        && (int) candidate.get("count") == 9,
                "fractional integer rejected");
        candidate = parse("group = \"bad\"\n");
        ConfigValidation.validate(candidate, spec, old);
        expect(
                Boolean.FALSE.equals(candidate.get("group.enabled")),
                "invalid section preserves previous");
        Path blocked = root.resolve("blocked");
        Files.createDirectories(blocked);
        Files.writeString(blocked.resolve("invalid"), "not a directory");
        Path bad = blocked.resolve("test.toml");
        Files.write(bad, broken);
        try {
            ConfigRecovery.prepare(blocked, bad, spec);
            throw new AssertionError("Backup failure ignored");
        } catch (java.io.IOException expected) {
            checks++;
        }
        expect(Arrays.equals(broken, Files.readAllBytes(bad)), "backup failure leaves original");
        try {
            ConfigRecovery.checkUnchanged(file, broken);
            throw new AssertionError("Changed file accepted");
        } catch (java.io.IOException expected) {
            checks++;
        }
        Files.write(file, "chance = \"0.09\"\ncount = \"bad\"\n".getBytes(StandardCharsets.UTF_8));
        ConfigRecovery.prepare(root, file, spec);
        expect((double) ConfigFileIO.read(file).get("chance") == .09, "startup conversion saved");
        try (var dirs = Files.list(root.resolve("invalid"))) {
            expect(dirs.count() == before + 1, "multiple issues one archive");
        }
        checkPresetWriteProtection(root);
        System.out.println("CONFIG_RECOVERY_PASS checks=" + checks + " directory=" + root);
    }
}
