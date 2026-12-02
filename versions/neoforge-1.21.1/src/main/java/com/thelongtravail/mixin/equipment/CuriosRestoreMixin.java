package com.thelongtravail.mixin.equipment;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thelongtravail.equipment.AccessoryRestore;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

@Mixin(
        targets =
                "top.theillusivec4.curios.common.capability.CurioInventory",
        remap = false)
public abstract class CuriosRestoreMixin {
    @org.spongepowered.asm.mixin.Shadow(remap = false)
    net.minecraft.nbt.CompoundTag deserialized;

    @WrapMethod(method = "init", remap = false)
    private void travail$restore(ICuriosItemHandler handler, Operation<Void> original) {
        if (deserialized == null) {
            original.call(handler);
            return;
        }
        try (var scope = new AccessoryRestore(handler.getWearer(), deserialized)) {
            original.call(handler);
        }
    }
}
