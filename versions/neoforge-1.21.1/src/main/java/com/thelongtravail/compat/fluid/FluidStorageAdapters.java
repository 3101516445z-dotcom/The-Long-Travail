package com.thelongtravail.compat.fluid;

import static com.thelongtravail.abyss.copy.CopyStorage.*;

import com.thelongtravail.abyss.copy.CopyStorage;

import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.*;

// 识别器独立保留；移除某个实现时将该 Entry 的实现设为 null。
public final class FluidStorageAdapters {
    public static void initialize() {
        CopyStorage.install(
                List.of(
                        new Entry(
                                "beyond",
                                3,
                                FluidStorageAdapters::beyond,
                                true,
                                new Adapter() {
                                    public void transform(
                                            Context context, CompoundTag data, int depth)
                                            throws Exception {
                                        com.thelongtravail.compat.DirectCalls.storage(
                                                () -> {
                                                    FluidBeyondStore.transform(
                                                            context, data, depth);
                                                    return null;
                                                });
                                    }
                                }),
                        new Entry(
                                "ae",
                                2,
                                FluidStorageAdapters::ae,
                                true,
                                new Adapter() {
                                    public void transform(
                                            Context context, CompoundTag data, int depth)
                                            throws Exception {
                                        com.thelongtravail.compat.DirectCalls.storage(
                                                () -> {
                                                    FluidAeStore.transform(context, data, depth);
                                                    return null;
                                                });
                                    }
                                }),
                        new Entry(
                                "backpack",
                                0,
                                FluidStorageAdapters::backpack,
                                false,
                                new Adapter() {
                                    public Reference reference(CompoundTag data) {
                                        CompoundTag tag = data.getCompound("components");
                                        return new Reference(
                                                new Key(
                                                        "backpack",
                                                        tag.getUUID(
                                                                "sophisticatedcore:storage_uuid")),
                                                tag,
                                                "sophisticatedcore:storage_uuid",
                                                "");
                                    }

                                    public Write prepare(Context context, Pending pending)
                                            throws Exception {
                                        return guarded(
                                                com.thelongtravail.compat.DirectCalls.storage(
                                                        () ->
                                                                FluidBackpackStore.prepare(
                                                                        context, pending)));
                                    }
                                }),
                        new Entry(
                                "rs",
                                1,
                                FluidStorageAdapters::rs,
                                false,
                                new Adapter() {
                                    public Reference reference(CompoundTag data) {
                                        CompoundTag tag = data.getCompound("components");
                                        return new Reference(
                                                new Key(
                                                        "rs",
                                                        tag.getUUID(
                                                                "refinedstorage:storage_reference")),
                                                tag,
                                                "refinedstorage:storage_reference",
                                                "");
                                    }

                                    public Write prepare(Context context, Pending pending)
                                            throws Exception {
                                        return guarded(
                                                com.thelongtravail.compat.DirectCalls.storage(
                                                        () ->
                                                                FluidRsStore.prepare(
                                                                        context, pending)));
                                    }
                                })));
    }

    private static boolean backpack(CompoundTag data) {
        return ModList.get().isLoaded("sophisticatedbackpacks")
                && data.getString("id").startsWith("sophisticatedbackpacks:")
                && data.getCompound("components").hasUUID("sophisticatedcore:storage_uuid");
    }

    private static boolean rs(CompoundTag data) {
        if (!ModList.get().isLoaded("refinedstorage")
                || !data.getCompound("components").hasUUID("refinedstorage:storage_reference"))
            return false;
        var id = ResourceLocation.tryParse(data.getString("id"));
        Object item = id == null ? null : BuiltInRegistries.ITEM.get(id);
        try {
            return com.thelongtravail.compat.DirectCalls.call(() -> FluidRsStore.identifies(item));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("RS disk API unavailable", failure);
        }
    }

    private static boolean beyond(CompoundTag data) {
        return ModList.get().isLoaded("beyonddimensions")
                && data.getString("id").equals("beyonddimensions:matter_compress_ball");
    }

    private static boolean ae(CompoundTag data) {
        if (!ModList.get().isLoaded("ae2") || !data.contains("id", Tag.TAG_STRING)) return false;
        var id = ResourceLocation.tryParse(data.getString("id"));
        var item = id == null ? null : BuiltInRegistries.ITEM.get(id);
        if (item == null) return false;
        try {
            return com.thelongtravail.compat.DirectCalls.call(() -> FluidAeStore.identifies(item));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("AE2 cell API unavailable", failure);
        }
    }

    private static Write guarded(Write write) {
        return new Write() {
            public void commit() throws Exception {
                com.thelongtravail.compat.DirectCalls.storage(
                        () -> {
                            write.commit();
                            return null;
                        });
            }

            public void rollback() throws Exception {
                com.thelongtravail.compat.DirectCalls.storage(
                        () -> {
                            write.rollback();
                            return null;
                        });
            }
        };
    }

    private FluidStorageAdapters() {}
}
