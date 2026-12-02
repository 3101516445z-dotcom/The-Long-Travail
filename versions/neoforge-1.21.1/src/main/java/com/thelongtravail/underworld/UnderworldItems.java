package com.thelongtravail.underworld;

import com.thelongtravail.common.ItemCustomData;
import com.thelongtravail.equipment.CurioLookup;

import com.thelongtravail.equipment.AccessoryEquipRules;

import com.thelongtravail.TravailAspect;
import com.thelongtravail.config.UnderworldItemsConfig;
import com.thelongtravail.journey.LongTravailData;
import com.thelongtravail.equipment.TravailCurios;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;


public final class UnderworldItems {
    public static ItemStack equipped(Player p, boolean ring) {
        if (!(ring ? ModRegistry.THOUSAND_YEARS : ModRegistry.BOOK_OF_DEAD).isBound())
            return ItemStack.EMPTY;
        if (TravailCurios.stack(p).isEmpty()) return ItemStack.EMPTY;
        if (!ring)
            return p instanceof ServerPlayer sp
                    ? com.thelongtravail.api.CarryingApi.findStack(
                            sp, ModRegistry.BOOK_OF_DEAD.get(), stack -> !consumed(p, stack))
                    : ItemStack.EMPTY;
        return CurioLookup.findFunctional(
                        p,
                        ModRegistry.THOUSAND_YEARS.get(),
                        r ->
                                AccessoryEquipRules.matchesSlot(r.slotContext(), "ring")
                                        && !consumed(p, r.stack()))
                .map(r -> r.stack())
                .orElse(ItemStack.EMPTY);
    }

    public static boolean consumed(Player p, ItemStack s) {
        return s.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)
                && ItemCustomData.read(s).hasUUID(UnderworldLedger.BOOK_ID)
                && p instanceof ServerPlayer sp
                && UnderworldLedger.get(sp.server).consumed(s);
    }

    public static boolean seesUndead(LivingEntity attacker) {
        return com.thelongtravail.integration.MaidIntegration.seesUndead(attacker)
                || attacker instanceof Player p
                        && !equipped(p, true).isEmpty()
                        && LongTravailData.hasWitness(
                                TravailCurios.stack(p), TravailAspect.UNDERWORLD);
    }

    public static boolean seesTargetAsUndead(LivingEntity attacker, LivingEntity target) {
        return target.getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD) || attacker != target && seesUndead(attacker);
    }

    public static double bonus(LivingEntity target, DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer p)
                || equipped(p, true).isEmpty()
                || LongTravailData.hasWitness(TravailCurios.stack(p), TravailAspect.UNDERWORLD))
            return 0;
        var effect = target.getEffect(MobEffects.WITHER);
        return effect == null
                ? 0
                : ((double) effect.getAmplifier() + 1) * UnderworldItemsConfig.WITHER_BONUS.get();
    }

    private UnderworldItems() {}
}
