package com.thelongtravail.mixin.interaction;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.thelongtravail.farreach.goldenage.GoldenAgeActions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = CommonHooks.class, remap = false)
public abstract class GoldenAgeInteractionMixin {
    @WrapMethod(method = "onRightClickBlock", remap = false)
    private static PlayerInteractEvent.RightClickBlock travail$dig(
            Player player,
            InteractionHand hand,
            BlockPos pos,
            BlockHitResult hit,
            Operation<PlayerInteractEvent.RightClickBlock> original) {
        var event = original.call(player, hand, pos, hit);
        GoldenAgeActions.dig(event);
        com.thelongtravail.valley.tremor.HighFrequencyTremorActions.use(event);
        return event;
    }
}
