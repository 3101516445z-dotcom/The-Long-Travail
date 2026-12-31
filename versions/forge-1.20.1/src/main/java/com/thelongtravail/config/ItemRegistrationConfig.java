package com.thelongtravail.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.*;

// 注册策略在启动时固定，游戏运行期间不重新加载。
public final class ItemRegistrationConfig {
    public static final Map<String, List<String>> GROUPS;

    static {
        var groups = new LinkedHashMap<String, List<String>>();
        groups.put(
                "flourishing",
                List.of(
                        "spring_corner",
                        "affection",
                        "mistletoe",
                        "everlasting_flower",
                        "immortal_bud",
                        "from_the_new_world",
                        "moon_toad_pastry"));
        groups.put(
                "abyss",
                List.of(
                        "eki",
                        "tokaido",
                        "perfect_fluid",
                        "midnight_lafite",
                        "liquefied_abundance",
                        "sea_in_a_bottle",
                        "sea_salt_holiday"));
        groups.put(
                "far_reach",
                List.of(
                        "golden_age",
                        "icarus",
                        "don_quixote",
                        "tower_of_babel",
                        "sun_chaser",
                        "prime_mover",
                        "horizon_theory"));
        groups.put(
                "deep_valley",
                List.of(
                        "azrael",
                        "sword_and_lantern",
                        "phosphophyllite",
                        "underground_velvet",
                        "treasure_beneath_the_canopy",
                        "high_frequency_tremor",
                        "last_affairs"));
        groups.put(
                "underworld",
                List.of(
                        "a_thousand_years_later",
                        "book_of_the_dead",
                        "demon_king_of_the_sixth_heaven",
                        "myriad_souls_banner",
                        "kagotsurube",
                        "wuchang",
                        "living_flesh"));
        groups.put(
                "boundless",
                List.of(
                        "free_and_easy_wandering",
                        "star_voice",
                        "little_prince",
                        "lorentz_fantasy",
                        "lords_delay",
                        "ancient_strange_tales",
                        "holy_fool"));
        GROUPS = Collections.unmodifiableMap(groups);
    }

    private static final class Startup {
        private static final Set<String> DISABLED =
                read(FMLPaths.CONFIGDIR.get().resolve("the_long_travail/item-registration.toml"));
    }

    public static boolean enabled(String id) {
        return !Startup.DISABLED.contains(id);
    }

    public static boolean anyDisabled() {
        return !Startup.DISABLED.isEmpty();
    }

    public static boolean disabled(ResourceLocation id) {
        return id != null
                && id.getNamespace().equals("the_long_travail")
                && Startup.DISABLED.contains(id.getPath());
    }

    // 客户端与服务端沿用现有通道协商，比较启动时的注册集合。
    public static String signature() {
        long bits = 0;
        int index = 0;
        for (var group : GROUPS.values())
            for (String id : group) {
                if (!enabled(id)) bits |= 1L << index;
                index++;
            }
        return Long.toHexString(bits);
    }

    public static Set<String> read(Path file) {
        return ItemSwitchFile.REGISTRATION.read(file);
    }

    private ItemRegistrationConfig() {}
}
