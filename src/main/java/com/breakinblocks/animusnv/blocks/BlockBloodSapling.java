package com.breakinblocks.animusnv.blocks;

import com.breakinblocks.animusnv.worldgen.AnimusConfiguredFeatures;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.minecraft.util.random.WeightedList;

/**
 * Blood Sapling - grows into blood trees with a blood core at the top
 */
public class BlockBloodSapling extends SaplingBlock {

    // TreeGrower for blood trees - uses our configured feature
    private static final TreeGrower BLOOD_TREE_GROWER = new TreeGrower(
        "blood_tree",
        WeightedList.of(AnimusConfiguredFeatures.BLOOD_TREE), // regular tree
        WeightedList.of(), // no mega tree
        WeightedList.of(),  // no flower variant
        AnimusConfiguredFeatures.BLOOD_TREE
    );

    public BlockBloodSapling(BlockBehaviour.Properties props) {
        super(BLOOD_TREE_GROWER, props);
    }

    public static BlockBehaviour.Properties defaultProperties() {
        return BlockBehaviour.Properties.of()
            .noCollision()
            .randomTicks()
            .strength(0.0F)
            .sound(SoundType.GRASS);
    }
}
