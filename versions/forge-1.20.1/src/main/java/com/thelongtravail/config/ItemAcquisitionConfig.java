package com.thelongtravail.config;

import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;

// 只在苦旅提供物品的入口检查，已有物品及外部来源不受影响。
public final class ItemAcquisitionConfig {
    private static final Set<String> DISABLED =
            ItemSwitchFile.ACQUISITION.read(
                    FMLPaths.CONFIGDIR.get().resolve("the_long_travail/item-acquisition.toml"));

    public static boolean enabled(String id) {
        return ItemRegistrationConfig.enabled(id) && !DISABLED.contains(id);
    }

    public static boolean disabled(ResourceLocation id) {
        return id != null && id.getNamespace().equals("the_long_travail") && !enabled(id.getPath());
    }

    private ItemAcquisitionConfig() {}
}
