package com.thelongtravail.compat.fluid;

import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.storage.StorageContainerItem;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.refinedmods.refinedstorage.common.support.resource.ResourceCodecs;
import com.thelongtravail.abyss.copy.CopyStorage;
import net.minecraft.nbt.*;

final class FluidRsStore {
    static boolean identifies(Object item) {
        return item instanceof StorageContainerItem;
    }

    static CopyStorage.Write prepare(CopyStorage.Context graph, CopyStorage.Pending pending)
            throws Exception {
        var api = RefinedStorageApi.INSTANCE;
        var repo = api.getStorageRepository(graph.level());
        var source = repo.get(pending.source().key().id()).orElseThrow();
        var type = source.getType();
        if (type != api.getItemStorageType() && type != api.getFluidStorageType())
            throw new IllegalStateException("Unsupported RS storage type");
        var ops = graph.registries().createSerializationContext(NbtOps.INSTANCE);
        var codec = type.getMapCodec(repo::markAsChanged).codec();
        var data = (CompoundTag) codec.encodeStart(ops, source).getOrThrow();
        graph.account(data, 0);
        long expected = source.getStored();
        if (type == api.getItemStorageType()) {
            var entries = data.getList("resources", Tag.TAG_COMPOUND);
            for (int i = entries.size() - 1; i >= 0; i--) {
                var entry = entries.getCompound(i);
                var key = ResourceCodecs.ITEM_CODEC.parse(ops, entry.get("resource")).getOrThrow();
                var transformed = graph.item(key.toItemStack());
                if (transformed.isEmpty()) {
                    expected = Math.subtractExact(expected, entry.getLong("amount"));
                    entries.remove(i);
                } else {
                    entry.put(
                            "resource",
                            ResourceCodecs.ITEM_CODEC
                                    .encodeStart(ops, ItemResource.ofItemStack(transformed))
                                    .getOrThrow());
                }
            }
        }
        var copy = codec.parse(ops, data).getOrThrow();
        if (copy == source || copy.getStored() != expected)
            throw new IllegalStateException("RS storage roundtrip failed");
        return new CopyStorage.Write() {
            public void commit() {
                if (repo.get(pending.id()).isPresent())
                    throw new IllegalStateException("RS UUID collision");
                repo.set(pending.id(), copy);
            }

            public void rollback() {
                if (repo.get(pending.id()).orElse(null) == copy) repo.remove(pending.id());
            }
        };
    }

    private FluidRsStore() {}
}
