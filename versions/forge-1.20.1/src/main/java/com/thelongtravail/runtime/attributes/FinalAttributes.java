package com.thelongtravail.runtime.attributes;

import java.util.function.DoubleSupplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

// 在常规属性修饰结算后处理额外加值和最低值。
public interface FinalAttributes {
    enum Operation {
        ADD,
        FLOOR
    }

    record Contribution(ResourceLocation source, Operation operation, DoubleSupplier amount) {}

    void travail$bind(ResourceLocation source, Operation operation, DoubleSupplier amount);

    static void bind(
            AttributeInstance attribute,
            ResourceLocation source,
            Operation operation,
            DoubleSupplier amount) {
        if (attribute != null)
            ((FinalAttributes) attribute).travail$bind(source, operation, amount);
    }
}
