package com.thelongtravail.boundless.timestop;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class FrozenContainers {
    private static final ClassValue<java.util.List<java.lang.reflect.Field>> SOURCES =
            new ClassValue<>() {
                @Override
                protected java.util.List<java.lang.reflect.Field> computeValue(Class<?> type) {
                    var out = new java.util.ArrayList<java.lang.reflect.Field>();
                    for (Class<?> c = type;
                            c != null && AbstractContainerMenu.class.isAssignableFrom(c);
                            c = c.getSuperclass())
                        for (var f : c.getDeclaredFields())
                            if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())
                                    && f.getType()
                                            == net.minecraft.world.inventory.ContainerLevelAccess
                                                    .class) {
                                if (f.trySetAccessible()) out.add(f);
                            }
                    return java.util.List.copyOf(out);
                }
            };

    public static boolean frozen(Container c) {
        if (c instanceof BlockEntity b)
            return b.getLevel() != null && TimeStopManager.frozen(b.getLevel(), b.getBlockPos());
        if (c instanceof Entity e) return TimeStopManager.frozen(e);
        if (c instanceof CompoundContainer d) {
            var a = (com.thelongtravail.mixin.timestop.TimeStopCompoundAccessor) (Object) d;
            return frozen(a.travail$first()) || frozen(a.travail$second());
        }
        return false;
    }

    // 远程菜单的容器可能位于其他维度。
    public static boolean frozen(MinecraftServer server, AbstractContainerMenu menu) {
        for (var level : server.getAllLevels())
            if (TimeStopManager.active(level)) return frozen(menu);
        return false;
    }

    public static boolean frozen(AbstractContainerMenu menu) {
        for (var slot : menu.slots) if (frozen(slot.container)) return true;
        for (var field : SOURCES.get(menu.getClass()))
            try {
                var access = (net.minecraft.world.inventory.ContainerLevelAccess) field.get(menu);
                if (access != null && access.evaluate(TimeStopManager::frozen, false)) return true;
            } catch (IllegalAccessException error) {
                throw new IllegalStateException("Cannot inspect menu origin", error);
            }
        return false;
    }

    private FrozenContainers() {}
}
