package com.thelongtravail.flourishing;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public final class FloralPassives {
    private static final ResourceLocation GRAVITY = ResourceLocation.fromNamespaceAndPath("the_long_travail", "spring_flower_gravity"),
            KNOCKBACK = ResourceLocation.fromNamespaceAndPath("the_long_travail", "spring_flower_knockback"),
            BLOCK_REACH = ResourceLocation.fromNamespaceAndPath("the_long_travail", "spring_flower_block_reach"),
            ENTITY_REACH = ResourceLocation.fromNamespaceAndPath("the_long_travail", "spring_flower_entity_reach"),
            TOUGHNESS = ResourceLocation.fromNamespaceAndPath("the_long_travail", "spring_flower_toughness");

    public static void tick(LivingEntity entity, ItemStack crown) {
        if (!entity.isAlive() || entity.isSpectator()) crown = ItemStack.EMPTY;
        modifier(
                entity,
                Attributes.GRAVITY,
                GRAVITY,
                -FloralCombat.value(crown, Flower.CHERRY_LEAVES),
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(
                entity,
                Attributes.KNOCKBACK_RESISTANCE,
                KNOCKBACK,
                FloralCombat.value(crown, Flower.FLOWERING_AZALEA),
                AttributeModifier.Operation.ADD_VALUE);
        modifier(
                entity,
                Attributes.ARMOR_TOUGHNESS,
                TOUGHNESS,
                FloralCombat.value(crown, Flower.FLOWERING_AZALEA_LEAVES),
                AttributeModifier.Operation.ADD_VALUE);
        double reach = FloralCombat.value(crown, Flower.CHORUS_FLOWER);
        modifier(
                entity,
                Attributes.BLOCK_INTERACTION_RANGE,
                BLOCK_REACH,
                reach,
                AttributeModifier.Operation.ADD_VALUE);
        modifier(
                entity,
                Attributes.ENTITY_INTERACTION_RANGE,
                ENTITY_REACH,
                reach,
                AttributeModifier.Operation.ADD_VALUE);
    }

    private static void modifier(
            LivingEntity entity,
            net.minecraft.core.Holder<Attribute> attribute,
            ResourceLocation id,
            double amount,
            AttributeModifier.Operation operation) {
        var instance = entity.getAttribute(attribute);
        if (instance == null) return;
        var old = instance.getModifier(id);
        if (old != null && old.amount() == amount && old.operation() == operation) return;
        if (old != null) instance.removeModifier(id);
        if (amount != 0)
            instance.addTransientModifier(
                    new AttributeModifier(id, amount, operation));
    }

    public static MobEffectInstance shorten(LivingEntity target, MobEffectInstance incoming) {
        if (target.level().isClientSide
                || !target.isAlive()
                || target.isSpectator()
                || incoming.getEffect().value().getCategory() != MobEffectCategory.HARMFUL
                || incoming.getEffect().value().isInstantenous()) return incoming;
        ItemStack crown =
                target instanceof ServerPlayer player
                        ? Affection.equipped(player, true)
                        : com.thelongtravail.integration.MaidIntegration.springCrown(target);
        double reduction = FloralCombat.value(crown, Flower.SPORE_BLOSSOM);
        if (reduction <= 0) return incoming;
        return com.thelongtravail.runtime.effects.EffectCopies.shortened(incoming, 1 - reduction);
    }

    private FloralPassives() {}
}
