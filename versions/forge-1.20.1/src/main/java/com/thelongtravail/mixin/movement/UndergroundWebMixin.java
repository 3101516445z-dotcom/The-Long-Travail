package com.thelongtravail.mixin.movement;

import com.thelongtravail.valley.UndergroundWitness;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WebBlock.class)
public abstract class UndergroundWebMixin {
    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void travail$passWeb(
            BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (entity instanceof Player player && UndergroundWitness.active(player)) ci.cancel();
    }
}
