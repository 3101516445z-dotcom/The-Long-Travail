package com.thelongtravail.flourishing;

import net.minecraft.resources.ResourceLocation;
import com.thelongtravail.TheLongTravail;
import com.thelongtravail.config.*;
import com.thelongtravail.loot.LootItemCollector;
import com.thelongtravail.mixin.effects.EffectDurationAccessor;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.registry.RegisteredItems;
import com.thelongtravail.runtime.attributes.GroundSpeed;
import com.thelongtravail.runtime.effects.EffectInsertion;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.UUID;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class Mistletoe {
    private record Expiry(
            int rank,
            float maxHealth,
            net.minecraft.resources.ResourceLocation table,
            net.minecraft.world.phys.Vec3 position) {}

    private static final java.util.Map<LivingEntity, Expiry> PENDING =
            new java.util.WeakHashMap<>();
    private static final ThreadLocal<LivingEntity> SETTLING = new ThreadLocal<>();
    private static final ResourceLocation SPEED = ResourceLocation.fromNamespaceAndPath("the_long_travail", "mistletoe_speed");

    @SubscribeEvent
    public static void interact(
            net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract event) {
        if (!RegisteredItems.is(event.getItemStack(), ModRegistry.MISTLETOE)) return;
        Entity target = event.getTarget();
        if (target instanceof net.neoforged.neoforge.entity.PartEntity<?> part)
            target = part.getParent();
        if (!(target instanceof LivingEntity living)) return;
        InteractionResult result = apply(event.getItemStack(), event.getEntity(), living);
        if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    public static int level(LivingEntity entity) {
        var effect = entity.getEffect(ModRegistry.MISTLETOE_EFFECT);
        return effect == null
                ? 0
                : Math.max(
                        0,
                        Math.min(
                                FlourishingGrowthConfig.MAX_LEVEL.get(),
                                effect.getAmplifier() + 1));
    }

    public static InteractionResult apply(ItemStack stack, Player player, LivingEntity target) {
        if (target instanceof Player) {
            if (!player.level().isClientSide)
                player.displayClientMessage(
                        Component.translatable("message.the_long_travail.mistletoe.player_target"),
                        true);
            return InteractionResult.FAIL;
        }
        if (!target.isAlive() || target.isSpectator() || target instanceof ArmorStand)
            return InteractionResult.PASS;
        if (player.level().isClientSide) return InteractionResult.SUCCESS;
        int next = Math.min(FlourishingGrowthConfig.MAX_LEVEL.get(), level(target) + 1);
        var old = target.getEffect(ModRegistry.MISTLETOE_EFFECT);
        int added =
                FlourishingItemsConfig.ticks(FlourishingGrowthConfig.mistletoe("durationSeconds"));
        int duration =
                old != null && old.isInfiniteDuration()
                        ? -1
                        : (int)
                                Math.min(
                                        Integer.MAX_VALUE,
                                        (long) added
                                                + (old == null
                                                        ? 0
                                                        : Math.max(0, old.getDuration())));
        var effect = new MobEffectInstance(ModRegistry.MISTLETOE_EFFECT, duration, next - 1);
        var actual =
                EffectInsertion.addOrGet(
                        target,
                        effect,
                        player,
                        inserted -> {
                            ((EffectDurationAccessor) inserted).travail$amplifier(next - 1);
                            ((EffectDurationAccessor) inserted).travail$duration(duration);
                            ((EffectDurationAccessor) inserted).travail$hiddenEffect(null);
                            syncSpeed(target);
                            EffectInsertion.synchronize(target, inserted);
                        });
        if (actual == null) {
            player.displayClientMessage(
                    Component.translatable("message.the_long_travail.mistletoe.rejected"), true);
            return InteractionResult.FAIL;
        }
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResult.CONSUME;
    }

    public static void removed(LivingEntity entity, MobEffectInstance effect) {
        if (effect.getEffect() != ModRegistry.MISTLETOE_EFFECT
                || !(entity.level() instanceof ServerLevel level)) return;
        syncSpeed(entity);
        level.getChunkSource()
                .broadcastAndSend(
                        entity,
                        new net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket(
                                entity.getId(), effect.getEffect()));
    }

    @SubscribeEvent
    public static void tracking(
            net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)
                || !(event.getTarget() instanceof LivingEntity target)) return;
        var effect = target.getEffect(ModRegistry.MISTLETOE_EFFECT);
        if (effect != null)
            player.connection.send(
                    new net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket(
                            target.getId(), effect, false));
    }

    public static double bonus(LivingEntity entity) {
        return level(entity) * FlourishingGrowthConfig.mistletoe("damageBonusPerLevel");
    }

    public static double reduction(LivingEntity entity) {
        return SETTLING.get() == entity
                ? 0
                : Math.min(
                        1,
                        level(entity)
                                * FlourishingGrowthConfig.mistletoe("damageReductionPerLevel"));
    }

    private static void syncSpeed(LivingEntity entity) {
        int rank = level(entity);
        GroundSpeed.update(
                entity,
                SPEED,
                rank == 0 ? 0 : rank * FlourishingGrowthConfig.mistletoe("speedBonusPerLevel"));
    }

    @SubscribeEvent
    public static void tick(net.neoforged.neoforge.event.tick.EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof LivingEntity living && !living.level().isClientSide) syncSpeed(living);
    }

    @SubscribeEvent
    public static void expired(MobEffectEvent.Expired event) {
        var effect = event.getEffectInstance();
        var entity = event.getEntity();
        if (effect == null
                || effect.getEffect() != ModRegistry.MISTLETOE_EFFECT
                || !entity.isAlive()
                || !(entity.level() instanceof ServerLevel level)) return;
        // 先记录到期信息，等原版遍历结束后再结算，避免在效果到期事件中修改正在遍历的映射。
        PENDING.putIfAbsent(
                entity,
                new Expiry(
                        Math.min(
                                FlourishingGrowthConfig.MAX_LEVEL.get(), effect.getAmplifier() + 1),
                        entity.getMaxHealth(),
                        lootTable(entity),
                        entity.position()));
    }

    private static net.minecraft.resources.ResourceLocation lootTable(LivingEntity entity) {
        if (entity instanceof Player) return null;
        try {
            return entity.getLootTable().location();
        } catch (RuntimeException failure) {
            TheLongTravail.LOGGER.warn(
                    "Mistletoe loot lookup failed for {}", entity.getUUID(), failure);
            return null;
        }
    }

    public static void abort(LivingEntity entity) {
        PENDING.remove(entity);
    }

    public static void afterEffects(LivingEntity entity) {
        Expiry expiry = PENDING.remove(entity);
        if (expiry == null || !entity.isAlive() || !(entity.level() instanceof ServerLevel level))
            return;
        int rank = expiry.rank();
        var table = expiry.table();
        var position = expiry.position();
        syncSpeed(entity);
        float damage =
                (float)
                        Math.min(
                                Float.MAX_VALUE,
                                expiry.maxHealth()
                                        * rank
                                        * FlourishingGrowthConfig.mistletoe(
                                                "expiryDamagePerLevel"));
        boolean reward =
                entity.getRandom().nextDouble()
                        < Math.min(
                                1, rank * FlourishingGrowthConfig.mistletoe("lootChancePerLevel"));
        if (damage > 0) {
            LivingEntity previous = SETTLING.get();
            SETTLING.set(entity);
            try {
                var type = level.registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(EverlastingFlower.FLORAL_WIND);
                entity.hurt(new DamageSource(type), damage);
            } finally {
                if (previous == null) SETTLING.remove();
                else SETTLING.set(previous);
            }
        }
        if (!reward || table == null || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT))
            return;
        try {
            var result = LootItemCollector.collectCached(table, level.getServer().reloadableRegistries());
            for (var item : result.items()) {
                var drop =
                        new net.minecraft.world.entity.item.ItemEntity(
                                level, position.x, position.y, position.z, new ItemStack(item));
                drop.setDefaultPickUpDelay();
                level.addFreshEntity(drop);
            }
        } catch (RuntimeException failure) {
            TheLongTravail.LOGGER.warn(
                    "Mistletoe loot generation failed; not retried for {}",
                    entity.getUUID(),
                    failure);
        }
    }

    private Mistletoe() {}
}
