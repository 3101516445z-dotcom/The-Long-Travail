package com.thelongtravail.mixin.combat;

import com.thelongtravail.config.Ability;
import com.thelongtravail.api.TravailStateApi;
import com.thelongtravail.config.ModeEffectRules;
import com.thelongtravail.config.TravailConfig;
import com.thelongtravail.network.TooltipConfigSync;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class AttackChargeMixin {
    @Inject(method = "getCurrentItemAttackStrengthDelay", at = @At("RETURN"), cancellable = true)
    private void travail$chargeDelay(CallbackInfoReturnable<Float> cir) {
        Player player = (Player) (Object) this;
        if (!Ability.charge.enabled(player.level().isClientSide)
                || !ModeEffectRules.diaryApplies(player)
                || !TravailStateApi.hasAbyssMalice(player)) return;
        double reduction = TravailConfig.ABYSS_CHARGE_REDUCTION.get();
        if (player.level().isClientSide)
            reduction = TooltipConfigSync.decimal("abyss.attackChargeReduction", reduction);
        cir.setReturnValue((float) (cir.getReturnValueF() / (1 - reduction)));
    }
}
