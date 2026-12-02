package com.thelongtravail.runtime.effects;

import net.minecraft.world.entity.LivingEntity;

public final class OverflowHealing {
    private static final ThreadLocal<Request> CURRENT = new ThreadLocal<>();

    public static final class Request {
        final LivingEntity target;
        boolean claimed;
        public float overflow;

        Request(LivingEntity target) {
            this.target = target;
        }
    }

    public static void heal(LivingEntity target, float amount) {
        if (target.level().isClientSide
                || !target.isAlive()
                || !Float.isFinite(amount)
                || amount <= 0) return;
        Request previous = CURRENT.get();
        Request request = new Request(target);
        CURRENT.set(request);
        try {
            target.heal(amount);
        } finally {
            if (previous == null) CURRENT.remove();
            else CURRENT.set(previous);
        }
        if (target.isAlive() && request.overflow > 0) {
            addAbsorption(target, request.overflow);
        }
    }

    private static final net.minecraft.resources.ResourceLocation CAPACITY =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("the_long_travail", "granted_absorption");

    public static void addAbsorption(LivingEntity target, float amount) {
        var capacity = target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_ABSORPTION);
        if (capacity == null || !(amount > 0) || !Float.isFinite(amount)) return;
        float before = target.getAbsorptionAmount();
        var old = capacity.getModifier(CAPACITY);
        double owned = old == null ? 0 : old.amount();
        setCapacity(capacity, owned + amount);
        target.setAbsorptionAmount((float) Math.min(Float.MAX_VALUE, (double) before + amount));
        setCapacity(capacity, owned + Math.max(0, target.getAbsorptionAmount() - before));
    }

    public static void spent(LivingEntity target, float loss) {
        if (!(loss > 0)) return;
        var capacity = target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_ABSORPTION);
        var old = capacity == null ? null : capacity.getModifier(CAPACITY);
        if (old != null) setCapacity(capacity, Math.max(0, old.amount() - loss));
    }

    private static void setCapacity(net.minecraft.world.entity.ai.attributes.AttributeInstance capacity, double amount) {
        if (amount <= 0) capacity.removeModifier(CAPACITY);
        else capacity.addOrReplacePermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                CAPACITY, amount, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
    }

    public static Request claim(LivingEntity target) {
        Request request = CURRENT.get();
        if (request == null || request.target != target || request.claimed) return null;
        request.claimed = true;
        return request;
    }

    private OverflowHealing() {}
}
