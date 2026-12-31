package com.thelongtravail.boundless.timestop;

import com.thelongtravail.common.EntityOwners;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import java.util.*;

public final class TimeStopExemptions {
    // 无法确认关系时返回空 Optional；调用者须在创建区域和设置释放冷却前取消本次操作。
    public static Optional<Set<UUID>> snapshot(ServerPlayer p) {
        Set<UUID> out = new HashSet<>();
        out.add(p.getUUID());
        for (ServerPlayer other : p.server.getPlayerList().getPlayers()) {
            boolean same = p.getTeam() != null && p.getTeam().isAlliedTo(other.getTeam());
            if (!same) {
                var relation =
                        com.thelongtravail.compat.ftbteams.FtbTeamsCompat.relationship(p, other);
                if (relation
                        == com.thelongtravail.compat.ftbteams.FtbTeamsCompat.Relationship
                                .UNAVAILABLE) return Optional.empty();
                same =
                        relation
                                == com.thelongtravail.compat.ftbteams.FtbTeamsCompat.Relationship
                                        .SAME;
            }
            if (same) out.add(other.getUUID());
        }
        var members = com.thelongtravail.compat.ftbteams.FtbTeamsCompat.timeStopMembers(p);
        if (members.isEmpty()) return Optional.empty();
        out.addAll(members.get());
        return Optional.of(Set.copyOf(out));
    }

    public static boolean exempt(Entity e, Set<UUID> allies) {
        if (!com.thelongtravail.config.ModeEffectRules.STAR_FREEZE.applies(e)) return true;
        if (allies.contains(e.getUUID())) return true;
        UUID owner = EntityOwners.owner(e);
        return owner != null && allies.contains(owner);
    }

    private TimeStopExemptions() {}
}
