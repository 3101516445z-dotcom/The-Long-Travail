package com.thelongtravail.valley.canopy;

import com.thelongtravail.common.EntityOwners;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.integration.MaidIntegration;
import com.thelongtravail.mixin.valley.BaseSpawnerAccessor;
import com.thelongtravail.mixin.valley.NaturalSpawnerInvoker;
import com.thelongtravail.valley.canopy.CanopyBlock.Mode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.navigation.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraftforge.event.ForgeEventFactory;

public final class CanopySpawning {
    public static final TagKey<EntityType<?>> EXCLUDE = TagKey.create(Registries.ENTITY_TYPE,
            new ResourceLocation(TheLongTravail.MODID, "canopy_spawn_exclude"));
    private static long nextWarning;

    static SpawnerBlockEntity cageBelow(Level level, BlockPos origin) {
        return level.getBlockEntity(origin.below()) instanceof SpawnerBlockEntity cage ? cage : null;
    }

    // 只读当前类型。不要调用会创建展示实体、重抽候选或写回笼子的方法。
    static EntityType<?> target(Level level, SpawnerBlockEntity cage) {
        if (cage == null) return null;
        var data = ((BaseSpawnerAccessor) cage.getSpawner()).travail$nextSpawnData();
        return data == null ? null : EntityType.by(data.getEntityToSpawn())
                .filter(type -> allowed(level, type)).orElse(null);
    }

    private static boolean allowed(Level level, EntityType<?> type) {
        return type.isEnabled(level.enabledFeatures()) && !type.is(EXCLUDE)
                && (type.getCategory().isFriendly() || level.getDifficulty() != Difficulty.PEACEFUL);
    }

    // 对选中类别的全部条目做一次蓄水池抽样。保留结构覆盖和平台生成列表事件。
    private static EntityType<?> pick(ServerLevel level, BlockPos pos, Mode mode) {
        var biome = level.getBiome(pos);
        var generator = level.getChunkSource().getGenerator();
        EntityType<?> chosen = null;
        int count = 0;
        for (var category : MobCategory.values()) {
            var group = Mode.group(category);
            if (group == null || mode != Mode.ALL && mode != Mode.WATER && mode != group) continue;
            var entries = NaturalSpawnerInvoker.travail$mobsAt(
                    level, level.structureManager(), generator, category, pos, biome);
            for (var entry : entries.unwrap()) {
                if (mode == Mode.WATER && group != mode
                        && SpawnPlacements.getPlacementType(entry.type) != SpawnPlacements.Type.IN_WATER) continue;
                if (allowed(level, entry.type) && level.random.nextInt(++count) == 0) chosen = entry.type;
            }
        }
        return chosen;
    }

    static Mob attempt(ServerLevel level, BlockPos origin, int radius, int height, Mode mode, EntityType<?> fixed) {
        var random = level.random;
        var pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 3; i++) {
            int x = origin.getX() + random.nextInt(2 * radius + 1) - radius;
            int z = origin.getZ() + random.nextInt(2 * radius + 1) - radius;
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            // 从随机高度下探至地面或流体，再回绕检查上半段。每列最多查看一次。
            int start = random.nextInt(2 * height + 1);
            boolean found = false;
            for (int n = 0; n <= 2 * height; n++) {
                int y = origin.getY() - height + Math.floorMod(start - n, 2 * height + 1);
                pos.set(x, y, z);
                if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos)) continue;
                if (!level.getFluidState(pos).isEmpty()
                        || level.getBlockState(pos).isAir() && !level.getBlockState(pos.below()).isAir()) {
                    found = true;
                    break;
                }
            }
            if (!found) continue;
            BlockPos site = pos.immutable();
            var type = fixed != null ? fixed : pick(level, site, mode);
            if (type == null
                    || !NaturalSpawner.isSpawnPositionOk(
                            SpawnPlacements.getPlacementType(type), level, site, type)) continue;
            return spawn(level, site, type);
        }
        return null;
    }

    private static Mob spawn(ServerLevel level, BlockPos pos, EntityType<?> type) {
        double x = pos.getX() + .5, z = pos.getZ() + .5;
        var bounds = type.getDimensions().makeBoundingBox(x, pos.getY(), z);
        var reason = MobSpawnType.SPAWNER;
        if (!level.hasChunksAt(BlockPos.containing(bounds.minX - 1, bounds.minY, bounds.minZ - 1),
                BlockPos.containing(bounds.maxX + 1, bounds.maxY, bounds.maxZ + 1))
                || !level.noCollision(bounds)
                || !SpawnPlacements.checkSpawnRules(type, level, reason, pos, level.random)
                || !(type.create(level) instanceof Mob mob)) return null;
        mob.moveTo(x, pos.getY(), z, level.random.nextFloat() * 360, 0);
        if (!ForgeEventFactory.checkSpawnPosition(mob, level, reason)) return null;
        ForgeEventFactory.onFinalizeSpawn(mob, level, level.getCurrentDifficultyAt(pos), reason, null, null);
        return level.tryAddFreshEntityWithPassengers(mob) && mob.isAddedToWorld() && !mob.isRemoved() ? mob : null;
    }

    static boolean counted(Mob mob) {
        return mob.isAlive() && !MaidIntegration.isMaid(mob) && EntityOwners.owner(mob) == null;
    }

    // 只在入世后的下一轮尝试一次。自定义导航、已有路径和战斗目标均不接管。
    static void attract(Mob mob, BlockPos origin, int range) {
        try {
            if (!counted(mob) || !mob.isEffectiveAi() || mob.isPassenger() || mob.isVehicle()
                    || mob.getTarget() != null || mob.isLeashed()) return;
            var nav = mob.getNavigation();
            if (nav == null || !nav.isDone()) return;
            var kind = nav.getClass();
            if (kind != GroundPathNavigation.class && kind != WaterBoundPathNavigation.class
                    && kind != FlyingPathNavigation.class) return;
            var path = nav.createPath(origin, 2, range);
            if (path != null && path.canReach() && nav.isDone() && mob.getTarget() == null) nav.moveTo(path, 1);
        } catch (RuntimeException failure) {
            long now = System.nanoTime();
            if (nextWarning == 0 || now - nextWarning >= 0) {
                nextWarning = now + 60_000_000_000L;
                TheLongTravail.LOGGER.warn("Skipping canopy navigation for {}", mob.getType(), failure);
            }
        }
    }

    private CanopySpawning() {}
}
