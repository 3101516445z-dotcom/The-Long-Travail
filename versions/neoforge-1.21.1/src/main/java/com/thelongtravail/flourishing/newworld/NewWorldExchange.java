package com.thelongtravail.flourishing.newworld;

import com.thelongtravail.common.EntityOwners;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.integration.MaidIntegration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;

public final class NewWorldExchange {
    public static final TagKey<EntityType<?>> EXCLUDE = TagKey.create(Registries.ENTITY_TYPE, id("new_world_exclude"));
    public static final TagKey<EntityType<?>> PROTECTED =
            TagKey.create(Registries.ENTITY_TYPE, id("new_world_exchange_exclude"));
    public static final TagKey<Block> BLOCKS = TagKey.create(Registries.BLOCK, id("new_world_blocks"));
    private static final TagKey<Block> BLOCK_EXCLUDE = TagKey.create(Registries.BLOCK, id("new_world_blocks_exclude"));

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheLongTravail.MODID, path);
    }

    public static boolean allowed(EntityType<?> type) {
        return type != null && !type.is(EXCLUDE);
    }

    static ItemStack record(ItemStack stack, EntityType<?> type) {
        return NewWorldItem.marked(stack, NewWorldItem.ENTITY + EntityType.getKey(type));
    }

    // 空白与孕育不移除目标，只有交换需要检查归属、骑乘和受保护类型。
    static ItemStack entity(ServerPlayer player, ItemStack stack, Entity hit) {
        if (hit instanceof PartEntity<?> part) hit = part.getParent();
        if (!(hit instanceof Mob mob) || !mob.isAlive() || mob.isRemoved()
                || !allowed(mob.getType()) || MaidIntegration.isMaid(mob)) return ItemStack.EMPTY;
        String mark = NewWorldItem.imprint(stack);
        if (mark.isEmpty()) return record(stack, mob.getType());
        if (mark.equals(NewWorldItem.GESTATION)) {
            var egg = SpawnEggItem.byId(mob.getType());
            return egg == null ? ItemStack.EMPTY : new ItemStack(egg);
        }
        if (mob.isPassenger() || mob.isVehicle() || mob.getType().is(PROTECTED)) return ItemStack.EMPTY;
        var owner = EntityOwners.owner(mob);
        if (owner != null && !owner.equals(player.getUUID())) return ItemStack.EMPTY;

        var type = NewWorldItem.resolve(mark, NewWorldItem.ENTITY, BuiltInRegistries.ENTITY_TYPE);
        var level = player.serverLevel();
        if (!allowed(type) || type == mob.getType() || !type.isEnabled(level.enabledFeatures())
                || !(type.create(level) instanceof Mob next) || MaidIntegration.isMaid(next))
            return ItemStack.EMPTY;
        next.moveTo(mob.getX(), mob.getY(), mob.getZ(), mob.getYRot(), mob.getXRot());
        EventHooks.finalizeMobSpawn(next, level, level.getCurrentDifficultyAt(next.blockPosition()),
                MobSpawnType.CONVERSION, null);
        // 生成事件可能拒绝新生物。确认加入世界后再移除原个体，不触发死亡掉落。
        if (!level.tryAddFreshEntityWithPassengers(next) || !next.isAddedToLevel() || next.isRemoved())
            return ItemStack.EMPTY;
        mob.discard();
        return record(stack, mob.getType());
    }

    public static boolean supportsRecording(BlockState state) {
        return !state.hasBlockEntity() && !state.isAir();
    }

    public static boolean allowed(BlockState state) {
        return state.is(BLOCKS) && !state.is(BLOCK_EXCLUDE) && supportsRecording(state);
    }

    static ItemStack block(ServerPlayer player, ItemStack stack, BlockHitResult hit) {
        var level = player.serverLevel();
        var pos = hit.getBlockPos();
        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                || !level.mayInteract(player, pos)) return ItemStack.EMPTY;
        var old = level.getBlockState(pos);
        if (!allowed(old) || level.getBlockEntity(pos) != null) return ItemStack.EMPTY;
        String mark = NewWorldItem.imprint(stack);
        String previous = NewWorldItem.BLOCK + BuiltInRegistries.BLOCK.getKey(old.getBlock());
        if (mark.isEmpty()) return NewWorldItem.marked(stack, previous);
        if (!mark.startsWith(NewWorldItem.BLOCK) || !player.mayBuild()
                || player.blockActionRestricted(level, pos, player.gameMode.getGameModeForPlayer())
                || old.getDestroySpeed(level, pos) < 0) return ItemStack.EMPTY;
        var block = NewWorldItem.resolve(mark, NewWorldItem.BLOCK, BuiltInRegistries.BLOCK);
        if (block == null || old.is(block) || !block.isEnabled(level.enabledFeatures())) return ItemStack.EMPTY;
        var state = block.defaultBlockState();
        if (!allowed(state) || !state.canSurvive(level, pos)
                || !level.isUnobstructed(state, pos, CollisionContext.empty())) return ItemStack.EMPTY;

        // 先检查破坏权限，放置事件通过后才通知邻居，不走挖掘掉落流程。
        if (net.neoforged.neoforge.common.CommonHooks.fireBlockBreak(
                level, player.gameMode.getGameModeForPlayer(), player, pos, old).isCanceled()
                || level.getBlockState(pos) != old) return ItemStack.EMPTY;
        var snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlock(pos, state, Block.UPDATE_KNOWN_SHAPE)) return ItemStack.EMPTY;
        boolean accepted = false;
        try {
            accepted = !EventHooks.onBlockPlace(player, snapshot, hit.getDirection())
                    && level.getBlockState(pos) == state;
        } finally {
            if (!accepted) snapshot.restore(Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        if (!accepted) return ItemStack.EMPTY;
        level.markAndNotifyBlock(pos, level.getChunkAt(pos), old, state, Block.UPDATE_ALL, 512);
        return NewWorldItem.marked(stack, previous);
    }

    private NewWorldExchange() {}
}
