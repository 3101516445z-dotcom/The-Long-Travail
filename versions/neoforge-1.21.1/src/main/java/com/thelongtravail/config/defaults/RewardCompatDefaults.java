package com.thelongtravail.config.defaults;

import net.minecraft.core.registries.BuiltInRegistries;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.config.storage.ConfigFilesDescription;
import com.thelongtravail.config.storage.ManagedConfig;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.fml.event.config.ModConfigEvent;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class RewardCompatDefaults {
    public static final String FISH_POOL = "travail.witness.fishing.fishingSpecialItems";
    public static final String PHANTOM_POOL = "travail.witness.phantom.phantomDrops";

    record Preset(
            String namespace, String name, List<String> fishingItems, List<String> phantomDrops) {
        List<String> entries(TravailAspect aspect) {
            return switch (aspect) {
                case ABYSS -> fishingItems;
                case BOUNDLESS -> phantomDrops;
                default -> List.of();
            };
        }
    }

    record Pool(TravailAspect aspect, String path, String marker) {}

    static final Pool FISHING = new Pool(TravailAspect.ABYSS, FISH_POOL, "fishingItemsAdded");
    static final Pool PHANTOM =
            new Pool(TravailAspect.BOUNDLESS, PHANTOM_POOL, "phantomDropsAdded");

    static final Pool AQUATIC =
            new Pool(TravailAspect.ABYSS, "travail.witness.aquatic.rewards", "aquaticRewardsAdded");
    private static final List<Pool> POOLS = List.of(FISHING, AQUATIC, PHANTOM);
    private static final List<Preset> PRESETS =
            com.thelongtravail.compat.CompatPresets.rewards(Preset::new);
    private static final Map<TravailAspect, ManagedConfig> LOADED =
            new EnumMap<>(TravailAspect.class);

    private static String marker(Pool pool, Preset preset) {
        return "presets.witness." + preset.namespace() + "." + pool.marker();
    }

    public static void define(ModConfigSpec.Builder builder, TravailAspect aspect) {
        for (Pool pool : POOLS) {
            if (pool.aspect() != aspect) continue;
            for (Preset preset : PRESETS) {
                if (preset.entries(aspect).isEmpty()) continue;
                builder.comment(
                                ConfigFilesDescription.presetMarker(
                                        preset.name(),
                                        pool == AQUATIC
                                                ? "水生击杀奖励"
                                                : pool == FISHING ? "钓鱼物品" : "幻翼掉落物",
                                        pool == AQUATIC
                                                ? "aquatic kill reward"
                                                : pool == FISHING
                                                        ? "fishing item"
                                                        : "phantom drop"))
                        .define(marker(pool, preset), false);
            }
        }
    }

    public static void loaded(ModConfigEvent.Loading event) {
        if (!(event.getConfig().getSpec() instanceof ManagedConfig config)) return;
        for (Pool pool : POOLS) {
            if (config.definition()
                    == TravailConfig.SPECS.get("aspects/" + pool.aspect().id() + ".toml"))
                LOADED.put(pool.aspect(), config);
        }
    }

    public static void starting(ServerStartingEvent event) {
        var namespaces = new HashSet<String>();
        BuiltInRegistries.ITEM.keySet().forEach(id -> namespaces.add(id.getNamespace()));
        var presets =
                PRESETS.stream().filter(preset -> namespaces.contains(preset.namespace())).toList();
        if (presets.isEmpty()) return;
        Predicate<String> exists =
                id -> BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id));
        for (Pool pool : POOLS) {
            ManagedConfig file = LOADED.get(pool.aspect());
            if (file == null) continue;
            file.update(
                    config -> {
                        boolean changed = false;
                        for (Preset preset : presets)
                            changed = apply(config, pool, preset, true, exists) || changed;
                        return changed;
                    });
        }
    }

    static boolean apply(
            CommentedConfig config,
            Pool pool,
            Preset preset,
            boolean present,
            Predicate<String> exists) {
        return apply(
                config,
                pool.path(),
                preset.entries(pool.aspect()),
                marker(pool, preset),
                present,
                exists);
    }

    public static boolean apply(
            CommentedConfig config,
            String pool,
            List<String> preset,
            String marker,
            boolean present,
            Predicate<String> exists) {
        return WeightedPresetEntries.apply(config, pool, preset, marker, present, exists);
    }

    private RewardCompatDefaults() {}
}
