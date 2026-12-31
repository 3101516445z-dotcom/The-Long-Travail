package com.thelongtravail.common;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class EntityOwners {
    public static UUID owner(Entity e) {
        Set<UUID> seen = null;
        for (int depth = 0; e != null && depth < 16; depth++) {
            if (e instanceof net.minecraft.world.entity.player.Player) return e.getUUID();
            if (e instanceof net.minecraft.world.entity.animal.allay.Allay allay)
                return allay.getBrain()
                        .getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.LIKED_PLAYER)
                        .orElse(null);
            if (!(e instanceof OwnableEntity || e instanceof Projectile
                    || e instanceof net.minecraft.world.entity.projectile.EvokerFangs
                    || e instanceof LightningBolt)) return null;
            if (seen == null) seen = new HashSet<>();
            if (!seen.add(e.getUUID())) return null;
            if (e instanceof net.minecraft.world.entity.projectile.EvokerFangs fangs) {
                e = fangs.getOwner();
                continue;
            }
            if (e instanceof LightningBolt bolt) {
                e = bolt.getCause();
                continue;
            }
            if (e instanceof Projectile shot) {
                Entity next = shot.getOwner();
                if (next == null)
                    return ((com.thelongtravail.mixin.timestop.TimeStopProjectileAccessor)
                                    (Object) shot)
                            .travail$ownerUUID();
                e = next;
                continue;
            }
            if (!(e instanceof OwnableEntity owned)) return null;
            Entity next = owned.getOwner();
            if (next == null) return owned.getOwnerUUID();
            e = next;
        }
        return null;
    }

    private EntityOwners() {}
}
