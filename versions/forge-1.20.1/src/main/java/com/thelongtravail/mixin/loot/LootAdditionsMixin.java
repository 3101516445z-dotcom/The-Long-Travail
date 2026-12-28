package com.thelongtravail.mixin.loot;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.thelongtravail.loot.LootAdditions;
import com.thelongtravail.loot.SingleRollLootInjector;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(SimpleJsonResourceReloadListener.class)
public abstract class LootAdditionsMixin {
    @Inject(method = "scanDirectory", at = @At("RETURN"))
    private static void travail$applyLootRules(ResourceManager manager, String directory, Gson gson,
            Map<ResourceLocation, JsonElement> resources, CallbackInfo ci) {
        if ("recipes".equals(directory)) {
            com.thelongtravail.registry.RecipeFallbacks.apply(resources);
            return;
        }
        if (!"loot_tables".equals(directory)) return;
        LootAdditions.apply(resources);
        SingleRollLootInjector.apply(resources);
    }
}
