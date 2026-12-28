package com.thelongtravail.config.defaults;

import com.thelongtravail.compat.CompatPresets;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.config.PoolFiles;
import com.thelongtravail.config.storage.ConfigFilesDescription;
import com.thelongtravail.config.storage.ManagedConfig;

import com.electronwill.nightconfig.core.CommentedConfig;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.config.ModConfigEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class AquaticEntityCompatDefaults {
    public static final String POOL = "aquatic.entityTypes";

    record Preset(String mod, String name, List<String> entities) {
        String marker() {
            return "presets.witness." + mod + ".aquaticEntityTypesAdded";
        }
    }

    private static final List<Preset> PRESETS = CompatPresets.aquaticEntities(Preset::new);
    private static ManagedConfig loaded;

    public static void define(ModConfigSpec.Builder builder) {
        for (Preset preset : PRESETS)
            builder.comment(
                            ConfigFilesDescription.presetMarker(
                                    preset.name(), "水生生物", "aquatic entity type"))
                    .define(preset.marker(), false);
    }

    public static void loaded(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() instanceof ManagedConfig config
                && config.definition() == TravailConfig.SPECS.get(PoolFiles.REWARDS))
            loaded = config;
    }

    public static void starting(ServerStartingEvent event) {
        if (loaded == null || PRESETS.isEmpty()) return;
        loaded.update(
                config ->
                        apply(
                                config.get("abyss"),
                                PRESETS,
                                ModList.get()::isLoaded,
                                id ->
                                        BuiltInRegistries.ENTITY_TYPE.containsKey(
                                                ResourceLocation.parse(id))));
    }

    static boolean apply(
            CommentedConfig config,
            List<Preset> presets,
            Predicate<String> modPresent,
            Predicate<String> entityPresent) {
        boolean changed = false;
        for (Preset preset : presets) {
            if (!modPresent.test(preset.mod()) || Boolean.TRUE.equals(config.get(preset.marker())))
                continue;
            List<String> entities = preset.entities().stream().filter(entityPresent).toList();
            if (entities.isEmpty()) continue;
            List<String> entries = new ArrayList<>(config.<List<String>>get(POOL));
            for (String entity : entities) {
                if (!entries.contains(entity)) entries.add(entity);
            }
            config.set(POOL, entries);
            config.set(preset.marker(), true);
            changed = true;
        }
        return changed;
    }

    private AquaticEntityCompatDefaults() {}
}
