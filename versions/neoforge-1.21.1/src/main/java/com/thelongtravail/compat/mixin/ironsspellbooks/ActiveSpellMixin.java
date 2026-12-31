package com.thelongtravail.compat.mixin.ironsspellbooks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.thelongtravail.boundless.delay.LordsDelayItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.gui.overlays.ActiveSpellOverlay", remap = false)
public abstract class ActiveSpellMixin {
    // 3.x 分别检查主副手，需从当前检查的物品栈读取模式。
    @ModifyExpressionValue(method = "render", require = 0,
            at = @At(value = "INVOKE",
                    target = "Lio/redspace/ironsspellbooks/gui/overlays/ActiveSpellOverlay;"
                            + "hasRightClickCasting(Lnet/minecraft/world/item/Item;)Z"))
    private boolean travail$scrollStaff(boolean matches, @Local(ordinal = 0) ItemStack stack) {
        return matches || LordsDelayItem.castsScrolls(stack);
    }
}
