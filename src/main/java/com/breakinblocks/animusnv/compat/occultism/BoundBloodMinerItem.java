package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.item.IBindable;
import com.klikli_dev.occultism.common.item.spirit.MinerSpiritItem;
import com.klikli_dev.occultism.registry.OccultismDataComponents;
import com.klikli_dev.occultism.util.TextUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class BoundBloodMinerItem extends MinerSpiritItem implements IBindable {

    private static final int MINING_TIME = 200;
    private static final int ROLLS = 1;
    private static final int OUTPUT_MULTIPLIER = 1;
    private static final int DURABILITY = 800;
    private static final int REPAIR_INTERVAL = 20;

    public BoundBloodMinerItem(Properties properties) {
        super(properties.durability(DURABILITY).rarity(Rarity.UNCOMMON).fireResistant()
                .component(OccultismDataComponents.SPIRIT_NAME, TextUtil.SPIRIT_NAME_NOT_YET_KNOWN),
            () -> MINING_TIME, () -> ROLLS, () -> OUTPUT_MULTIPLIER, () -> DURABILITY);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        if (amount <= 0 || !payFor(stack, amount)) {
            return amount;
        }
        repairOnce(stack);
        return 0;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (entity.tickCount % REPAIR_INTERVAL == 0) {
            repairOnce(stack);
        }
    }

    private void repairOnce(ItemStack stack) {
        if (stack.isDamaged() && payFor(stack, 1)) {
            stack.setDamageValue(stack.getDamageValue() - 1);
        }
    }

    private boolean payFor(ItemStack stack, int points) {
        Binding binding = getBinding(stack);
        if (binding == null) {
            return false;
        }
        int cost = points * AnimusConfig.occultism.minerEvPerDurability.get();
        IAnima anima = NeoVitaeAPI.getInstance().getAnima(binding.uuid());
        if (anima == null || anima.getCurrentEV() < cost) {
            return false;
        }
        anima.syphon(AnimaTicket.create(cost));
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        Binding binding = getBinding(stack);
        tooltip.accept((binding == null
            ? Component.translatable("tooltip.neovitae.no_owner")
            : Component.translatable("tooltip.neovitae.current_owner", binding.name())).withStyle(ChatFormatting.GRAY));
    }
}
