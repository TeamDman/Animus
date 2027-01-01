package com.breakinblocks.animusnv.events;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.items.ItemSpearSentient;
import com.breakinblocks.animusnv.util.HellforgedGear;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

@EventBusSubscriber(modid = Constants.Mod.MODID)
public class HellforgedGearEventHandler {
    private static final ResourceLocation SPEAR_DAMAGE =
        ResourceLocation.fromNamespaceAndPath(Constants.Mod.MODID, "hellforged_spear_damage");

    @SubscribeEvent
    public static void onItemAttributes(ItemAttributeModifierEvent event) {
        if (!(event.getItemStack().getItem() instanceof ItemSpearSentient)) {
            return;
        }
        double bonus = HellforgedGear.damageMultiplier(event.getItemStack()) - 1.0;
        if (bonus != 0) {
            event.addModifier(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(SPEAR_DAMAGE, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                EquipmentSlotGroup.MAINHAND);
        }
    }
}
