package com.thelongtravail.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.util.*;

public final class AttributeModifierSet {
    // 固定来源由调用方持有，避免不同饰品交替更新时重复计算同一个 UUID。
    public static final class Source {
        private final ResourceLocation key;
        private final String name;
        private final UUID id;

        public Source(ResourceLocation key) {
            this.key = Objects.requireNonNull(key);
            this.name = key.toString();
            this.id = UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static volatile Source lastSource;

    private static Source source(ResourceLocation key) {
        Source cached = lastSource;
        if (cached != null && cached.key.equals(key)) return cached;
        Source resolved = new Source(key);
        lastSource = resolved;
        return resolved;
    }

    public record Modifier(double amount, AttributeModifier.Operation operation) {
        public Modifier {
            if (!Double.isFinite(amount)) throw new IllegalArgumentException("Non-finite modifier");
            Objects.requireNonNull(operation);
        }
    }

    public static void reconcile(
            LivingEntity entity, ResourceLocation source, double amount, Set<String> excluded) {
        reconcile(entity, source(source), amount, excluded);
    }

    public static void reconcile(
            LivingEntity entity, Source source, double amount, Set<String> excluded) {
        UUID id = source.id;
        String name = source.name;
        Modifier bonus =
                Double.isFinite(amount) && amount != 0
                        ? new Modifier(amount, AttributeModifier.Operation.MULTIPLY_TOTAL)
                        : null;
        boolean healthReduced = false;
        for (Attribute attribute : ForgeRegistries.ATTRIBUTES.getValues()) {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance == null) continue;
            Modifier wanted = null;
            // 移速汇总值仅接收显式来源，避免全属性加成在基础移速和汇总值上重复生效。
            if (bonus != null
                    && attribute
                            != com.thelongtravail.registry.ModAttributes.GROUND_SPEED_BONUS.get()) {
                var key = ForgeRegistries.ATTRIBUTES.getKey(attribute);
                if (key != null && !excluded.contains(key.toString())) wanted = bonus;
            }
            healthReduced |= reconcile(instance, attribute, name, id, wanted);
        }
        if (healthReduced && entity.getHealth() > entity.getMaxHealth())
            entity.setHealth(entity.getMaxHealth());
    }

    public static void reconcile(
            LivingEntity entity, ResourceLocation source, Map<Attribute, Modifier> desired) {
        reconcile(entity, source(source), desired);
    }

    public static void reconcile(
            LivingEntity entity, Source source, Map<Attribute, Modifier> desired) {
        UUID id = source.id;
        String name = source.name;
        boolean healthReduced = false;
        for (Attribute attribute : ForgeRegistries.ATTRIBUTES.getValues()) {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance == null) continue;
            healthReduced |= reconcile(instance, attribute, name, id, desired.get(attribute));
        }
        if (healthReduced && entity.getHealth() > entity.getMaxHealth())
            entity.setHealth(entity.getMaxHealth());
    }

    private static boolean reconcile(
            AttributeInstance instance,
            Attribute attribute,
            String name,
            UUID id,
            Modifier wanted) {
        boolean health = attribute == Attributes.MAX_HEALTH;
        double before = health ? instance.getValue() : 0;
        update(
                instance,
                id,
                name,
                wanted == null ? 0 : wanted.amount(),
                wanted == null ? null : wanted.operation());
        return health && instance.getValue() < before;
    }

    // 运算类型为空时移除此来源；返回值表示旧修饰符是否被移除或替换。
    public static boolean update(
            AttributeInstance instance,
            UUID id,
            String name,
            double amount,
            AttributeModifier.Operation operation) {
        if (instance == null) return false;
        var old = instance.getModifier(id);
        if (old != null) {
            if (old.getAmount() == amount && old.getOperation() == operation) return false;
            instance.removeModifier(id);
        }
        if (operation != null)
            instance.addTransientModifier(new AttributeModifier(id, name, amount, operation));
        return old != null;
    }

    public static void clear(LivingEntity entity, ResourceLocation source) {
        reconcile(entity, source, Map.of());
    }

    public static void clear(LivingEntity entity, Source source) {
        reconcile(entity, source, Map.of());
    }

    private AttributeModifierSet() {}
}
