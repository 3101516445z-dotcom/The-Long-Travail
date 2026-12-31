package com.thelongtravail.compat.dummmmmmy;

import net.minecraft.resources.ResourceLocation;

public final class DummySoulRules {
    private static final String MOD_ID = "dummmmmmy";

    public static boolean loaded() {
        return net.minecraftforge.fml.ModList.get().isLoaded(MOD_ID);
    }

    public static boolean excludesSoulCapture(ResourceLocation entityType) {
        return entityType != null && entityType.getNamespace().equals(MOD_ID);
    }

    private DummySoulRules() {}
}
