package com.breakinblocks.animusnv.datagen;

import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.registry.AnimusItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

import java.util.concurrent.CompletableFuture;

public class AnimusItemTagsProvider extends ItemTagsProvider {
    public AnimusItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagsProvider.TagLookup<Block>> blockTagProvider) {
        super(output, lookupProvider, Constants.Mod.MODID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ItemTags.LOGS)
            .add(AnimusItems.BLOCK_BLOOD_WOOD.key())
            .add(AnimusItems.BLOCK_BLOOD_WOOD_STRIPPED.key());

        tag(ItemTags.PLANKS)
            .add(AnimusItems.BLOCK_BLOOD_WOOD_PLANKS.key());

        tag(ItemTags.LEAVES)
            .add(AnimusItems.BLOCK_BLOOD_LEAVES.key());

        tag(ItemTags.SAPLINGS)
            .add(AnimusItems.BLOCK_BLOOD_SAPLING.key());

        tag(ItemTags.WOODEN_FENCES)
            .add(AnimusItems.BLOCK_BLOOD_WOOD_FENCE.key());

        tag(TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("fences")))
            .add(AnimusItems.BLOCK_BLOOD_WOOD_FENCE.key());

        tag(ItemTags.FENCE_GATES)
            .add(AnimusItems.BLOCK_BLOOD_WOOD_FENCE_GATE.key());

        tag(ItemTags.WOODEN_STAIRS)
            .add(AnimusItems.BLOCK_BLOOD_WOOD_STAIRS.key());

        tag(TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("stairs")))
            .add(AnimusItems.BLOCK_BLOOD_WOOD_STAIRS.key());

        tag(ItemTags.WOODEN_SLABS)
            .add(AnimusItems.BLOCK_BLOOD_WOOD_SLAB.key());

        tag(TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("slabs")))
            .add(AnimusItems.BLOCK_BLOOD_WOOD_SLAB.key());

        tag(ItemTags.BOOKSHELF_BOOKS)
            .add(AnimusItems.GUIDE_BOOK.key());

        tag(ItemTags.SWORDS)
            .add(AnimusItems.RUNIC_SENTIENT_SCYTHE.key())
            .add(AnimusItems.HAND_OF_DEATH.key());

        tag(ItemTags.TRIDENT_ENCHANTABLE)
            .add(AnimusItems.SPEAR_IRON.key())
            .add(AnimusItems.SPEAR_DIAMOND.key())
            .add(AnimusItems.SPEAR_SENTIENT.key())
            .add(AnimusItems.SPEAR_BOUND.key());

        tag(ItemTags.BOW_ENCHANTABLE)
            .add(AnimusItems.SENTIENT_BOW.key())
            .add(AnimusItems.HELLFORGED_BOW.key());

        tag(ItemTags.DURABILITY_ENCHANTABLE)
            .add(AnimusItems.SPEAR_IRON.key())
            .add(AnimusItems.SPEAR_DIAMOND.key())
            .add(AnimusItems.SPEAR_SENTIENT.key())
            .add(AnimusItems.SENTIENT_BOW.key())
            .add(AnimusItems.HELLFORGED_BOW.key())
            .add(AnimusItems.SENTIENT_SHIELD.key());

        tag(Constants.Tags.MALUM_ENCHANTABLE_REBOUND)
            .addOptional(AnimusItems.RUNIC_SENTIENT_SCYTHE.key())
            .addOptional(AnimusItems.HAND_OF_DEATH.key());

        tag(Constants.Tags.MALUM_ENCHANTABLE_ASCENSION)
            .addOptional(AnimusItems.RUNIC_SENTIENT_SCYTHE.key())
            .addOptional(AnimusItems.HAND_OF_DEATH.key());

        tag(Constants.Tags.WILLFUL_STONES)
            .add(AnimusItems.BLOCK_WILLFUL_STONE.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_WHITE.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_ORANGE.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_MAGENTA.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_LIGHT_BLUE.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_YELLOW.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_LIME.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_PINK.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_LIGHT_GRAY.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_CYAN.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_PURPLE.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_BLUE.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_BROWN.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_GREEN.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_RED.key())
            .add(AnimusItems.BLOCK_WILLFUL_STONE_BLACK.key());
    }
}
