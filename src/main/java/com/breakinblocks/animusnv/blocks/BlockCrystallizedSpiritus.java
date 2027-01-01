package com.breakinblocks.animusnv.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Crystallized Spiritus Block for tier 6 Ara Vitaes
 * Acts as a valid CRYSTAL component for altar structures
 */
public class BlockCrystallizedSpiritus extends Block {
    public BlockCrystallizedSpiritus(BlockBehaviour.Properties props) {
        super(props);
    }

    public static BlockBehaviour.Properties defaultProperties() {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_RED)
            .strength(2.0F, 5.0F)
            .sound(SoundType.STONE)
            .requiresCorrectToolForDrops();
    }
}
