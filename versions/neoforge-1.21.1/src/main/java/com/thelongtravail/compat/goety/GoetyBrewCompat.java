package com.thelongtravail.compat.goety;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.function.Consumer;

// 仅解析物品 ID 和精酿数据，不加载可选模组的类。
public final class GoetyBrewCompat {
    public static boolean loaded() {
        return net.neoforged.fml.ModList.get().isLoaded("goety");
    }

    public static boolean isBrew(ResourceLocation item) {
        return item != null && item.getNamespace().equals("goety")
                && switch (item.getPath()) {
                    case "brew", "splash_brew", "lingering_brew" -> true;
                    default -> false;
                };
    }

    public static void collect(CompoundTag custom, Consumer<MobEffectInstance> potion,
                               Consumer<String> brew) {
        if (custom == null) return;
        // 与 Goety 的 ModPotionUtil 一致，旧精酿可能仍将普通效果保存在自定义数据中。
        var legacy = custom.getList("CustomPotionEffects", Tag.TAG_COMPOUND);
        for (int i = 0; i < legacy.size(); i++) {
            var effect = MobEffectInstance.load(legacy.getCompound(i));
            if (effect != null) potion.accept(effect);
        }
        var effects = custom.getList("CustomBrewEffects", Tag.TAG_COMPOUND);
        for (int i = 0; i < effects.size(); i++) {
            String id = effects.getCompound(i).getString("BrewId");
            if (!id.isBlank()) brew.accept("brew/" + id);
        }
    }

    // 精酿的 BrewId 本身就是翻译键。
    public static String descriptionId(String id) {
        return id.startsWith("brew/") ? id.substring(5) : null;
    }

    private GoetyBrewCompat() {}
}
