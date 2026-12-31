package com.thelongtravail.compat.ironsspellbooks;

import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import io.redspace.skillcasting.summon.ISummon;

import net.minecraft.world.entity.Entity;

public final class SummonOwner {
    public static Entity get(Entity entity) {
        if (DelayCasting.MODERN) return entity instanceof ISummon summon ? summon.getSummoner() : null;
        return entity instanceof IMagicSummon summon ? summon.getSummoner() : null;
    }

    private SummonOwner() {}
}
