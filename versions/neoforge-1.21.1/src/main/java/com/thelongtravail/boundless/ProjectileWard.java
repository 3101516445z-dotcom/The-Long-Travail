package com.thelongtravail.boundless;

import com.thelongtravail.config.Ability;
import com.thelongtravail.TravailAspect;
import com.thelongtravail.equipment.TravailCurios;
import com.thelongtravail.journey.LongTravailData;
import com.thelongtravail.mixin.boundless.LorentzArrowAccessor;
import com.thelongtravail.mixin.timestop.TimeStopProjectileAccessor;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.UUID;

@EventBusSubscriber(modid = "the_long_travail")
public final class ProjectileWard {
    private static final double RADIUS = 3;

    public static void scan(ServerPlayer wearer) {
        if (!Ability.ward.enabled()) return;
        for (Projectile shot :
                wearer.level()
                        .getEntitiesOfClass(
                                Projectile.class,
                                wearer.getBoundingBox().inflate(RADIUS),
                                p -> p.distanceToSqr(wearer) <= RADIUS * RADIUS))
            intercept(wearer, shot);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void impact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof ServerPlayer wearer)) return;
        var diary = TravailCurios.stack(wearer);
        if (Ability.ward.enabled()
                && !diary.isEmpty()
                && LongTravailData.hasWitness(diary, TravailAspect.BOUNDLESS)
                && intercept(wearer, event.getProjectile())) event.setCanceled(true);
    }

    private static boolean intercept(ServerPlayer wearer, Projectile shot) {
        if (shot.isRemoved()
                || shot instanceof AbstractArrow arrow
                        && ((LorentzArrowAccessor) arrow).travail$inGround()) return false;
        if (friendly(wearer, shot)) return false;
        shot.discard();
        return true;
    }

    private static boolean friendlyId(ServerPlayer wearer, UUID id) {
        if (id != null) {
            if (wearer.getUUID().equals(id)) return true;
            ServerPlayer other = wearer.server.getPlayerList().getPlayer(id);
            return (other != null && wearer.isAlliedTo(other))
                    || com.thelongtravail.compat.ftbteams.FtbTeamsCompat.projectileAlly(wearer, id);
        }
        return false;
    }

    private static boolean friendly(ServerPlayer wearer, Entity entity) {
        for (int depth = 0; entity != null && depth < 16; depth++) {
            if (entity instanceof Player player)
                return player == wearer
                        || wearer.isAlliedTo(player)
                        || com.thelongtravail.compat.ftbteams.FtbTeamsCompat.projectileAlly(
                                wearer, player.getUUID());
            if (entity instanceof Projectile shot) {
                entity = shot.getOwner();
                if (entity == null)
                    return friendlyId(
                            wearer, ((TimeStopProjectileAccessor) shot).travail$ownerUUID());
            } else if (entity instanceof OwnableEntity pet) {
                entity = pet.getOwner();
                if (entity == null) return friendlyId(wearer, pet.getOwnerUUID());
            } else if (net.neoforged.fml.ModList.get().isLoaded("irons_spellbooks")) {
                entity = com.thelongtravail.compat.ironsspellbooks.SummonOwner.get(entity);
            } else {
                return false;
            }
        }
        return false;
    }

    private ProjectileWard() {}
}
