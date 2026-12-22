package com.thelongtravail.mixin.attributes;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.thelongtravail.runtime.attributes.FinalAttributes;
import java.util.Arrays;
import java.util.function.DoubleSupplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AttributeInstance.class)
public abstract class FinalAttributeMixin implements FinalAttributes {
    @Unique private Contribution[] travail$contributions;

    @Override
    public void travail$bind(ResourceLocation source, Operation operation, DoubleSupplier amount) {
        var entry = new Contribution(source, operation, amount);
        if (travail$contributions == null) {
            travail$contributions = new Contribution[] {entry};
            return;
        }
        for (int i = 0; i < travail$contributions.length; i++) {
            if (travail$contributions[i].source().equals(source)) {
                travail$contributions[i] = entry;
                return;
            }
        }
        int size = travail$contributions.length;
        travail$contributions = Arrays.copyOf(travail$contributions, size + 1);
        travail$contributions[size] = entry;
    }

    @WrapMethod(method = "getValue")
    private double travail$finalValue(
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Double> original) {
        double base = original.call();
        if (travail$contributions == null) return base;
        double add = 0;
        double floor = Double.NEGATIVE_INFINITY;
        for (var entry : travail$contributions) {
            double value = entry.amount().getAsDouble();
            if (entry.operation() == Operation.ADD) add += value;
            else floor = Math.max(floor, value);
        }
        double adjusted = Math.max(base + add, floor);
        if (adjusted == base) return base;
        var instance = (AttributeInstance) (Object) this;
        return instance.getAttribute().value().sanitizeValue(adjusted);
    }
}
