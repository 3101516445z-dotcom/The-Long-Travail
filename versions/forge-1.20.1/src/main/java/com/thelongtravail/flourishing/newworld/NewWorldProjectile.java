package com.thelongtravail.flourishing.newworld;

import com.thelongtravail.common.RuntimeFailures;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.registry.RegisteredItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class NewWorldProjectile extends ThrowableItemProjectile {
    public NewWorldProjectile(EntityType<? extends NewWorldProjectile> type, Level level) {
        super(type, level);
    }

    NewWorldProjectile(Level level, Player player, ItemStack stack) {
        super(ModRegistry.NEW_WORLD_PROJECTILE.get(), player, level);
        setItem(stack.copyWithCount(1));
    }

    @Override
    protected Item getDefaultItem() {
        return ModRegistry.FROM_THE_NEW_WORLD.isPresent() ? ModRegistry.FROM_THE_NEW_WORLD.get() : Items.AIR;
    }

    // 雪球会穿过花和树苗。只补判可记录的无碰撞方块，沿途实体仍由原版优先处理。
    @Override
    public void tick() {
        if (!level().isClientSide && hitPlant()) return;
        super.tick();
    }

    private boolean hitPlant() {
        var start = position();
        var end = start.add(getDeltaMovement());
        var hit = level().clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this));
        if (hit.getType() != HitResult.Type.BLOCK) return false;
        var pos = hit.getBlockPos();
        var state = level().getBlockState(pos);
        if (!NewWorldExchange.allowed(state) || !state.getCollisionShape(level(), pos).isEmpty()) return false;
        if (ProjectileUtil.getEntityHitResult(level(), this, start, hit.getLocation(),
                getBoundingBox().expandTowards(getDeltaMovement()).inflate(1), this::canHitEntity) != null
                || ForgeEventFactory.onProjectileImpact(this, hit)) return false;
        onHit(hit);
        return true;
    }

    @Override
    protected void onHit(HitResult hit) {
        if (!(level() instanceof ServerLevel level) || isRemoved()) return;
        var item = getItem();
        if (!RegisteredItems.is(item, ModRegistry.FROM_THE_NEW_WORLD)) {
            discard();
            return;
        }
        var result = ItemStack.EMPTY;
        var owner = getOwner() instanceof ServerPlayer player && player.level() == level
                && player.isAlive() && !player.isSpectator() && !player.hasDisconnected() ? player : null;
        if (owner != null) {
            try {
                if (hit instanceof EntityHitResult entity)
                    result = NewWorldExchange.entity(owner, item, entity.getEntity());
                else if (hit instanceof BlockHitResult block)
                    result = NewWorldExchange.block(owner, item, block);
            } catch (RuntimeException failure) {
                RuntimeFailures.report("new world " + hit.getType(), failure);
            }
        }
        var point = hit.getLocation();
        if (hit instanceof BlockHitResult block)
            point = point.relative(block.getDirection(), 0.25);
        var pos = owner == null ? point : owner.position();
        var drop = new ItemEntity(level, pos.x, pos.y, pos.z, result.isEmpty() ? item.copyWithCount(1) : result);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
        discard();
        if (result.isEmpty()) return;

        String mark = NewWorldItem.imprint(item);
        boolean egg = mark.equals(NewWorldItem.GESTATION);
        level.sendParticles(egg
                ? ParticleTypes.HAPPY_VILLAGER
                : mark.isEmpty() ? ParticleTypes.ENCHANT : ParticleTypes.PORTAL,
                point.x, point.y, point.z, 8, 0.18, 0.18, 0.18, 0.1);
        level.playSound(null, BlockPos.containing(point),
                egg
                        ? SoundEvents.TURTLE_EGG_CRACK
                        : mark.isEmpty() ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 0.6F, 1.2F);
    }
}
