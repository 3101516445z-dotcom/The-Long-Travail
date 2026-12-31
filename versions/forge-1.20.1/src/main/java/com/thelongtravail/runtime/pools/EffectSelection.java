package com.thelongtravail.runtime.pools;

import com.thelongtravail.TheLongTravail;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

// 名单只在重载时解析。非空但无效的白名单不得回退到全部效果。
public final class EffectSelection {
    public static List<MobEffect> select(String name,
            List<? extends String> whitelist, List<? extends String> blacklist) {
        var allowed = resolve(name, whitelist, true);
        var denied = resolve(name, blacklist, false);
        return ForgeRegistries.MOB_EFFECTS.getValues().stream()
                .filter(effect -> whitelist.isEmpty() || allowed.contains(effect))
                .filter(effect -> !denied.contains(effect))
                .sorted(Comparator.comparing(e -> ForgeRegistries.MOB_EFFECTS.getKey(e).toString()))
                .toList();
    }

    private static Set<MobEffect> resolve(String name, List<? extends String> entries, boolean allow) {
        Set<MobEffect> effects = new HashSet<>();
        for (String text : new LinkedHashSet<>(entries)) {
            var id = ResourceLocation.tryParse(text);
            if (id != null && (!allow || text.contains(":")) && ForgeRegistries.MOB_EFFECTS.containsKey(id))
                effects.add(ForgeRegistries.MOB_EFFECTS.getValue(id));
            else TheLongTravail.LOGGER.warn("Unknown {} effect {} ID: {}",
                    name, allow ? "whitelist" : "blacklist", text);
        }
        return effects;
    }

    private EffectSelection() {}
}
