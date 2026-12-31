package com.thelongtravail.abyss.holiday;

import com.thelongtravail.compat.goety.GoetyBrewCompat;
import com.thelongtravail.common.ItemCustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectCategory;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class HolidayCollection {
    private static final String KEY = "TravailHolidayEffects";
    private static final String GOOD = "Beneficial", BAD = "Harmful", OTHER = "Other";

    private static final List<String> GROUPS = List.of(GOOD, BAD, OTHER);

    // 仍按原始类别存储，名单变化不改写物品，每刻刷新只读取各组大小。
    private static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe();
    }

    private static Set<String> ids(ItemStack stack, String group) {
        var root = data(stack);
        return root != null && root.get(KEY) instanceof CompoundTag tag
                && tag.get(group) instanceof CompoundTag entries ? entries.getAllKeys() : Set.of();
    }

    static Stream<String> ids(ItemStack stack) {
        return GROUPS.stream().flatMap(key -> ids(stack, key).stream());
    }

    public static int total(ItemStack stack) {
        return ids(stack, GOOD).size() + ids(stack, BAD).size() + ids(stack, OTHER).size();
    }

    public static List<String> entries(ItemStack stack, MobEffectCategory category) {
        var pools = HolidayEffects.display();
        return ids(stack)
                .filter(id -> pools.category(id) == category)
                .sorted().toList();
    }

    // 预览、取出和返还各自只操作记录的副本。
    private final ItemStack brooch;
    private final CompoundTag tag;
    private final boolean removing;
    private int changes;

    HolidayCollection(ItemStack brooch, boolean removing) {
        this.removing = removing;
        this.brooch = brooch;
        var root = data(brooch);
        tag = root == null ? new CompoundTag() : root.getCompound(KEY).copy();
    }

    private void record(String group, String id) {
        for (var key : GROUPS) {
            if (!(tag.get(key) instanceof CompoundTag entries) || !entries.contains(id)) continue;
            if (removing) {
                entries.remove(id);
                if (entries.isEmpty()) tag.remove(key);
                changes++;
            }
            return;
        }
        if (removing) return;
        if (!tag.contains(group)) tag.put(group, new CompoundTag());
        tag.getCompound(group).putBoolean(id, true);
        changes++;
    }

    void clear() {
        changes = total(brooch);
        GROUPS.forEach(tag::remove);
    }

    int changes() {
        return changes;
    }

    boolean collect(ItemStack potion) {
        var item = BuiltInRegistries.ITEM.getKey(potion.getItem());
        boolean brew = GoetyBrewCompat.isBrew(item);
        if (!brew && !potion.is(Items.POTION) && !potion.is(Items.SPLASH_POTION)
                && !potion.is(Items.LINGERING_POTION)) return false;
        for (var instance : potion
                .getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()) {
            collect(instance);
        }
        if (brew) GoetyBrewCompat.collect(data(potion), this::collect,
                id -> record(OTHER, id));
        return true;
    }

    ItemStack result() {
        var output = brooch.copyWithCount(1);
        ItemCustomData.update(output, data -> {
            if (tag.isEmpty()) data.remove(KEY);
            else data.put(KEY, tag);
        });
        return output;
    }

    private void collect(MobEffectInstance instance) {
        var effect = instance.getEffect().value();
        var id = BuiltInRegistries.MOB_EFFECT.getKey(effect);
        if (id == null) return;
        String group = switch (effect.getCategory()) {
            case BENEFICIAL -> GOOD;
            case HARMFUL -> BAD;
            default -> OTHER;
        };
        record(group, id.toString());
    }
}
