package com.thelongtravail.mixin.attributes;

import com.thelongtravail.boundless.LittlePrince;
import com.thelongtravail.runtime.attributes.FinalAttributes;
import com.thelongtravail.runtime.attributes.WitnessAttributes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerWitnessAttributesMixin
        implements WitnessAttributes, LittlePrince.StepFloor {
    @Unique
    private static final EntityDataAccessor<Float> TRAVAIL_STEP =
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT);

    @Unique
    private static final EntityDataAccessor<Integer> TRAVAIL_HEALTH =
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.INT);

    @Unique
    private static final EntityDataAccessor<Float> TRAVAIL_THRESHOLD =
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT);

    @Unique
    private static final EntityDataAccessor<Float> TRAVAIL_ARMOR =
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT);

    @Unique
    private static final EntityDataAccessor<Float> TRAVAIL_TOUGHNESS =
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT);

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void travail$define(CallbackInfo ci) {
        ((Player) (Object) this).getEntityData().define(TRAVAIL_STEP, 0f);
        ((Player) (Object) this).getEntityData().define(TRAVAIL_HEALTH, 0);
        ((Player) (Object) this).getEntityData().define(TRAVAIL_THRESHOLD, 0f);
        ((Player) (Object) this).getEntityData().define(TRAVAIL_ARMOR, 0f);
        ((Player) (Object) this).getEntityData().define(TRAVAIL_TOUGHNESS, 0f);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void travail$bindAttributes(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        var data = player.getEntityData();
        var growth = new ResourceLocation("the_long_travail", "ageless_spring");
        var protection = new ResourceLocation("the_long_travail", "toward_death");
        FinalAttributes.bind(
                player.getAttribute(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get()),
                new ResourceLocation("the_long_travail", "little_prince_step"),
                FinalAttributes.Operation.FLOOR,
                () -> {
                    float target = data.get(TRAVAIL_STEP);
                    return target > 0 ? target - player.maxUpStep() : Double.NEGATIVE_INFINITY;
                });
        FinalAttributes.bind(
                player.getAttribute(Attributes.MAX_HEALTH),
                growth,
                FinalAttributes.Operation.ADD,
                () -> data.get(TRAVAIL_HEALTH));
        FinalAttributes.bind(
                player.getAttribute(Attributes.ARMOR),
                protection,
                FinalAttributes.Operation.FLOOR,
                () -> travail$floor(player, TRAVAIL_ARMOR));
        FinalAttributes.bind(
                player.getAttribute(Attributes.ARMOR_TOUGHNESS),
                protection,
                FinalAttributes.Operation.FLOOR,
                () -> travail$floor(player, TRAVAIL_TOUGHNESS));
    }

    @Override
    public void travail$setStepFloor(float height) {
        ((Player) (Object) this).getEntityData().set(TRAVAIL_STEP, height);
    }

    @Unique
    private static double travail$floor(Player player, EntityDataAccessor<Float> floor) {
        float threshold = player.getEntityData().get(TRAVAIL_THRESHOLD);
        return threshold > 0 && player.getHealth() < player.getMaxHealth() * threshold
                ? player.getEntityData().get(floor)
                : Double.NEGATIVE_INFINITY;
    }

    @Override
    public void travail$setWitnessAttributes(
            int health, float threshold, float armor, float toughness) {
        Player player = (Player) (Object) this;
        var data = player.getEntityData();
        int previous = data.get(TRAVAIL_HEALTH);
        if (previous != health) data.set(TRAVAIL_HEALTH, health);
        if (data.get(TRAVAIL_THRESHOLD) != threshold) data.set(TRAVAIL_THRESHOLD, threshold);
        if (data.get(TRAVAIL_ARMOR) != armor) data.set(TRAVAIL_ARMOR, armor);
        if (data.get(TRAVAIL_TOUGHNESS) != toughness) data.set(TRAVAIL_TOUGHNESS, toughness);
        if (previous > health && player.getHealth() > player.getMaxHealth())
            player.setHealth(player.getMaxHealth());
    }

    // 在原版按上限还原当前生命值前，先恢复上次生效的生命加成。
    @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
    private void travail$loadHealth(CompoundTag tag, CallbackInfo ci) {
        ((Player) (Object) this)
                .getEntityData()
                .set(TRAVAIL_HEALTH, Math.max(0, tag.getInt("LongTravailAppliedBiomeHealth")));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void travail$saveHealth(CompoundTag tag, CallbackInfo ci) {
        int health = ((Player) (Object) this).getEntityData().get(TRAVAIL_HEALTH);
        if (health > 0) tag.putInt("LongTravailAppliedBiomeHealth", health);
    }
}
