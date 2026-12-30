package com.breakinblocks.animusnv.worldgen;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.BlockStateProviders;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.registry.AnimusBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;

public class AnimusConfiguredFeatures {
    public static final ResourceKey<Feature> BLOOD_TREE =
        registerKey("blood_tree");

    public static void bootstrap(BootstrapContext<Feature> context) {
        var soil = context.lookup(Registries.BLOCK_STATE_PROVIDER).getOrThrow(BlockStateProviders.SOIL_BENEATH_TREE);
        context.register(BLOOD_TREE, createBloodTree(soil).build());
    }

    private static TreeFeature.Builder createBloodTree(Holder<BlockStateProvider> soil) {
        return new TreeFeature.Builder(
            BlockStateProvider.of(AnimusBlocks.BLOCK_BLOOD_WOOD.get()),  // trunk
            new StraightTrunkPlacer(4, 2, 0),  // trunk height: 4-6 blocks
            BlockStateProvider.of(AnimusBlocks.BLOCK_BLOOD_LEAVES.get()),  // leaves
            new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),  // foliage shape
            new TwoLayersFeatureSize(1, 0, 1),  // minimum space requirements
            soil
        ).ignoreVines()
         .decorators(List.of(BloodCoreDecorator.INSTANCE));  // Add blood core decorator
    }

    private static ResourceKey<Feature> registerKey(String name) {
        return ResourceKey.create(Registries.FEATURE,
            Identifier.fromNamespaceAndPath(Constants.Mod.MODID, name));
    }
}
