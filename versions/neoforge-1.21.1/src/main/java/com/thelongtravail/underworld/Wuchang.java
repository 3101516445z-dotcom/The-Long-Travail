package com.thelongtravail.underworld;

import com.thelongtravail.TravailAspect;
import com.thelongtravail.api.TravailStateApi.AspectState;
import com.thelongtravail.combat.DamageActors;
import com.thelongtravail.combat.DamageActors;
import com.thelongtravail.config.WuchangConfig;
import com.thelongtravail.equipment.AccessoryEquipRules;
import com.thelongtravail.registry.ModRegistry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class Wuchang {
    private static final String UNTIL = "the_long_travail:wuchang_suppression_until";

    static ItemStack equipped(LivingEntity actor) {
        return AccessoryEquipRules.equippedStack(actor, ModRegistry.WUCHANG, "head");
    }

    public record Hit(LivingEntity actor, ItemStack stack, AspectState phase, int looting) {
        public double bonus() {
            return looting * WuchangConfig.DAMAGE.get();
        }

        public void confirmed(LivingEntity target, DamageSource source) {
            if (phase == AspectState.MALICE) {
                WuchangTreasure.tryAward(actor, stack, target, source, looting);
            } else if (!target.isSpectator() && !(target instanceof Player p && p.isCreative())) {
                int ticks = (int) Math.ceil(WuchangConfig.SECONDS.get() * 20);
                if (ticks > 0) target.getPersistentData().putLong(UNTIL, target.level().getGameTime() + ticks);
            }
        }
    }

    public static Hit snapshot(LivingEntity target, DamageSource source) {
        var actor = DamageActors.wearer(source);
        if (actor == null || actor == target) return null;
        var stack = equipped(actor);
        if (stack.isEmpty()) return null;
        var phase = DamageActors.phase(actor, TravailAspect.UNDERWORLD);
        if (phase == AspectState.INACTIVE) return null;
        int looting = 0;
        if (phase == AspectState.MALICE) {
            var enchantments = actor.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            looting = EnchantmentHelper.getEnchantmentLevel(
                    enchantments.getOrThrow(Enchantments.LOOTING), actor);
        }
        return new Hit(actor, stack, phase, Math.max(0, looting));
    }

    public static boolean suppressed(LivingEntity target) {
        var data = target.getPersistentData();
        long until = data.getLong(UNTIL);
        if (until == 0) return false;
        if (target.isAlive() && until > target.level().getGameTime()) return true;
        data.remove(UNTIL);
        return false;
    }

    private Wuchang() {}
}
