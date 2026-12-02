package com.thelongtravail.mixin.underworld;

import com.thelongtravail.underworld.UnderworldLedger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class UnderworldStackMixin {
    @Inject(method = "parse", at = @At("RETURN"))
    private static void travail$restore(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.nbt.Tag data, CallbackInfoReturnable<java.util.Optional<ItemStack>> cir) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && server.isSameThread() && server.overworld() != null)
            cir.getReturnValue().ifPresent(stack -> UnderworldLedger.get(server).reconcile(stack));
    }
}
