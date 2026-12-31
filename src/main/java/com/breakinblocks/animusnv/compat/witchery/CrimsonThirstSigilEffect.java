package com.breakinblocks.animusnv.compat.witchery;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.util.AnimusRitualHelper;
import com.breakinblocks.neovitae.api.sigil.ISigilEffect;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record CrimsonThirstSigilEffect() implements ISigilEffect {
    public static final MapCodec<CrimsonThirstSigilEffect> CODEC = MapCodec.unit(CrimsonThirstSigilEffect::new);

    private static final int INTERVAL = 20;

    @Override
    public MapCodec<? extends ISigilEffect> codec() {
        return CODEC;
    }

    @Override
    public boolean isToggleable() {
        return true;
    }

    @Override
    public void activeTick(Level level, Player player, ItemStack stack, int itemSlot, boolean isSelected) {
        if (!level.isClientSide() && player.tickCount % INTERVAL == 0) {
            restoreBlood(player, stack);
        }
    }

    public static int restoreBlood(Player player, ItemStack stack) {
        if (!WitcheryBridge.isVampire(player)) {
            return 0;
        }

        IAnima anima = AnimusRitualHelper.getNetworkForBoundItem(player, stack);
        if (anima == null) {
            return 0;
        }

        int evPerBlood = AnimusConfig.witchery.crimsonThirstEvPerBlood.get();
        int blood = Math.min(anima.getCurrentEV() / evPerBlood,
            Math.min(WitcheryBridge.getMissingBlood(player), AnimusConfig.witchery.crimsonThirstBloodPerSecond.get()));
        if (blood <= 0) {
            return 0;
        }

        anima.syphon(AnimaTicket.create(blood * evPerBlood));
        WitcheryBridge.addBlood(player, blood);
        return blood;
    }
}
