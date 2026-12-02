package com.thelongtravail.abyss.copy;

import com.thelongtravail.abyss.copy.FluidCopyGraph;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;

public final class PerfectFluidCopies {
    private PerfectFluidCopies() {}

    public static boolean isProtected(String id) {
        return id.equals("the_long_travail:perfect_fluid")
                || id.equals("the_long_travail:the_long_travail")
                || blacklist().contains(id);
    }

    private static java.util.List<? extends String> blacklist() {
        var configured = com.thelongtravail.config.AbyssItemsConfig.BLACKLIST.get();
        return net.neoforged.fml.util.thread.EffectiveSide.get().isClient()
                ? com.thelongtravail.network.TooltipConfigSync.pool(
                        "abyss.fluidBlacklist", configured)
                : configured;
    }

    public static ItemStack copy(
            ItemStack source, net.minecraft.core.HolderLookup.Provider registries) {
        CompoundTag data = (CompoundTag) source.copyWithCount(1).save(registries);
        FluidCopyGraph.reserveIds(data, registries);
        return ItemStack.parseOptional(registries, data);
    }

    public static boolean returnsOriginal(
            ItemStack source, net.minecraft.core.HolderLookup.Provider registries) {
        if (!source.isStackable()) return true;
        CompoundTag data = (CompoundTag) source.copyWithCount(1).save(registries);
        return FluidCopyGraph.hasReferences(data) || clearFluid(data);
    }

    static boolean removeProtectedContents(CompoundTag stack) {
        if (!stack.contains("id", Tag.TAG_STRING)
                || !stack.contains("components", Tag.TAG_COMPOUND)) return false;
        var components = stack.getCompound("components");
        boolean changed = false;
        for (String key :
                java.util.List.of(
                        "minecraft:container",
                        "minecraft:bundle_contents",
                        "minecraft:charged_projectiles")) {
            var entries = components.getList(key, Tag.TAG_COMPOUND);
            for (int index = entries.size() - 1; index >= 0; index--) {
                var entry = entries.getCompound(index);
                var item = key.equals("minecraft:container") ? entry.getCompound("item") : entry;
                if (item.contains("id", Tag.TAG_STRING) && isProtected(item.getString("id"))) {
                    entries.remove(index);
                    changed = true;
                }
            }
        }
        return changed;
    }

    static boolean clearProtectedStack(CompoundTag stack) {
        boolean legacy = stack.contains("Count", Tag.TAG_ANY_NUMERIC);
        if ((!legacy && !stack.contains("count", Tag.TAG_ANY_NUMERIC))
                || !isProtected(stack.getString("id"))) return false;
        for (String key : new ArrayList<>(stack.getAllKeys()))
            if (!key.equals("Slot") && !key.equals("slot")) stack.remove(key);
        stack.putString("id", "minecraft:air");
        if (legacy) stack.putByte("Count", (byte) 0);
        else stack.putInt("count", 0);
        return true;
    }

    public static boolean clearFluid(Tag node) {
        boolean changed = false;
        if (node instanceof CompoundTag compound) {
            changed = removeProtectedContents(compound);
            if (clearProtectedStack(compound)) return true;
            for (String key : compound.getAllKeys()) changed |= clearFluid(compound.get(key));
        } else if (node instanceof ListTag list) {
            for (Tag child : list) changed |= clearFluid(child);
        }
        return changed;
    }
}
