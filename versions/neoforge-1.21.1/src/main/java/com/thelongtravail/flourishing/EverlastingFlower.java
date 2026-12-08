package com.thelongtravail.flourishing;

import com.thelongtravail.common.ItemCustomData;
import com.thelongtravail.*;
import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.combat.DamageReplay;
import com.thelongtravail.config.*;
import com.thelongtravail.equipment.CurioLookup;
import com.thelongtravail.growth.GrowthScheduler;
import com.thelongtravail.integration.MaidIntegration;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.runtime.attributes.GroundSpeed;
import com.thelongtravail.runtime.effects.EffectInsertion;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import top.theillusivec4.curios.api.SlotResult;

import java.util.UUID;

@EventBusSubscriber(modid = TheLongTravail.MODID)
public final class EverlastingFlower {
    public static final TagKey<Biome> BIOMES =
            TagKey.create(
                    Registries.BIOME, ResourceLocation.fromNamespaceAndPath(TheLongTravail.MODID, "flower_biomes"));
    private static final ResourceLocation GROWTH_SOURCE =
            ResourceLocation.fromNamespaceAndPath(TheLongTravail.MODID, "everlasting_flower");
    private static final ResourceKey<DamageType> FLORAL_WIND =
            ResourceKey.create(
                    Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath(TheLongTravail.MODID, "floral_wind"));
    private static final DamageReplay.Policy REPLAY =
            new DamageReplay.Policy() {
                public boolean valid(LivingEntity attacker, LivingEntity target) {
                    return phase(attacker) == 2;
                }

                public boolean continueChain(LivingEntity attacker, LivingEntity target) {
                    return attacker.getRandom().nextDouble()
                            < FlourishingGrowthConfig.flower("witness.repeatChance");
                }
            };
    private static final ResourceLocation SPEED = ResourceLocation.fromNamespaceAndPath("the_long_travail", "everlasting_flower_speed");

    public static ItemStack equipped(LivingEntity entity) {
        if (!ModRegistry.EVERLASTING_FLOWER.isBound()) return ItemStack.EMPTY;
        if (!entity.isAlive() || entity.isSpectator()) return ItemStack.EMPTY;
        if (MaidIntegration.isMaid(entity))
            return MaidIntegration.flowerStack(entity);
        if (!(entity instanceof Player player)) return ItemStack.EMPTY;
        return CurioLookup.findFunctional(player, ModRegistry.EVERLASTING_FLOWER.get())
                .map(SlotResult::stack)
                .orElse(ItemStack.EMPTY);
    }

    public static int phase(LivingEntity entity) {
        return phase(entity, equipped(entity));
    }

    private static int phase(LivingEntity entity, ItemStack equipped) {
        if (equipped.isEmpty()) return 0;
        if (!(entity instanceof ServerPlayer player))
            return MaidIntegration.flowerPhase(entity);
        return TravailStateApi.state(player, TravailAspect.FLOURISHING).phase();
    }

    public static boolean growthEnabled(ItemStack stack) {
        return stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA) && ItemCustomData.read(stack).contains("TravailGrowth")
                ? ItemCustomData.read(stack).getBoolean("TravailGrowth")
                : com.thelongtravail.network.TooltipConfigSync.decimal(
                                "floral.growthDefault",
                                FlourishingGrowthConfig.DEFAULT_GROWTH.get() ? 1 : 0)
                        > 0;
    }

    public static boolean biome(LivingEntity entity) {
        return entity.level().getBiome(entity.blockPosition()).is(BIOMES);
    }

    public static double bonus(LivingEntity entity) {
        return phase(entity) == 2 && biome(entity)
                ? FlourishingGrowthConfig.flower("witness.damageBonus")
                : 0;
    }

    public static double reduction(LivingEntity entity) {
        return phase(entity) == 1 && biome(entity)
                ? FlourishingGrowthConfig.flower("malice.damageReduction")
                : 0;
    }

    public static void update(LivingEntity entity) {
        if (entity.level().isClientSide) return;
        var stack = equipped(entity);
        GroundSpeed.update(
                entity,
                SPEED,
                !stack.isEmpty() && phase(entity, stack) == 1 && biome(entity)
                        ? FlourishingGrowthConfig.flower("malice.speedBonus")
                        : 0);
        if (!stack.isEmpty() && FlourishingGrowthConfig.GROWTH.get() && growthEnabled(stack))
            GrowthScheduler.submit(
                    GROWTH_SOURCE,
                    entity,
                    new GrowthScheduler.Policy(
                            FlourishingGrowthConfig.RADIUS.get(),
                            FlourishingGrowthConfig.HEIGHT.get(),
                            FlourishingGrowthConfig.INTERVAL.get()));
        else GrowthScheduler.remove(GROWTH_SOURCE, entity);
    }

    public static void unequipped(LivingEntity entity) {
        DamageReplay.cancel(entity, REPLAY);
    }

    @SubscribeEvent
    public static void tick(net.neoforged.neoforge.event.tick.EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof LivingEntity entity
                && (entity instanceof ServerPlayer
                        || MaidIntegration.isMaid(entity)))
            update(entity);
    }

    public static void successful(
            LivingEntity target, DamageSource source, float amount, boolean replay) {
        if (replay) return;
        successfulHit(
                target,
                source,
                amount,
                com.thelongtravail.combat.DerivedDamage.allowsTriggers(source, false));
    }

    public static void successfulHit(
            LivingEntity target, DamageSource source, float amount, boolean allowsDerived) {
        if (!(source.getEntity() instanceof LivingEntity attacker)
                || attacker == target
                || !attacker.isAlive()) return;
        int phase = phase(attacker);
        if (phase == 1
                && attacker.getRandom().nextDouble()
                        < FlourishingGrowthConfig.flower("malice.resistanceChance")) {
            int amplifier = FlourishingGrowthConfig.RESISTANCE_LEVEL.get() - 1;
            EffectInsertion.addOrGet(
                    attacker,
                    new MobEffectInstance(
                            MobEffects.DAMAGE_RESISTANCE,
                            FlourishingItemsConfig.ticks(
                                    FlourishingGrowthConfig.flower("malice.resistanceSeconds")),
                            amplifier),
                    null);
        } else if (allowsDerived
                && phase == 2
                && amount > 0
                && Float.isFinite(amount)
                && attacker.getRandom().nextDouble()
                        < FlourishingGrowthConfig.flower("witness.repeatChance")) {
            DamageSource floralWind =
                    new DamageSource(
                            target.level()
                                    .registryAccess()
                                    .registryOrThrow(Registries.DAMAGE_TYPE)
                                    .getHolderOrThrow(FLORAL_WIND),
                            source.getDirectEntity(),
                            attacker,
                            source.sourcePositionRaw());
            DamageReplay.enqueue(attacker, target, floralWind, amount, REPLAY);
        }
    }

    private EverlastingFlower() {}
}
