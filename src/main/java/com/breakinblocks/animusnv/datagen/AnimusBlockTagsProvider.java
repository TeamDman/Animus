package com.breakinblocks.animusnv.datagen;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.registry.AnimusBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagEntry;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import java.util.concurrent.CompletableFuture;

public class AnimusBlockTagsProvider extends BlockTagsProvider {
    public AnimusBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Constants.Mod.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(BlockTags.LOGS)
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD.key())
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_STRIPPED.key());

        this.tag(BlockTags.PLANKS)
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_PLANKS.key());

        this.tag(BlockTags.LEAVES)
            .add(AnimusBlocks.BLOCK_BLOOD_LEAVES.key());

        this.tag(BlockTags.SAPLINGS)
            .add(AnimusBlocks.BLOCK_BLOOD_SAPLING.key());

        this.tag(BlockTags.WOODEN_FENCES)
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_FENCE.key());

        this.tag(BlockTags.FENCES)
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_FENCE.key());

        this.tag(BlockTags.FENCE_GATES)
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_FENCE_GATE.key());

        this.tag(BlockTags.WOODEN_STAIRS)
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_STAIRS.key());

        this.tag(BlockTags.STAIRS)
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_STAIRS.key());

        this.tag(BlockTags.WOODEN_SLABS)
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_SLAB.key());

        this.tag(BlockTags.SLABS)
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_SLAB.key());

        this.tag(BlockTags.MINEABLE_WITH_AXE)
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD.key())
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_STRIPPED.key())
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_PLANKS.key())
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_STAIRS.key())
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_SLAB.key())
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_FENCE.key())
            .add(AnimusBlocks.BLOCK_BLOOD_WOOD_FENCE_GATE.key())
            .add(AnimusBlocks.BLOCK_BLOOD_CORE.key());

        this.tag(BlockTags.MINEABLE_WITH_HOE)
            .add(AnimusBlocks.BLOCK_BLOOD_LEAVES.key());

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .add(AnimusBlocks.BLOCK_ANTILIFE.key())
            .add(AnimusBlocks.BLOCK_CRYSTALLIZED_SPIRITUS.key())
            .add(AnimusBlocks.BLOCK_SANGUINE_DYNAMO.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_WHITE.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_ORANGE.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_MAGENTA.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_LIGHT_BLUE.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_YELLOW.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_LIME.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_PINK.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_LIGHT_GRAY.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_CYAN.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_PURPLE.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_BLUE.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_BROWN.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_GREEN.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_RED.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE_BLACK.key())
            .add(TagEntry.optionalElement(Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "arcane_rune")))
            .add(TagEntry.optionalElement(Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "rune_unleashed_nature")))
            .add(TagEntry.optionalElement(Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "sanguine_rectifier")));

        this.tag(BlockTags.NEEDS_STONE_TOOL)
            .add(AnimusBlocks.BLOCK_ANTILIFE.key())
            .add(AnimusBlocks.BLOCK_CRYSTALLIZED_SPIRITUS.key())
            .add(AnimusBlocks.BLOCK_SANGUINE_DYNAMO.key())
            .add(AnimusBlocks.BLOCK_WILLFUL_STONE.key())
            .add(TagEntry.optionalElement(Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "arcane_rune")))
            .add(TagEntry.optionalElement(Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "rune_unleashed_nature")))
            .add(TagEntry.optionalElement(Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "sanguine_rectifier")));
    }
}
