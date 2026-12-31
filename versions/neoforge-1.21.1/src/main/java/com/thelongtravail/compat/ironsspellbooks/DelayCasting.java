package com.thelongtravail.compat.ironsspellbooks;

import com.thelongtravail.config.BoundlessItemsConfig;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.network.EquipmentChangedPacket;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.skillcasting.cast.SkillcastingData;
import io.redspace.skillcasting.registry.SkillcastingAttributes;
import io.redspace.skillcasting.registry.SkillcastingDataComponents;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class DelayCasting {
    // 版本号可能带 Minecraft 前缀，按施法组件的实际注册位置区分两代接口。
    static final boolean MODERN = ModList.get().isLoaded("skillcasting")
            && !BuiltInRegistries.DATA_COMPONENT_TYPE.containsKey(
                    ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "casting_implement"));

    private DelayCasting() {}

    // 1.21.1 的铁魔法由右击事件识别此组件，退出卷轴模式必须移除。
    public static void select(ItemStack stack, boolean active) {
        var component = MODERN ? SkillcastingDataComponents.CASTING_IMPLEMENT : ComponentRegistry.CASTING_IMPLEMENT;
        if (stack.has(component) == active) return;
        if (active) stack.set(component, Unit.INSTANCE);
        else stack.remove(component);
    }

    public static boolean isCasting(Player player) {
        if (MODERN) return SkillcastingData.get(player).isCasting();
        return player.level().isClientSide
                ? ClientMagicData.isCasting()
                : MagicData.getPlayerMagicData(player).isCasting();
    }

    // 3.x 按 CastingItem 类型识别换杖，4.x 由 Skillcasting 按法术来源处理。
    public static void equipmentChanged(ServerPlayer player) {
        if (MODERN || !isCasting(player)) return;
        Utils.serverSideCancelCast(player);
        PacketDistributor.sendToPlayer(player, new EquipmentChangedPacket());
    }

    public static Item staff() {
        return ItemRegistry.ARTIFICER_STAFF.get();
    }

    public static void attributes(ItemAttributeModifierEvent event) {
        event.addModifier(
                MODERN ? SkillcastingAttributes.CAST_TIME_REDUCTION : AttributeRegistry.CAST_TIME_REDUCTION,
                modifier("delay_cast_time_reduction", "delay.castTimeReduction"), EquipmentSlotGroup.MAINHAND);
        event.addModifier(
                MODERN ? SkillcastingAttributes.COOLDOWN_REDUCTION : AttributeRegistry.COOLDOWN_REDUCTION,
                modifier("delay_cooldown_reduction", "delay.cooldownReduction"), EquipmentSlotGroup.MAINHAND);
    }

    private static AttributeModifier modifier(String id, String key) {
        return new AttributeModifier(ResourceLocation.fromNamespaceAndPath("the_long_travail", id),
                BoundlessItemsConfig.get(key), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }
}
