package com.thelongtravail.compat.mixin.ironsspellbooks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.thelongtravail.boundless.delay.LordsDelayItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.gui.overlays.ManaBarOverlay", remap = false)
public abstract class ManaBarMixin {
    // 只扩展情境显示的手持判定，保留原有显示设置与法力判断。
    @ModifyReturnValue(method = "lambda$shouldShowManaBar$0", at = @At("RETURN"), require = 0)
    private static boolean travail$scrollStaff(boolean matches, ItemStack stack) {
        return matches || LordsDelayItem.castsScrolls(stack);
    }
}
