package com.breakinblocks.animusnv.compat.witchery;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.compat.WitcheryCompat;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import dev.sterner.witchery.core.api.Curse;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class CurseOfThinBlood extends Curse {

    public static void onSyphon(IAnima anima, int spent) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (spent <= 0 || server == null || !server.isSameThread()) {
            return;
        }

        ServerPlayer victim = server.getPlayerList().getPlayer(anima.getPlayerId());
        if (victim == null || !WitcheryBridge.hasCurse(victim, WitcheryCompat.THIN_BLOOD.get())) {
            return;
        }

        long extra = (long) spent * AnimusConfig.witchery.thinBloodExtraCostPercent.get() / 100;
        int remaining = (int) Math.max(0, anima.getCurrentEV() - extra);
        anima.set(AnimaTicket.create(remaining), remaining);
    }
}
