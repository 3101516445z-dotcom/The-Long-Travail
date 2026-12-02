package com.thelongtravail.config.defaults;

import net.minecraft.core.registries.BuiltInRegistries;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.config.storage.ConfigFilesDescription;
import com.thelongtravail.config.storage.ManagedConfig;

import com.electronwill.nightconfig.core.CommentedConfig;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.config.ModConfigEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;

public final class GoldenAgeCompatDefaults {
    enum Pool {
        FOOD("foodBlacklist", "foodBlacklistAdded"),
        ENCHANTMENT("enchantmentBlacklist", "enchantmentBlacklistAdded");

        private final String key;
        private final String marker;

        Pool(String key, String marker) {
            this.key = key;
            this.marker = marker;
        }

        String path() {
            return "items.golden_age." + key;
        }

        String marker(String mod) {
            return "presets.golden_age." + mod + "." + marker;
        }
    }

    private record Preset(String mod, String name, Pool pool, List<String> entries) {}

    private static final List<Preset> PRESETS =
            com.thelongtravail.compat.CompatPresets.goldenAge(
                    Preset::new, Pool.FOOD, Pool.ENCHANTMENT);
    private static ManagedConfig loaded;

    public static void define(ModConfigSpec.Builder builder) {
        for (Preset preset : PRESETS)
            builder.comment(
                            ConfigFilesDescription.presetMarker(
                                    preset.name(),
                                    preset.pool() == Pool.FOOD ? "食物黑名单" : "附魔黑名单",
                                    preset.pool() == Pool.FOOD
                                            ? "food blacklist"
                                            : "enchantment blacklist"))
                    .define(preset.pool().marker(preset.mod()), false);
    }

    public static void loaded(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() instanceof ManagedConfig config
                && config.definition() == TravailConfig.SPECS.get("aspects/far_reach.toml"))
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
                                                ResourceLocation.parse(id)),
                                id ->
                                        event.getServer()
                                                .registryAccess()
                                                .registryOrThrow(
                                                        net.minecraft.core.registries.Registries
                                                                .ENCHANTMENT)
                                                .containsKey(ResourceLocation.parse(id))));
    }

    public static boolean apply(
            CommentedConfig config,
            Predicate<String> modPresent,
            Predicate<String> itemPresent,
            Predicate<String> enchantmentPresent) {
        boolean changed = false;
        for (Preset preset : PRESETS)
            changed =
                    add(
                                    config,
                                    preset.pool(),
                                    preset.mod(),
                                    preset.entries(),
                                    modPresent.test(preset.mod()),
                                    preset.pool() == Pool.FOOD ? itemPresent : enchantmentPresent)
                            || changed;
        return changed;
    }

    static boolean add(
            CommentedConfig config,
            Pool pool,
            String mod,
            List<String> preset,
            boolean present,
            Predicate<String> exists) {
        String marker = pool.marker(mod);
        if (!present
                || Boolean.TRUE.equals(config.get(marker))
                || preset.stream().noneMatch(exists)) return false;
        List<String> entries = new ArrayList<>(config.<List<String>>get(pool.path()));
        var configured = new HashSet<>(entries);
        for (String id : preset) if (exists.test(id) && configured.add(id)) entries.add(id);
        config.set(pool.path(), entries);
        config.set(marker, true);
        return true;
    }

    private GoldenAgeCompatDefaults() {}
}
