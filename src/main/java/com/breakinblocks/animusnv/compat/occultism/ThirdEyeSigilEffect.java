package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.util.AnimusRitualHelper;
import com.breakinblocks.neovitae.api.sigil.ISigilEffect;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.klikli_dev.occultism.registry.OccultismEffects;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record ThirdEyeSigilEffect() implements ISigilEffect {
    public static final MapCodec<ThirdEyeSigilEffect> CODEC = MapCodec.unit(ThirdEyeSigilEffect::new);

    private static final int INTERVAL = 20;
    private static final int DURATION = 60;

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
            openThirdEye(player, stack);
        }
    }

    public static boolean openThirdEye(Player player, ItemStack stack) {
        int cost = AnimusConfig.occultism.thirdEyeEvPerSecond.get();
        IAnima anima = AnimusRitualHelper.getNetworkForBoundItem(player, stack);
        if (anima == null || anima.getCurrentEV() < cost) {
            return false;
        }
        if (cost > 0) {
            anima.syphon(AnimaTicket.create(cost));
        }
        player.addEffect(new MobEffectInstance(OccultismEffects.THIRD_EYE, DURATION, 0, false, false, true));
        return true;
    }
}
