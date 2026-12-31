package dev.traverse.sporebound.cultivation;

import dev.traverse.sporebound.breeding.SporeStats;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Compile-only constructor signature. Sporebound supplies colony behavior at runtime. */
public final class ColonyBlock extends Block {
    public static final IntegerProperty AGE = null;

    public ColonyBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public static SporeStats stats(Level level, BlockPos pos) {
        throw new AssertionError();
    }
}
