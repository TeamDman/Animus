package com.breakinblocks.animusnv.compat.occultism;

import com.klikli_dev.occultism.common.item.DummyTooltipItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class PentacleRitualItem extends DummyTooltipItem {

    public PentacleRitualItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        int cost = PentacleCost.get(stack);
        if (cost > 0) {
            tooltip.accept(Component.translatable("tooltip.animusnv.pentacle.cost", cost).withStyle(ChatFormatting.DARK_RED));
        }
    }
}
