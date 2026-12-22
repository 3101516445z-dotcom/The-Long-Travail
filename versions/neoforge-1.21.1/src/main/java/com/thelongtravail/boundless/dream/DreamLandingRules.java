package com.thelongtravail.boundless.dream;

import com.thelongtravail.config.BoundlessItemsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;

final class DreamLandingRules {
    static boolean allows(ServerPlayer player, Vec3 point) {
        ServerLevel level = player.serverLevel();
        var dimensions = player.getDimensions(Pose.STANDING);
        AABB body = dimensions.makeBoundingBox(point);
        if (!level.getWorldBorder().isWithinBounds(BlockPos.containing(point))
                || !loaded(level, body)) return false;
        if (BoundlessItemsConfig.PREVENT_BELOW_WORLD.get()
                && point.y < level.getMinBuildHeight()) return false;

        if (BoundlessItemsConfig.PREVENT_SUFFOCATION.get()) {
            // 以恢复站姿后的眼部模拟原版 isInWall，旁观状态本身会跳过窒息检查。
            float width = dimensions.width() * .8F;
            Vec3 eyes = point.add(0, player.getEyeHeight(Pose.STANDING), 0);
            if (suffocates(level, AABB.ofSize(eyes, width, 1e-6, width))) return false;
        }
        if (BoundlessItemsConfig.PREVENT_LAVA.get() && touchesLava(level, body)) return false;

        double limit = BoundlessItemsConfig.get("dream.maxAirborneDistance");
        return limit == 0 || supported(level, body, limit);
    }

    private static boolean loaded(ServerLevel level, AABB body) {
        for (int x = Mth.floor(body.minX) >> 4; x <= Mth.floor(body.maxX) >> 4; x++)
            for (int z = Mth.floor(body.minZ) >> 4; z <= Mth.floor(body.maxZ) >> 4; z++)
                if (!level.hasChunk(x, z)) return false;
        return true;
    }

    private static boolean suffocates(ServerLevel level, AABB eyes) {
        var eyeShape = Shapes.create(eyes);
        for (BlockPos pos : cells(eyes)) {
            var state = level.getBlockState(pos);
            if (!state.isAir()
                    && state.isSuffocating(level, pos)
                    && Shapes.joinIsNotEmpty(
                            state.getCollisionShape(level, pos)
                                    .move(pos.getX(), pos.getY(), pos.getZ()),
                            eyeShape,
                            BooleanOp.AND)) return true;
        }
        return false;
    }

    private static boolean touchesLava(ServerLevel level, AABB body) {
        for (BlockPos pos : cells(body)) {
            var fluid = level.getFluidState(pos);
            if (fluid.is(FluidTags.LAVA)
                    && pos.getY() + fluid.getHeight(level, pos) > body.minY) return true;
        }
        return false;
    }

    private static boolean supported(ServerLevel level, AABB body, double limit) {
        // 仅检查脚下到阈值之间的支撑，脚部略微嵌入也算站在地面上。
        double bottom = body.minY - limit;
        AABB below =
                new AABB(body.minX, bottom, body.minZ, body.maxX, body.minY + 1e-5, body.maxZ);
        if (level.getBlockCollisions(null, below).iterator().hasNext()) return true;
        for (BlockPos pos : cells(below)) {
            var fluid = level.getFluidState(pos);
            if (fluid.is(FluidTags.WATER) && pos.getY() + fluid.getHeight(level, pos) > bottom)
                return true;
        }
        return false;
    }

    private static Iterable<BlockPos> cells(AABB box) {
        return BlockPos.betweenClosed(
                BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(
                        Math.nextDown(box.maxX), Math.nextDown(box.maxY), Math.nextDown(box.maxZ)));
    }

    private DreamLandingRules() {}
}
