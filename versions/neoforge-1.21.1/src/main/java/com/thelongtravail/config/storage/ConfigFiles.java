package com.thelongtravail.config.storage;

import com.thelongtravail.migration.config.ConfigUpgrade;

import com.thelongtravail.config.DeepValleyItemsConfig;
import com.thelongtravail.config.TravailClientConfig;
import com.thelongtravail.config.TravailConfig;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigFiles {
    private static final String DIRECTORY = "the_long_travail";

    private static final java.util.Map<String, ManagedConfig> FILES = new java.util.TreeMap<>();

    public static java.util.Map<String, ManagedConfig> registered() {
        return java.util.Collections.unmodifiableMap(FILES);
    }

    private static ManagedConfig manage(ModConfigSpec spec, String file, Path directory)
            throws IOException {
        var config = new ManagedConfig(spec, file, directory);
        FILES.put(file, config);
        return config;
    }

    public static void register(net.neoforged.fml.ModContainer container) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.server.ServerStartingEvent event) ->
                        DeepValleyItemsConfig.checkTremorBlacklist());
        Path configDirectory = FMLPaths.CONFIGDIR.get();
        try {
            ConfigUpgrade.witnessRewards(configDirectory.resolve(DIRECTORY).resolve("aspects"));
            writeGuides(configDirectory.resolve(DIRECTORY));
            for (var entry : TravailConfig.SPECS.entrySet()) {
                container.registerConfig(
                        net.neoforged.fml.config.ModConfig.Type.COMMON,
                        manage(
                                entry.getValue(),
                                entry.getKey(),
                                configDirectory.resolve(DIRECTORY)),
                        DIRECTORY + "/" + entry.getKey());
            }
            if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
                container.registerConfig(
                        net.neoforged.fml.config.ModConfig.Type.CLIENT,
                        manage(
                                TravailClientConfig.SPEC,
                                "client.toml",
                                configDirectory.resolve(DIRECTORY)),
                        DIRECTORY + "/client.toml");
            }
        } catch (IOException | RuntimeException failure) {
            throw new IllegalStateException(
                    "苦旅配置读取失败。请检查 config/the_long_travail 和日志，修复后重启。", failure);
        }
    }

    public static void writeGuides(Path directory) throws IOException {
        Files.createDirectories(directory);
        writeGuide(directory.resolve("配置说明.txt"), ConfigFilesDescription.GUIDE);
        writeGuide(directory.resolve("Configuration Guide.txt"), ConfigFilesDescription.GUIDE_EN);
    }

    private static void writeGuide(Path path, String text) throws IOException {
        if (!Files.exists(path)
                || !Files.readString(path, java.nio.charset.StandardCharsets.UTF_8).equals(text))
            Files.writeString(path, text, java.nio.charset.StandardCharsets.UTF_8);
    }

    public static boolean isCommonSpec(Object spec) {
        return TravailConfig.SPECS.containsValue(spec);
    }

    private ConfigFiles() {}
}
