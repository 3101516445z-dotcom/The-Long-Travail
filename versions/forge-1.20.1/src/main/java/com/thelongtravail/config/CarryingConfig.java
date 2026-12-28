package com.thelongtravail.config;

import com.thelongtravail.config.storage.ConfigFilesDescription;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.*;

public final class CarryingConfig {
    public static final Map<String, ForgeConfigSpec.BooleanValue> AREAS = new LinkedHashMap<>();

    public static void define(ForgeConfigSpec.Builder b) {
        for (String area :
                List.of(
                        "inventory",
                        "offhand",
                        "armor",
                        "enderChest",
                        "curios",
                        "externalInventoryTick")) {
            AREAS.put(
                    area,
                    b.comment(ConfigFilesDescription.carrying(area))
                            .define("carrying." + area, true));
        }
    }

    public static boolean enabled(String area) {
        var value = AREAS.get(area);
        if (value == null) throw new IllegalArgumentException("Unknown carrying area: " + area);
        return value.get();
    }

    private CarryingConfig() {}
}
