package com.thelongtravail.mixin.abyss;

import com.thelongtravail.abyss.holiday.SeaSaltHoliday;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LiquidBlock.class)
public abstract class HolidayWaterMixin {
    @Unique
    private static final VoxelShape[] travail$surfaces = java.util.stream.IntStream.rangeClosed(0, 8)
            .mapToObj(i -> Shapes.box(0, 0, 0, 1, i / 9.0F, 1)).toArray(VoxelShape[]::new);

    @Inject(method = "getCollisionShape", at = @At("RETURN"), cancellable = true)
    private void travail$surface(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        if (!cir.getReturnValue().isEmpty() || context.isDescending()
                || !(context instanceof EntityCollisionContext collision)
                || !(collision.getEntity() instanceof LivingEntity actor)
                || actor.isPassenger() || actor.isSpectator() || actor.isShiftKeyDown()) return;
        var fluid = state.getFluidState();
        if (!fluid.is(FluidTags.WATER) || level.getFluidState(pos.above()).is(FluidTags.WATER)) return;
        var surface = travail$surfaces[fluid.getAmount()];
        if (context.isAbove(surface, pos, false) && !SeaSaltHoliday.equipped(actor).isEmpty())
            cir.setReturnValue(surface);
    }
}
