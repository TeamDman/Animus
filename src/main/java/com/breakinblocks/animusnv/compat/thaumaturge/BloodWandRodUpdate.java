package com.breakinblocks.animusnv.compat.thaumaturge;

import com.breakinblocks.animusnv.AnimusConfig;
import com.leclowndu93150.thaumaturge.api.wands.IWandRodOnUpdate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class BloodWandRodUpdate implements IWandRodOnUpdate {

    private static final int INTERVAL = 20;

    @Override
    public void onUpdate(ItemStack wand, Player player) {
        if (player instanceof ServerPlayer serverPlayer && player.tickCount % INTERVAL == 0) {
            BloodWand.refill(wand, serverPlayer, AnimusConfig.thaumaturge.wandRefillCentivisPerSecond.get());
        }
    }
}
