package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.neovitae.common.item.IBindable;
import com.klikli_dev.occultism.common.blockentity.GoldenSacrificialBowlBlockEntity;
import com.klikli_dev.occultism.common.item.spirit.MinerSpiritItem;
import com.klikli_dev.occultism.common.ritual.Ritual;
import com.klikli_dev.occultism.crafting.recipe.RitualRecipe;
import com.klikli_dev.occultism.util.ItemNBTUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class VitaeCraftRitual extends Ritual {

    public VitaeCraftRitual(RitualRecipe recipe) {
        super(recipe);
    }

    @Override
    public boolean start(Level level, BlockPos pos, GoldenSacrificialBowlBlockEntity bowl,
                         @Nullable ServerPlayer caster, ItemStack activationItem) {
        if (!PentacleCost.canPay(recipe, caster) || !super.start(level, pos, bowl, caster, activationItem)) {
            return false;
        }
        PentacleCost.pay(recipe, caster);
        return true;
    }

    @Override
    public void interrupt(Level level, BlockPos pos, GoldenSacrificialBowlBlockEntity bowl,
                          @Nullable ServerPlayer caster, ItemStack activationItem, boolean showMessage) {
        super.interrupt(level, pos, bowl, caster, activationItem, showMessage);
        if (showMessage) {
            PentacleCost.refund(recipe, bowl.castingPlayerId);
        }
    }

    @Override
    public void finish(Level level, BlockPos pos, GoldenSacrificialBowlBlockEntity bowl,
                       @Nullable ServerPlayer caster, ItemStack activationItem) {
        super.finish(level, pos, bowl, caster, activationItem);
        String spiritName = ItemNBTUtil.getBoundSpiritName(activationItem);
        activationItem.shrink(1);
        ((ServerLevel) level).sendParticles(ParticleTypes.LARGE_SMOKE,
            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0, 0, 0, 0);

        ItemStack result = recipe.getResult().copy();
        if (result.getItem() instanceof MinerSpiritItem) {
            ItemNBTUtil.setBoundSpiritName(result, spiritName);
            ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            for (ItemStack consumed : bowl.consumedIngredients) {
                consumed.getEnchantments().entrySet()
                    .forEach(entry -> enchantments.upgrade(entry.getKey(), entry.getIntValue()));
            }
            result.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        }
        if (caster != null && result.getItem() instanceof IBindable bindable) {
            bindable.bind(caster, result);
        }
        dropResult(level, pos, bowl, caster, result, true);
    }
}
