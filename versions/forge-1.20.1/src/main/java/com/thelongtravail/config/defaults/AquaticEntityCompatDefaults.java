package com.thelongtravail.config.defaults;

import com.thelongtravail.compat.CompatPresets;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.config.PoolFiles;
import com.thelongtravail.config.storage.ConfigFilesDescription;
import com.thelongtravail.config.storage.ManagedConfig;

import com.electronwill.nightconfig.core.CommentedConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.function.Predicate;

public final class AquaticEntityCompatDefaults {
    public static final String POOL = "aquatic.entityTypes";

    private record Preset(String mod, String name, List<String> entities) {
        String marker() {
            return "presets.witness." + mod + ".aquaticEntityTypesAdded";
        }
    }

    private static final List<Preset> PRESETS = CompatPresets.aquaticEntities(Preset::new);
    private static ManagedConfig loaded;

    public static void define(ForgeConfigSpec.Builder builder) {
        for (Preset preset : PRESETS)
            builder.comment(
                            ConfigFilesDescription.presetMarker(
                                    preset.name(), "水生生物", "aquatic entity type"))
                    .define(preset.marker(), false);
    }

    public static void loaded(ModConfigEvent.Loading event) {
        if (event.getConfig() instanceof ManagedConfig config
                && config.getSpec() == TravailConfig.SPECS.get(PoolFiles.REWARDS))
            loaded = config;
    }

    public static void starting(ServerStartingEvent event) {
        if (loaded == null) return;
        loaded.update(
                config ->
                        apply(
                                config.get("abyss"),
                                ModList.get()::isLoaded,
                                id ->
                                        ForgeRegistries.ENTITY_TYPES.containsKey(
                                                new ResourceLocation(id))));
    }

    public static boolean apply(
            CommentedConfig config, Predicate<String> modPresent, Predicate<String> entityPresent) {
        boolean changed = false;
        for (Preset preset : PRESETS) {
            if (!modPresent.test(preset.mod()) || Boolean.TRUE.equals(config.get(preset.marker())))
                continue;
            List<String> entities = preset.entities().stream().filter(entityPresent).toList();
            changed =
                    ConfigDefaultEdits.appendOnce(
                                    config,
                                    POOL,
                                    preset.marker(),
                                    entities,
                                    () -> !entities.isEmpty())
                            || changed;
        }
        return changed;
    }

    private AquaticEntityCompatDefaults() {}
}
