package com.thelongtravail.common;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

public final class EntityEnvironment {
    // 燃烧状态不等同于接触火焰方块，离开火源后仍可能为真。
    public static boolean isBurning(Entity entity) {
        return entity.isOnFire();
    }

    public static boolean isInLava(Entity entity) {
        return entity.isInLava();
    }

    public static boolean isBurningOrInLava(Entity entity) {
        return isBurning(entity) || isInLava(entity);
    }

    // 接触范围包含脚底表面，仅读取已加载区块，不依赖实体是否会被点燃。
    public static boolean touchesFireOrMagmaBlock(Entity entity) {
        AABB box = entity.getBoundingBox().inflate(0.001);
        for (BlockPos pos :
                BlockPos.betweenClosed(
                        BlockPos.containing(box.minX, box.minY, box.minZ),
                        BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            if (!entity.level().hasChunkAt(pos)) continue;
            var state = entity.level().getBlockState(pos);
            if (state.is(BlockTags.FIRE) || state.is(Blocks.MAGMA_BLOCK)) return true;
        }
        return false;
    }

    public static boolean isInHeatHazard(Entity entity) {
        return isBurningOrInLava(entity)
                || entity instanceof net.minecraft.world.entity.LivingEntity living
                        && living.hasEffect(
                                com.thelongtravail.registry.ModRegistry.SOLAR_FLAME.get())
                || touchesFireOrMagmaBlock(entity);
    }

    private EntityEnvironment() {}
}
