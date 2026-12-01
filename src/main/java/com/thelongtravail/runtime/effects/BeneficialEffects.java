package com.thelongtravail.runtime.effects;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

import java.util.List;

public final class BeneficialEffects {
    public static List<MobEffect> current(ServerPlayer player) {
        return player.getActiveEffects().stream()
                .filter(
                        instance ->
                                instance.getEffect().getCategory() == MobEffectCategory.BENEFICIAL)
                .map(instance -> instance.getEffect())
                .distinct()
                .toList();
    }

    public static void removeRandom(ServerPlayer player, boolean malice) {
        List<MobEffect> effects = current(player);
        if (!effects.isEmpty())
            EffectChanges.remove(
                    player, effects.get(player.getRandom().nextInt(effects.size())), malice);
    }

    public static void removeAll(ServerPlayer player, boolean malice) {
        current(player).forEach(effect -> EffectChanges.remove(player, effect, malice));
    }

    private BeneficialEffects() {}
}
