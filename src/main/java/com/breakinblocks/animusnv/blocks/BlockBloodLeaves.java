package com.breakinblocks.animusnv.blocks;

import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Blood Leaves block - decorative leaves that drop blood saplings
*/

public class BlockBloodLeaves extends LeavesBlock {

    public BlockBloodLeaves(BlockBehaviour.Properties props) {
        super(AmbientLeavesBlockSoundPlayer.noAmbientSound(), props);
    }

    public static BlockBehaviour.Properties defaultProperties() {
        return BlockBehaviour.Properties.of()
            .strength(0.2F)
            .sound(SoundType.GRASS)
            .randomTicks()
            .noOcclusion()
            .isValidSpawn((state, world, pos, type) -> false)
            .isSuffocating((state, world, pos) -> false)
            .isViewBlocking((state, world, pos, bounds) -> false);
    }

}
