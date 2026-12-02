package com.thelongtravail.common;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;



import java.util.*;

public final class AttributeModifierSet {
    public record Modifier(double amount, AttributeModifier.Operation operation) {
        public Modifier {
            if (!Double.isFinite(amount)) throw new IllegalArgumentException("Non-finite modifier");
            Objects.requireNonNull(operation);
        }
    }


    public static void reconcile(
            LivingEntity entity, ResourceLocation source, double amount, Set<String> excluded) {
        Modifier bonus =
                Double.isFinite(amount) && amount != 0
                        ? new Modifier(amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                        : null;
        boolean healthReduced = false;
        for (var attribute : BuiltInRegistries.ATTRIBUTE.holders().toList()) {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance == null) continue;
            Modifier wanted = null;
            // 移速汇总值仅接收显式来源，避免全属性加成在基础移速和汇总值上重复生效。
            if (bonus != null
                    && attribute.value()
                            != com.thelongtravail.registry.ModAttributes.GROUND_SPEED_BONUS.get()) {
                var key = attribute.key().location();
                if (key != null && !excluded.contains(key.toString())) wanted = bonus;
            }
            healthReduced |= reconcile(instance, attribute, source, wanted);
        }
        if (healthReduced && entity.getHealth() > entity.getMaxHealth())
            entity.setHealth(entity.getMaxHealth());
    }


    public static void reconcile(
            LivingEntity entity, ResourceLocation source, Map<Attribute, Modifier> desired) {
        boolean healthReduced = false;
        for (var attribute : BuiltInRegistries.ATTRIBUTE.holders().toList()) {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance == null) continue;
            healthReduced |= reconcile(instance, attribute, source, desired.get(attribute.value()));
        }
        if (healthReduced && entity.getHealth() > entity.getMaxHealth())
            entity.setHealth(entity.getMaxHealth());
    }

    private static boolean reconcile(
            AttributeInstance instance,
            net.minecraft.core.Holder<Attribute> attribute,
            ResourceLocation source,
            Modifier wanted) {
        var old = instance.getModifier(source);
        if (wanted == null && old == null) return false;
        if (wanted != null
                && old != null
                && old.amount() == wanted.amount()
                && old.operation() == wanted.operation()) return false;
        double before = instance.getValue();
        if (old != null) instance.removeModifier(source);
        if (wanted != null)
            instance.addTransientModifier(
                    new AttributeModifier(
                            source, wanted.amount(), wanted.operation()));
        return attribute == Attributes.MAX_HEALTH && instance.getValue() < before;
    }

    public static void clear(LivingEntity entity, ResourceLocation source) {
        reconcile(entity, source, Map.of());
    }

    private AttributeModifierSet() {}
}
