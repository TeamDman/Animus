package com.breakinblocks.animusnv.compat.occultism;

import com.klikli_dev.occultism.common.blockentity.GoldenSacrificialBowlBlockEntity;
import com.klikli_dev.occultism.common.ritual.SummonSpiritWithJobRitual;
import com.klikli_dev.occultism.crafting.recipe.RitualRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class VitaeSummonRitual extends SummonSpiritWithJobRitual {

    public VitaeSummonRitual(RitualRecipe recipe) {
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
    public ItemStack getBookOfCallingBound(RegistryAccess registries, ItemStack activationItem) {
        ItemStack book = recipe.getResultItem(registries).copy();
        if (!(book.getItem() instanceof BloodBookOfCallingItem)) {
            return ItemStack.EMPTY;
        }
        if (!activationItem.isComponentsPatchEmpty()) {
            book.applyComponents(activationItem.getComponentsPatch());
        }
        return book;
    }
}
