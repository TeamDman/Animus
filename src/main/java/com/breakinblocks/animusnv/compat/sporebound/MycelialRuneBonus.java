package com.breakinblocks.animusnv.compat.sporebound;

import com.breakinblocks.neovitae.api.altar.rune.RuneInstance;
import com.breakinblocks.neovitae.api.event.AltarRuneEvent;
import dev.traverse.sporebound.cultivation.ColonyBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class MycelialRuneBonus {
    private static final float SACRIFICE_PER_GAIN = 0.01f;

    public static void apply(AltarRuneEvent.CalculateStats event, Block rune, Block bloodcapColony) {
        Level level = event.getLevel();
        int gain = 0;
        for (RuneInstance instance : event.getRuneInstances()) {
            if (instance.block() != rune) {
                continue;
            }
            BlockPos above = instance.pos().above();
            BlockState state = level.getBlockState(above);
            if (state.is(bloodcapColony) && state.getValue(ColonyBlock.AGE) == 3) {
                gain += ColonyBlock.stats(level, above).gain();
            }
        }
        if (gain > 0) {
            event.getModifiers().addSacrificeMod(gain * SACRIFICE_PER_GAIN);
        }
    }
}
