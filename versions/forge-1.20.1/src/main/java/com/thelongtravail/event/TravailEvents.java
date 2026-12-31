package com.thelongtravail.event;

import com.thelongtravail.config.Ability;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.abyss.FluidErosionDamage;
import com.thelongtravail.command.TravailCommands;
import com.thelongtravail.config.ModeEffectRules;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.equipment.TravailCurios;
import com.thelongtravail.exploration.WayguideReturns;
import com.thelongtravail.exploration.WayguideSearch;
import com.thelongtravail.journey.JourneyQueries;
import com.thelongtravail.journey.JourneyVisits;
import com.thelongtravail.journey.LongTravailData;
import com.thelongtravail.journey.PlayerJourneyData;
import com.thelongtravail.journey.RequirementPools;
import com.thelongtravail.journey.TravailAdvancements;
import com.thelongtravail.journey.runtime.JourneyRuntimeMaintenance;
import com.thelongtravail.network.TravailNetwork;
import com.thelongtravail.runtime.attributes.AltitudePenalty;
import com.thelongtravail.runtime.effects.AutomaticEffectBudget;
import com.thelongtravail.runtime.effects.EffectChanges;
import com.thelongtravail.runtime.effects.StiffState;
import com.thelongtravail.runtime.effects.TravailEffectActions;
import com.thelongtravail.runtime.effects.VisualDeprivation;
import com.thelongtravail.runtime.player.TravailPlayerMaintenance;
import com.thelongtravail.runtime.pools.RuntimePools;
import com.thelongtravail.runtime.rewards.RewardDelivery;
import com.thelongtravail.runtime.rewards.TravailRewards;
import com.thelongtravail.runtime.scheduling.PeriodicSchedule;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class TravailEvents {
    @SubscribeEvent
    public void onServerTick(net.minecraftforge.event.TickEvent.ServerTickEvent event) {
        if (event.phase == net.minecraftforge.event.TickEvent.Phase.END) {
            RewardDelivery.get(event.getServer()).tick(event.getServer());
            WayguideSearch.tick();
            JourneyVisits.tick();
            com.thelongtravail.farreach.HorizonTheory.tick();
            WayguideReturns.get(event.getServer()).tick(event.getServer());
        }
    }

    @SubscribeEvent
    public void onServerStarted(net.minecraftforge.event.server.ServerStartedEvent event) {
        RuntimePools.reload();
    }

    @SubscribeEvent
    public void onServerStopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
        JourneyVisits.clear();
        WayguideSearch.clear();
    }

    @SubscribeEvent
    public void onServerStopped(net.minecraftforge.event.server.ServerStoppedEvent event) {
        com.thelongtravail.farreach.HorizonTheory.reset();
        RequirementPools.invalidate();
        JourneyQueries.clear();
        JourneyVisits.clear();
        WayguideSearch.stopped();
        com.thelongtravail.combat.ReceivedMalice.clear();
        AutomaticEffectBudget.clear();
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        TravailCommands.onRegisterCommands(event);
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack equipped = TravailCurios.stack(player);
        if (equipped.isEmpty()) TravailPlayerMaintenance.removeExtraSlots(player);
        else {
            TravailPlayerMaintenance.updateExtraSlots(player, equipped);
            TravailAdvancements.onDiaryEquipped(player);
        }
        TravailNetwork.sendTooltipConfig(player);
        TravailNetwork.sendJourney(player);
        TravailPlayerMaintenance.giveStarterItem(player);
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        PlayerJourneyData.copyTo(event.getOriginal(), event.getEntity());
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            VisualDeprivation.resend(player);
            StiffState.resend(player);
            WayguideReturns.get(player.server).activate(player);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            JourneyRuntimeMaintenance.onRespawn(player);
            TravailNetwork.sendJourney(player);
            WayguideReturns.get(player.server).activate(player);
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            JourneyRuntimeMaintenance.onDimensionChange(player);
            TravailNetwork.sendJourney(player);
            WayguideReturns.get(player.server).activate(player);
        }
    }

    @SubscribeEvent
    public void onEffectRemoved(MobEffectEvent.Remove event) {
        if (event.getEntity() instanceof ServerPlayer player)
            EffectChanges.externalChange(player, event.getEffect());
    }

    @SubscribeEvent
    public void onUseItemFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getItem().is(Items.MILK_BUCKET)) {
            VisualDeprivation.clear(player, VisualDeprivation.ClearReason.MILK);
            StiffState.clear(player);
        }
    }

    @SubscribeEvent
    public void afterPlayerTick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
        if (event.phase == net.minecraftforge.event.TickEvent.Phase.END
                && event.player instanceof ServerPlayer player) EffectChanges.tick(player);
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            com.thelongtravail.underworld.UnderworldMalice.forget(player);
            com.thelongtravail.farreach.HorizonTheory.clear(player);
            JourneyRuntimeMaintenance.onDeath(player);
        }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AltitudePenalty.forget(player);
            com.thelongtravail.underworld.UnderworldMalice.forget(player);
            // 持久化的截止时间属于诅咒状态，不能随连接缓存一起清除。
            com.thelongtravail.farreach.HorizonTheory.clear(player);
            JourneyRuntimeMaintenance.onLogout(player);
            WayguideReturns.get(player.server).suspend(player);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        com.thelongtravail.underworld.UnderworldMalice.tick(player);
        VisualDeprivation.tick(player);
        StiffState.tick(player);
        com.thelongtravail.abyss.holiday.SeaSaltHoliday.tick(player);
        com.thelongtravail.valley.UndergroundWitness.update(player);
        ItemStack fastTravail = TravailCurios.stack(player);
        if (player.tickCount % 20 == 0) JourneyQueries.update(player, fastTravail);
        com.thelongtravail.runtime.attributes.WitnessAttributes.update(player, fastTravail);
        if (com.thelongtravail.farreach.WitnessAbsorption.balance(player) > 0
                && (!Ability.stance.enabled()
                        || fastTravail.isEmpty()
                        || !LongTravailData.hasWitness(fastTravail, TravailAspect.FAR_REACH)))
            com.thelongtravail.farreach.WitnessAbsorption.reclaim(player);
        if (fastTravail.isEmpty()) {
            EffectChanges.unequipped(player);
            AltitudePenalty.forget(player);
            TravailPlayerMaintenance.restoreFlyingSpeed(player);
            if (player.tickCount % 20 == 0) TravailPlayerMaintenance.removeExtraSlots(player);
            return;
        }

        ItemStack travail = fastTravail;
        LongTravailData.initialize(travail, player);
        TravailPlayerMaintenance.updateAltitudePenalty(player, travail);
        if (player.tickCount % 20 == 0) {
            TravailPlayerMaintenance.updateExtraSlots(player, travail);
            TravailAdvancements.onDiaryEquipped(player);
        }

        if (ModeEffectRules.diaryApplies(player)
                && Ability.erosion.enabled()
                && !LongTravailData.hasWitness(travail, TravailAspect.ABYSS)
                && touchesFluid(player)
                && !com.thelongtravail.farreach.SunChaser.lavaExempt(player)
                && isDue(
                        player,
                        TravailConfig.ABYSS_FLUID_INTERVAL_SECONDS.get(),
                        PeriodicSchedule.FLUID)) {
            FluidErosionDamage.hurtFluid(player, safeFloat(TravailConfig.ABYSS_FLUID_DAMAGE.get()));
        }
        if (ModeEffectRules.diaryApplies(player)
                && !LongTravailData.hasWitness(travail, TravailAspect.UNDERWORLD))
            TravailPlayerMaintenance.clampExperience(player);
        if (LongTravailData.hasWitness(travail, TravailAspect.BOUNDLESS)) {
            com.thelongtravail.boundless.ProjectileWard.scan(player);
            if (Ability.phantoms.enabled()
                    && Math.floorMod(
                                    player.level().getGameTime() + player.getUUID().hashCode(),
                                    Math.max(
                                            20,
                                            TravailEffectActions.secondsToTicks(
                                                    TravailConfig.PHANTOM_CHECK_INTERVAL_SECONDS
                                                            .get())))
                            == 0) TravailRewards.killNearbyPhantoms(player);
        }
        if (Ability.vision.enabled()
                && LongTravailData.hasWitness(travail, TravailAspect.DEEP_VALLEY)) {
            if (player.hasEffect(MobEffects.DARKNESS))
                EffectChanges.remove(player, MobEffects.DARKNESS, false);
            if (player.hasEffect(MobEffects.BLINDNESS))
                EffectChanges.remove(player, MobEffects.BLINDNESS, false);
        }

        if (Ability.cleanse.enabled()
                && LongTravailData.hasWitness(travail, TravailAspect.FAR_REACH)
                && isDue(
                        player,
                        TravailConfig.FAR_WITNESS_INTERVAL_SECONDS.get(),
                        PeriodicSchedule.FAR_REACH)) {
            TravailEffectActions.processFarReachWitness(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        TravailPlayerMaintenance.onBreakSpeed(event);
    }

    @SubscribeEvent
    public void onHeal(LivingHealEvent event) {
        TravailEffectActions.onHeal(event);
    }

    @SubscribeEvent
    public void onEffectApplicable(MobEffectEvent.Applicable event) {
        TravailEffectActions.onEffectApplicable(event);
    }

    @SubscribeEvent
    public void onEffectAdded(MobEffectEvent.Added event) {
        TravailEffectActions.onEffectAdded(event);
    }

    @SubscribeEvent
    public void onJump(LivingEvent.LivingJumpEvent event) {
        TravailEffectActions.onJump(event);
    }

    @SubscribeEvent
    public void onProjectileCreated(EntityJoinLevelEvent event) {
        TravailEffectActions.onProjectileCreated(event);
    }

    @SubscribeEvent
    public void onExperienceChange(PlayerXpEvent.XpChange event) {
        TravailPlayerMaintenance.onExperienceChange(event);
    }

    @SubscribeEvent
    public void onExperienceLevelChange(PlayerXpEvent.LevelChange event) {
        TravailPlayerMaintenance.onExperienceLevelChange(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onAquaticKill(LivingDropsEvent event) {
        TravailRewards.aquaticKill(event);
    }

    @SubscribeEvent
    public void onFishing(ItemFishedEvent event) {
        TravailRewards.onFishing(event);
    }

    public static void processBeingAttacked(ServerPlayer player) {
        TravailEffectActions.processBeingAttacked(player);
    }

    public static void processSuccessfulAttack(ServerPlayer player) {
        TravailEffectActions.processSuccessfulAttack(player);
    }

    public static boolean touchesFluid(ServerPlayer player) {
        return player.isInFluidType() || player.isInWaterOrBubble() || player.isInLava();
    }

    public static boolean isFlyingAttack(ServerPlayer player, DamageSource source) {
        return TravailEffectActions.isFlyingAttack(player, source);
    }

    private static boolean isDue(ServerPlayer player, double seconds, int task) {
        int interval = TravailEffectActions.secondsToTicks(seconds);
        return PeriodicSchedule.due(
                player.level().getGameTime(), player.getUUID().hashCode(), task, interval);
    }

    private static float safeFloat(double value) {
        return value >= Float.MAX_VALUE ? Float.MAX_VALUE : (float) Math.max(0.0D, value);
    }
}
