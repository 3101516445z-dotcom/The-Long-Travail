package com.thelongtravail.compat.goety;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Consumer;

// 仅解析物品 ID 和精酿数据，不加载可选模组的类。
public final class GoetyBrewCompat {
    public static boolean loaded() {
        return net.minecraftforge.fml.ModList.get().isLoaded("goety");
    }

    public static boolean isBrew(ResourceLocation item) {
        return item != null && item.getNamespace().equals("goety")
                && switch (item.getPath()) {
                    case "brew", "splash_brew", "lingering_brew" -> true;
                    default -> false;
                };
    }

    public static void collect(CompoundTag custom, Consumer<String> brew) {
        if (custom == null) return;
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
