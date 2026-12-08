package com.thelongtravail.config.defaults;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.thelongtravail.compat.CompatPresets;
import java.util.List;

public final class AquaticEntityCompatDefaultsTest {
    public static void main(String[] args) {
        var preset =
                new AquaticEntityCompatDefaults.Preset(
                        "test_aquatic",
                        "Test aquatic",
                        List.of(
                                "test_aquatic:first",
                                "test_aquatic:second",
                                "test_aquatic:missing"));
        var original = List.of("minecraft:cod", "test_aquatic:first");
        var config = CommentedConfig.inMemory();
        config.set(AquaticEntityCompatDefaults.POOL, original);
        var production = CompatPresets.aquaticEntities(AquaticEntityCompatDefaults.Preset::new);
        expect(
                production.stream()
                        .map(AquaticEntityCompatDefaults.Preset::mod)
                        .toList()
                        .equals(List.of("cataclysm", "aquamirae")),
                "Production presets include Cataclysm and Aquamirae");
        expect(
                production.stream()
                        .map(entry -> entry.entities().size())
                        .toList()
                        .equals(List.of(17, 7)),
                "Expected number of approved entities per mod");
        for (var entry : production) {
            expect(
                    entry.entities().stream().distinct().count() == entry.entities().size()
                            && entry.entities().stream()
                                    .allMatch(id -> id.startsWith(entry.mod() + ":")),
                    "Distinct registered namespace candidates for " + entry.mod());
        }
        expect(
                !AquaticEntityCompatDefaults.apply(
                        config, List.of(preset), mod -> false, id -> true),
                "Absent mods are skipped");
        expect(
                !AquaticEntityCompatDefaults.apply(
                        config, List.of(preset), mod -> true, id -> false),
                "No registered candidates leaves the preset pending");
        expect(!config.contains(preset.marker()), "Skipped presets leave no marker");
        expect(
                AquaticEntityCompatDefaults.apply(
                        config, List.of(preset), mod -> true, id -> !id.endsWith(":missing")),
                "Loaded mod with registered entities applies once");
        expect(
                List.of("minecraft:cod", "test_aquatic:first", "test_aquatic:second")
                        .equals(config.get(AquaticEntityCompatDefaults.POOL)),
                "Existing order, duplicate filtering and registry checks");
        expect(Boolean.TRUE.equals(config.get(preset.marker())), "Processed marker is written");
        config.set(AquaticEntityCompatDefaults.POOL, original);
        expect(
                !AquaticEntityCompatDefaults.apply(config, List.of(preset), mod -> true, id -> true)
                        && original.equals(config.get(AquaticEntityCompatDefaults.POOL)),
                "Manual removals stay removed on later startup");
        System.out.println("Aquatic entity preset checks passed");
    }

    private static void expect(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }

    private AquaticEntityCompatDefaultsTest() {}
}
