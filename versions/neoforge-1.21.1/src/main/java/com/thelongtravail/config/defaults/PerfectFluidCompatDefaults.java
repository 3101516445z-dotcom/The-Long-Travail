package com.thelongtravail.config.defaults;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.thelongtravail.compat.CompatPresets;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.config.storage.ManagedConfig;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import java.util.function.Predicate;

public final class PerfectFluidCompatDefaults {
    private static ManagedConfig loaded;

    public static void loaded(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() instanceof ManagedConfig config
                && config.definition() == TravailConfig.SPECS.get("aspects/abyss.toml"))
            loaded = config;
    }

    public static void starting(ServerStartingEvent event) {
        if (loaded == null) return;
        loaded.update(
                config ->
                        apply(
                                config,
                                ModList.get()::isLoaded,
                                id ->
                                        BuiltInRegistries.ITEM.containsKey(
                                                ResourceLocation.parse(id))));
    }

    public static boolean apply(
            CommentedConfig config, Predicate<String> modPresent, Predicate<String> itemPresent) {
        boolean changed = false;
        for (var rule : CompatPresets.fluid()) {
            changed |= WeightedPresetEntries.apply(
                    config,
                    "items.perfect_fluid.itemBlacklist",
                    rule.items(),
                    "presets.perfect_fluid." + rule.flag(),
                    modPresent.test(rule.mod()) && rule.items().stream().allMatch(itemPresent),
                    id -> true);
        }
        return changed;
    }

    private PerfectFluidCompatDefaults() {}
}
