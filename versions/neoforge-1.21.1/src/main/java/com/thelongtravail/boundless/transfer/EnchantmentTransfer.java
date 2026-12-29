package com.thelongtravail.boundless.transfer;

import com.thelongtravail.text.ActionMessages;
import net.minecraft.core.registries.BuiltInRegistries;
import com.thelongtravail.common.RuntimeFailures;
import com.thelongtravail.item.AncientStrangeTalesItem;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

// 在单件副本上计算附魔转移，合成输入保持不变。
public final class EnchantmentTransfer {
    private EnchantmentTransfer() {}

    public enum Filter {
        ALL,
        NON_CURSE,
        CURSE;

        boolean accepts(Holder<Enchantment> enchantment) {
            return this == ALL || enchantment.is(EnchantmentTags.CURSE) == (this == CURSE);
        }
    }

    public record Result(ItemStack source, ItemStack target) {}

    // 同一次合成共享材料资格，不按附魔数量扣除。
    public record Materials(boolean echoShard, boolean glowInkSac, boolean netherStar, boolean dragonHead) {
        public static final Materials NONE = new Materials(false, false, false, false);

        boolean permits(int source, int target) {
            long difference = Math.abs((long) source - target);
            return difference <= 10 || echoShard && glowInkSac && (difference <= 100 || netherStar && dragonHead);
        }
    }

    public record Failure(Holder<Enchantment> enchantment, Holder<Enchantment> other, String stage) {
        public Component message() {
            if (enchantment == null)
                return ActionMessages.text("message.the_long_travail.transfer.failed");
            var names = name(enchantment);
            if (other != null) names.append(" / ").append(name(other));
            return ActionMessages.text("message.the_long_travail.transfer.enchantment_failed", names);
        }

        private static MutableComponent name(Holder<Enchantment> enchantment) {
            return enchantment.value().description().copy();
        }

        @Override
        public String toString() {
            String ids = enchantment == null ? null : id(enchantment);
            if (other != null) ids += " / " + id(other);
            return "Failure[enchantment=" + ids + ", stage=" + stage + "]";
        }
    }

    public record Evaluation(Result result, Failure failure) {}

    private static final class CallbackFailure extends RuntimeException {
        final Failure detail;

        CallbackFailure(Failure detail, RuntimeException cause) {
            super(cause);
            this.detail = detail;
        }
    }

    private static String id(Holder<Enchantment> enchantment) {
        return enchantment.getRegisteredName();
    }

    private static boolean callback(
            Holder<Enchantment> enchantment, Holder<Enchantment> other, String stage, BooleanSupplier action) {
        try {
            return action.getAsBoolean();
        } catch (RuntimeException failure) {
            throw new CallbackFailure(new Failure(enchantment, other, stage), failure);
        }
    }

    public static Evaluation evaluate(ItemStack source, ItemStack target, Filter filter) {
        return evaluate(source, target, filter, Materials.NONE);
    }

    public static Evaluation evaluate(
            ItemStack source, ItemStack target, Filter filter, Materials materials) {
        try {
            return new Evaluation(compute(source, target, filter, materials), null);
        } catch (RuntimeException failure) {
            Failure detail =
                    failure instanceof CallbackFailure callback
                            ? callback.detail
                            : new Failure(null, null, "transfer");
            RuntimeFailures.report(
                    "enchantment transfer "
                            + detail
                            + " source="
                            + (source == null
                                    ? "null"
                                    : BuiltInRegistries.ITEM.getKey(source.getItem()))
                            + " target="
                            + (target == null
                                    ? "null"
                                    : BuiltInRegistries.ITEM.getKey(target.getItem())),
                    failure);
            return new Evaluation(null, detail);
        }
    }

    public static ItemStack single(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setCount(1);
        return copy;
    }

    public static boolean isTales(ItemStack stack) {
        return stack.getItem() instanceof AncientStrangeTalesItem;
    }

    public static Result transfer(ItemStack source, ItemStack target, Filter filter) {
        return evaluate(source, target, filter).result();
    }

    private static Result compute(
            ItemStack source, ItemStack target, Filter filter, Materials materials) {
        if (source.isEmpty() || target.isEmpty() || (isTales(source) && isTales(target)))
            return null;
        var from = read(source);
        var to = read(target);
        if (from == null || to == null) return null;
        boolean book = isTales(target) || target.is(Items.BOOK) || target.is(Items.ENCHANTED_BOOK);
        boolean changed = false;
        var iterator = from.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            Holder<Enchantment> enchantment = entry.getKey();
            if (!callback(enchantment, null, "isCurse", () -> filter.accepts(enchantment)))
                continue;
            if (!book) {
                ItemStack candidate = target.copy();
                if (!callback(
                        enchantment, null, "canEnchant", () -> candidate.supportsEnchantment(enchantment)))
                    continue;
            }
            if (to.keySet().stream()
                    .anyMatch(
                            other ->
                                    other != enchantment
                                            && !callback(
                                                    enchantment,
                                                    other,
                                                    "isCompatibleWith",
                                                    () -> Enchantment.areCompatible(enchantment, other))))
                continue;
            int current = to.getOrDefault(enchantment, 0);
            int level = entry.getValue();
            if (current >= 255 || current > 0 && !materials.permits(level, current)) continue;
            int combined =
                    current == 0
                            ? Math.min(255, level)
                            : (int) Math.min(255L, Math.max((long) current, level) + 1);
            to.put(enchantment, combined);
            // 非标准来源超过255级时保留超出部分，避免静默丢失。
            if (level <= 255) iterator.remove();
            else entry.setValue(level - 255);
            changed = true;
        }
        if (!changed) return null;
        ItemStack sourceAfter = single(source);
        ItemStack targetAfter = single(target);
        if (target.is(Items.BOOK)) {
            targetAfter = new ItemStack(Items.ENCHANTED_BOOK);
            targetAfter.applyComponents(target.getComponentsPatch());
            targetAfter.remove(DataComponents.ENCHANTMENTS);
        }
        write(sourceAfter, from);
        write(targetAfter, to);
        return new Result(sourceAfter, targetAfter);
    }

    private static Map<Holder<Enchantment>, Integer> read(ItemStack stack) {
        Map<Holder<Enchantment>, Integer> result = new LinkedHashMap<>();
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet()) {
            if (entry.getIntValue() <= 0) return null;
            result.put(entry.getKey(), entry.getIntValue());
        }
        return result;
    }

    private static void write(ItemStack stack, Map<Holder<Enchantment>, Integer> entries) {
        var original = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        var updated = new ItemEnchantments.Mutable(original);
        for (var enchantment : original.keySet()) {
            if (!entries.containsKey(enchantment)) updated.set(enchantment, 0);
        }
        entries.forEach(updated::set);
        EnchantmentHelper.setEnchantments(stack, updated.toImmutable());
    }
}
