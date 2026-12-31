package com.thelongtravail.boundless.delay;

import com.thelongtravail.compat.goety.FocusStaff;
import com.thelongtravail.compat.ironsspellbooks.DelayCasting;

import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

@EventBusSubscriber(modid = "the_long_travail")
public final class DelayAttributes {
    private DelayAttributes() {}

    @SubscribeEvent
    public static void attributes(ItemAttributeModifierEvent event) {
        if (!(event.getItemStack().getItem() instanceof LordsDelayItem)) return;
        event.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                3, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        event.addModifier(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                -3, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (LordsDelayItem.IRON) DelayCasting.attributes(event);
        if (LordsDelayItem.GOETY) FocusStaff.attributes(event);
    }
}
