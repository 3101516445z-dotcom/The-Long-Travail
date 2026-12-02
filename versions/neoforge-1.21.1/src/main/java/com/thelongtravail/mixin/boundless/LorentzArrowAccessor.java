package com.thelongtravail.mixin.boundless;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractArrow.class)
public interface LorentzArrowAccessor {
    @org.spongepowered.asm.mixin.gen.Invoker("setPierceLevel")
    void travail$setPierceLevel(byte level);

    @Accessor("inGround")
    boolean travail$inGround();
}
