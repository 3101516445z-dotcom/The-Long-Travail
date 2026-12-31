package com.thelongtravail.boundless.delay;

import com.thelongtravail.compat.goety.FocusStaff;
import com.thelongtravail.compat.ironsspellbooks.DelayCasting;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(modid = "the_long_travail")
public final class DelayAttributes {
    private DelayAttributes() {}

    @SubscribeEvent
    public static void attributes(ItemAttributeModifierEvent event) {
        if (!(event.getItemStack().getItem() instanceof LordsDelayItem)) return;
        if (event.getSlotType() != EquipmentSlot.MAINHAND) return;
        event.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(LordsDelayItem.DAMAGE_ID,
                "Weapon modifier", 3, AttributeModifier.Operation.ADDITION));
        event.addModifier(Attributes.ATTACK_SPEED, new AttributeModifier(LordsDelayItem.SPEED_ID,
                "Weapon modifier", -3, AttributeModifier.Operation.ADDITION));
        if (LordsDelayItem.IRON) DelayCasting.attributes(event);
        if (LordsDelayItem.GOETY) FocusStaff.attributes(event);
    }
}
