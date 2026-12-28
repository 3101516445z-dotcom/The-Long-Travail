package com.thelongtravail.config.defaults;

import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.config.PoolFiles;
import com.thelongtravail.config.storage.ConfigFilesDescription;
import com.thelongtravail.config.storage.ManagedConfig;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.journey.RequirementPools;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.fml.event.config.ModConfigEvent;

import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;

public final class BiomeCompatDefaults {
    public static final String POOL = "biomes";
    public static final String TERRALITH_MARKER = "presets.exploration.terralithBiomesAdded";
    public static final String INCENDIUM_MARKER = "presets.exploration.incendiumBiomesAdded";
    public static final String ALEXS_CAVES_MARKER = "presets.exploration.alexsCavesBiomesAdded";

    private record Preset(
            String namespace,
            String name,
            String marker,
            java.util.function.Function<TravailAspect, List<String>> biomes) {}

    private static final List<Preset> PRESETS =
            com.thelongtravail.compat.CompatPresets.biomes(Preset::new);
    private static ManagedConfig loaded;

    public static void define(ModConfigSpec.Builder builder, TravailAspect aspect) {
        for (Preset preset : PRESETS) {
            if (preset.biomes().apply(aspect).isEmpty()) continue;
            builder.comment(ConfigFilesDescription.presetMarker(preset.name(), "群系", "biome"))
                    .define(preset.marker(), false);
        }
    }

    public static void loaded(ModConfigEvent.Loading event) {
        if (!(event.getConfig().getSpec() instanceof ManagedConfig config)) return;
        if (config.definition() == TravailConfig.SPECS.get(PoolFiles.EXPLORATION)) loaded = config;
    }

    public static void starting(ServerStartingEvent event) {
        if (loaded == null) return;
        var biomes = event.getServer().registryAccess().registryOrThrow(Registries.BIOME);
        var namespaces = new HashSet<String>();
        biomes.keySet().forEach(id -> namespaces.add(id.getNamespace()));
        Predicate<String> exists = id -> biomes.containsKey(ResourceLocation.parse(id));
        loaded.update(
                config -> {
                    boolean changed = false;
                    for (var aspect : TravailAspect.values()) {
                        CommentedConfig section = config.get(aspect.id());
                        for (var preset : PRESETS) {
                            if (!namespaces.contains(preset.namespace())) continue;
                            var entries = preset.biomes().apply(aspect);
                            if (entries.isEmpty()) continue;
                            changed |= apply(section, entries, preset.marker(), true, exists);
                        }
                    }
                    return changed;
                });
        RequirementPools.invalidate();
    }

    public static boolean apply(
            CommentedConfig config,
            List<String> preset,
            String marker,
            boolean present,
            Predicate<String> exists) {
        return ExplorationPresetEntries.apply(
                config, POOL, preset, marker, "biome", present, exists);
    }

    private BiomeCompatDefaults() {}
}
