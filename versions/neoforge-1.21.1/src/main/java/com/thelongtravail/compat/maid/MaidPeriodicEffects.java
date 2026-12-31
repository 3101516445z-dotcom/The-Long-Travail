package com.thelongtravail.compat.maid;

import static com.thelongtravail.compat.maid.MaidAccess.identity;
import static com.thelongtravail.compat.maid.MaidAccessoryRules.crown;
import static com.thelongtravail.compat.maid.MaidAccessoryRules.eki;
import static com.thelongtravail.compat.maid.MaidAccessoryRules.has;
import static com.thelongtravail.compat.maid.MaidAccessoryRules.tokaido;
import static com.thelongtravail.compat.maid.MaidRuntimeState.state;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.thelongtravail.boundless.timestop.TimeStopManager;
import com.thelongtravail.compat.maid.MaidAccessoryRuntime.Phase;
import com.thelongtravail.config.FlourishingItemsConfig;
import com.thelongtravail.config.RainConfig;
import com.thelongtravail.flourishing.FloralCombat;
import com.thelongtravail.flourishing.Flower;
import com.thelongtravail.flourishing.FlowerData;
import com.thelongtravail.registry.ModRegistry;
import com.thelongtravail.runtime.attributes.GroundSpeed;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForgeMod;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Holder;

// 按固定顺序维护每个女仆的属性、治疗与冷却。
final class MaidPeriodicEffects {
    private static final String ID = MaidAccess.IDENTITY_KEY;
    private static final ResourceLocation
            HEALTH = ResourceLocation.fromNamespaceAndPath("the_long_travail", "maid_health"),
            ATTACK = ResourceLocation.fromNamespaceAndPath("the_long_travail", "maid_attack"),
            SWIM = ResourceLocation.fromNamespaceAndPath("the_long_travail", "maid_swim"),
            SPEED = ResourceLocation.fromNamespaceAndPath("the_long_travail", "maid_speed"),
            EKI_SPEED = ResourceLocation.fromNamespaceAndPath("the_long_travail", "maid_eki_speed");

    private static void attribute(
            EntityMaid m, Holder<Attribute> attribute, ResourceLocation id, double value) {
        var instance = m.getAttribute(attribute);
        if (instance == null) return;
        var old = instance.getModifier(id);
        if (old != null && Double.compare(old.amount(), value) == 0) return;
        if (old != null) instance.removeModifier(id);
        if (value > 0)
            instance.addTransientModifier(
                    new AttributeModifier(
                            id, value, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        if (attribute == Attributes.MAX_HEALTH && old != null)
            com.thelongtravail.compat.maidspell.MaidSpellHealth.clampAfterModifierRemoval(m);
    }

    public static void tick(EntityMaid m) {
        float previousMax = m.getMaxHealth();
        com.thelongtravail.valley.Phosphophyllite.tick(m);
        if (m.getMaxHealth() < previousMax)
            com.thelongtravail.compat.maidspell.MaidSpellHealth.clampAfterModifierRemoval(m);
        com.thelongtravail.abyss.MidnightLafite.clear(m);
        var s = state(m);
        com.thelongtravail.farreach.DonQuixoteState.tick(m);
        com.thelongtravail.abyss.holiday.SeaSaltHoliday.tick(m);
        var crown = crown(m);
        com.thelongtravail.flourishing.FloralPassives.tick(m, crown);
        attribute(m, Attributes.MAX_HEALTH, HEALTH, FloralCombat.value(crown, Flower.PEONY));
        // 放出时先读生命值，再恢复临时饰品属性。只补回被旧上限截断的部分。
        if (s.storedHealth > previousMax
                && m.getHealth() == previousMax
                && m.getMaxHealth() > previousMax)
            m.setHealth(Math.min(s.storedHealth, m.getMaxHealth()));
        s.storedHealth = 0;
        attribute(
                m, Attributes.ATTACK_SPEED, ATTACK, FloralCombat.value(crown, Flower.ORANGE_TULIP));
        attribute(m, NeoForgeMod.SWIM_SPEED, SWIM, FloralCombat.value(crown, Flower.BLUE_ORCHID));
        GroundSpeed.update(m, SPEED, FloralCombat.crownMovementBonus(m, crown));
        GroundSpeed.update(m, EKI_SPEED, eki(m) == Phase.MALICE ? RainConfig.SPEED.get() : 0);
        if (!has(m, ModRegistry.SWORD_AND_LANTERN)) MaidLanternCombat.forget(m);
        else
            for (var effect :
                    java.util.List.of(
                            MobEffects.BLINDNESS, MobEffects.DARKNESS, MobEffects.CONFUSION))
                if (m.hasEffect(effect)) m.removeEffect(effect);
        com.thelongtravail.underworld.Kagotsurube.refresh(m);
        if (TimeStopManager.frozen(m)) return;
        com.thelongtravail.farreach.SunChaser.maintain(m);
        if (FlowerData.active(crown, Flower.OXEYE_DAISY)) {
            if (++s.heal
                    >= FlourishingItemsConfig.ticks(
                            FlourishingItemsConfig.extra(Flower.OXEYE_DAISY, "intervalSeconds"))) {
                s.heal = 0;
                if (m.getHealth() < m.getMaxHealth())
                    m.heal((float) FlourishingItemsConfig.value(Flower.OXEYE_DAISY));
            }
        } else s.heal = 0;
        if (tokaido(m)) {
            if (++s.rainHeal >= RainConfig.ticks(RainConfig.HEAL_SECONDS.get())) {
                s.rainHeal = 0;
                if (m.getHealth() < m.getMaxHealth() && RainConfig.HEAL.get() > 0)
                    m.heal(RainConfig.HEAL.get().floatValue());
            }
        } else s.rainHeal = 0;
        var persistent = m.getPersistentData();
        if (!persistent.hasUUID(ID)) return;
        var cooldownLedger = MaidAccessoryLedger.get(m.getServer());
        var data = cooldownLedger.find(persistent.getUUID(ID));
        if (data == null) return;
        boolean dirty = false;
        if (data.getInt("StarCooldown") > 0 && !TimeStopManager.locked(identity(m))) {
            data.putInt("StarCooldown", data.getInt("StarCooldown") - 1);
            dirty = true;
        }
        if (data.getInt("StarInterval") > 0) {
            data.putInt("StarInterval", data.getInt("StarInterval") - 1);
            dirty = true;
        }
        if (data.getInt("StarReceivedInterval") > 0) {
            data.putInt("StarReceivedInterval", data.getInt("StarReceivedInterval") - 1);
            dirty = true;
        }
        if (dirty) cooldownLedger.setDirty();
    }

    private MaidPeriodicEffects() {}
}
