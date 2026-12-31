package com.thelongtravail.runtime.pools;

import com.thelongtravail.TheLongTravail;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.*;

// 名单只在重载时解析。非空但无效的白名单不得回退到全部效果。
public final class EffectSelection {
    public static List<MobEffect> select(String name,
            List<? extends String> whitelist, List<? extends String> blacklist) {
        var allowed = resolve(name, whitelist, true);
        var denied = resolve(name, blacklist, false);
        return BuiltInRegistries.MOB_EFFECT.stream()
                .filter(effect -> whitelist.isEmpty() || allowed.contains(effect))
                .filter(effect -> !denied.contains(effect))
                .sorted(Comparator.comparing(e -> BuiltInRegistries.MOB_EFFECT.getKey(e).toString()))
                .toList();
    }

    private static Set<MobEffect> resolve(String name, List<? extends String> entries, boolean allow) {
        Set<MobEffect> effects = new HashSet<>();
        for (String text : new LinkedHashSet<>(entries)) {
            var id = ResourceLocation.tryParse(text);
            if (id != null && (!allow || text.contains(":")) && BuiltInRegistries.MOB_EFFECT.containsKey(id))
                effects.add(BuiltInRegistries.MOB_EFFECT.get(id));
            else TheLongTravail.LOGGER.warn("Unknown {} effect {} ID: {}",
                    name, allow ? "whitelist" : "blacklist", text);
        }
        return effects;
    }

    private EffectSelection() {}
}
