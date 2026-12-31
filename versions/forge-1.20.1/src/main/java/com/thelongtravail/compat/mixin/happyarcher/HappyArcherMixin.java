package com.thelongtravail.compat.mixin.happyarcher;

import com.thelongtravail.boundless.LorentzFantasy;
import com.thelongtravail.farreach.PrimeMover;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// HappyArcher 自行造成伤害并取消命中事件。仅让苦旅标记的箭继续走原有的箭矢命中流程。
@Pseudo
@Mixin(targets = "endbayunzi.happy_archer.HappyArcher$ModEvents", remap = false)
public abstract class HappyArcherMixin {
    @Inject(method = "onProjectileImpactEvent(Lnet/minecraftforge/event/entity/ProjectileImpactEvent;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void travail$arrow(ProjectileImpactEvent event, CallbackInfo ci) {
        if (event.getProjectile() instanceof AbstractArrow arrow
                && (PrimeMover.marked(arrow) || LorentzFantasy.marked(arrow))) ci.cancel();
    }
}
