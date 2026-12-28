package com.thelongtravail.compat.mixin.lootr;

import com.thelongtravail.item.ColoringItem;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Slice;

@Pseudo
@Mixin(targets = "noobanidus.mods.lootr.common.block.entity.LootrBrushableBlockEntity", remap = false)
public abstract class ColoringLootrBrushMixin implements ColoringItem.BrushTarget {
    private static final String BRUSH_COUNT =
            "Lnoobanidus/mods/lootr/common/block/entity/LootrBrushableBlockEntity;brushCount:I";

    // Lootr 自行处理刷扫，只修改读取和写回 brushCount 之间的增量。
    @ModifyConstant(
            method = "IBrushable$brush",
            constant = @Constant(intValue = 1),
            slice =
                    @Slice(
                            from = @At(value = "FIELD", target = BRUSH_COUNT, opcode = Opcodes.GETFIELD),
                            to = @At(value = "FIELD", target = BRUSH_COUNT, opcode = Opcodes.PUTFIELD)),
            require = 0,
            allow = 1)
    private int travail$coloringProgress(int increment, long time, Player player, Direction face) {
        return ColoringItem.brushIncrement(player, increment);
    }
}
