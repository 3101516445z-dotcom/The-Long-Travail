package com.thelongtravail.combat;

import com.thelongtravail.TravailAspect;
import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.integration.MaidIntegration;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.HashSet;
import java.util.UUID;

public final class DamageActors {
    // 仅认定出手的玩家或女仆，和下方追溯宠物主人的 wearer 区分。
    public static LivingEntity attacker(DamageSource source) {
        return source.getEntity() instanceof ServerPlayer player
                ? player
                : MaidIntegration.damageActor(source);
    }

    public static TravailStateApi.AspectState phase(LivingEntity actor, TravailAspect aspect) {
        return actor instanceof Player player
                ? TravailStateApi.state(player, aspect)
                : MaidIntegration.phase(actor, aspect);
    }

    public static boolean arrowTarget(LivingEntity shooter, LivingEntity target) {
        if (shooter == target
                || !target.isAlive()
                || target.isRemoved()
                || shooter.isAlliedTo(target)
                || target.isAlliedTo(shooter)) return false;
        UUID ownerId =
                shooter instanceof ServerPlayer p
                        ? p.getUUID()
                        : MaidIntegration.ownerId(shooter);
        if (target instanceof Player p) {
            var server = shooter.getServer();
            ServerPlayer owner = shooter instanceof ServerPlayer player ? player
                    : server == null || ownerId == null ? null : server.getPlayerList().getPlayer(ownerId);
            return !p.isSpectator()
                    && MaidIntegration.canHarm(shooter, p)
                    && (owner == null
                            || !com.thelongtravail.compat.ftbteams.FtbTeamsCompat.lanternTeammates(
                                    owner, p));
        }
        return !(target instanceof TamableAnimal pet)
                || pet.getOwnerUUID() == null || !pet.getOwnerUUID().equals(ownerId);
    }

    // 繁茂沿用追溯到玩家的规则；独立佩戴饰品的女仆自行结算。
    public static ServerPlayer player(Entity source) {
        return resolve(source, false) instanceof ServerPlayer player ? player : null;
    }

    public static LivingEntity wearer(DamageSource source) {
        LivingEntity actor = resolve(source.getEntity(), true);
        return actor != null ? actor : resolve(source.getDirectEntity(), true);
    }

    private static LivingEntity resolve(Entity entity, boolean includeMaids) {
        HashSet<UUID> visited = null;
        while (entity != null) {
            if (entity instanceof ServerPlayer player) return player;
            if (includeMaids && entity instanceof LivingEntity living && MaidIntegration.isMaid(living))
                return living;
            if (!(entity instanceof Projectile || entity instanceof OwnableEntity)) break;
            if (visited == null) visited = new HashSet<>();
            if (!visited.add(entity.getUUID()) || visited.size() >= 16) break;
            entity = entity instanceof Projectile shot ? shot.getOwner() : ((OwnableEntity) entity).getOwner();
        }
        return null;
    }

    private DamageActors() {}
}
