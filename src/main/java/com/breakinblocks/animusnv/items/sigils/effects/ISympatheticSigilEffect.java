package com.breakinblocks.animusnv.items.sigils.effects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface ISympatheticSigilEffect {

    boolean castThroughTaglock(ServerLevel level, Player caster, LivingEntity target);

    default boolean isHarmful() {
        return true;
    }
}
