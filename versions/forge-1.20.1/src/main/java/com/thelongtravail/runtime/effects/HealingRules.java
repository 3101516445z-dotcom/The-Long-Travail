package com.thelongtravail.runtime.effects;

import com.thelongtravail.config.Ability;
import com.thelongtravail.farreach.SunChaser;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "the_long_travail")
public final class HealingRules {
    // 汇总业务禁疗条件；仅控制正常治疗事件，不拦截直接 setHealth 增加生命值。
    public static boolean blocked(LivingEntity target) {
        return !target.level().isClientSide
                && (SunChaser.suppressed(target)
                        || Ability.heatHealing.enabled()
                                && com.thelongtravail.underworld.UnderworldMalice.active(target));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void heal(LivingHealEvent event) {
        if (blocked(event.getEntity())) event.setCanceled(true);
    }

    private HealingRules() {}
}
