package dev.traverse.sporebound.cultivation;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Compile-only constructor signature. Sporebound supplies colony behavior at runtime. */
public final class ColonyBlock extends Block {
    public ColonyBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }
}
