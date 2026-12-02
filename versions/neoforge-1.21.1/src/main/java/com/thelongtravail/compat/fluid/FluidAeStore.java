package com.thelongtravail.compat.fluid;

import appeng.api.implementations.items.ISpatialStorageCell;
import appeng.api.stacks.*;
import appeng.api.storage.cells.*;
import appeng.items.storage.*;
import appeng.items.tools.powered.PortableCellItem;
import com.thelongtravail.abyss.copy.*;
import net.minecraft.nbt.*;
import net.minecraft.world.item.ItemStack;
import java.util.*;

final class FluidAeStore {
    private static final String INVENTORY = "ae2:storage_cell_inv";
    private static final String FILTER = "ae2:storage_cell_config_inv";

    static boolean identifies(Object item) {
        return item instanceof ICellWorkbenchItem || item instanceof ISpatialStorageCell;
    }

    static void transform(CopyStorage.Context graph, CompoundTag data, int depth) throws Exception {
        var components = data.getCompound("components");
        var stack = ItemStack.parse(graph.registries(), data).orElseThrow();
        var item = stack.getItem();
        if (item instanceof ISpatialStorageCell) {
            if (components.contains("ae2:spatial_plot_info"))
                throw new IllegalStateException("Bound spatial cell cannot be copied");
        } else if (item instanceof CreativeCellItem creative) {
            for (var key : creative.getConfigInventory(stack).keySet()) {
                if (key instanceof AEItemKey resource) {
                    var sample = resource.toStack().save(graph.registries());
                    if (FluidCopyGraph.hasReferences(sample)
                            || PerfectFluidCopies.isProtected(
                                    ((CompoundTag) sample).getString("id"))
                            || PerfectFluidCopies.clearFluid(sample))
                        throw new IllegalStateException(
                                "Creative cell supplies a protected resource");
                }
            }
        } else if (item instanceof BasicStorageCell || item instanceof PortableCellItem) {
            if (components.contains(INVENTORY)) {
                var cell = (IBasicCellItem) item;
                var ops = graph.registries().createSerializationContext(NbtOps.INSTANCE);
                var codec = GenericStack.CODEC.listOf();
                var entries = codec.parse(ops, components.get(INVENTORY)).getOrThrow();
                Map<AEKey, Long> resources = new LinkedHashMap<>();
                for (var entry : entries) {
                    var key = entry.what();
                    if (entry.amount() <= 0 || !cell.getKeyType().equals(key.getType()))
                        throw new IllegalStateException("Invalid AE2 storage entry");
                    if (key instanceof AEItemKey resource) {
                        var copy = graph.item(resource.toStack(), depth + 4);
                        if (copy.isEmpty()) continue;
                        key = AEItemKey.of(copy);
                    } else if (!(key instanceof AEFluidKey)) {
                        throw new IllegalStateException("Unsupported AE2 resource type");
                    }
                    resources.merge(key, entry.amount(), Math::addExact);
                }
                var result =
                        resources.entrySet().stream()
                                .map(e -> new GenericStack(e.getKey(), e.getValue()))
                                .toList();
                components.put(INVENTORY, codec.encodeStart(ops, result).getOrThrow());
            }
        } else if (!(item instanceof ViewCellItem)) {
            throw new IllegalStateException("Unsupported AE2 cell: " + item);
        }
        for (String key : components.getAllKeys())
            if (!key.equals(INVENTORY) && !key.equals(FILTER))
                graph.transform(components.get(key), depth + 2);
    }

    private FluidAeStore() {}
}
