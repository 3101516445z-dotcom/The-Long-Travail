package com.thelongtravail.underworld;

import com.thelongtravail.combat.DamageActors;
import com.thelongtravail.item.WuchangItem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "the_long_travail")
public final class SoulCollection {
    public static Vec3 destination(LivingEntity target, DamageSource source) {
        if (!SoulBannerKills.eligible(target)) return null;
        var actor = DamageActors.wearer(source);
        if (actor == null || actor == target || !actor.isAlive() || actor.level() != target.level())
            return null;
        var stack = Wuchang.equipped(actor);
        return !stack.isEmpty() && WuchangItem.collecting(stack) ? actor.position() : null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void drops(LivingDropsEvent event) {
        if (event.getDrops().isEmpty()) return;
        Vec3 pos = destination(event.getEntity(), event.getSource());
        if (pos != null) event.getDrops().forEach(drop -> drop.setPos(pos.x, pos.y, pos.z));
    }

    private SoulCollection() {}
}
