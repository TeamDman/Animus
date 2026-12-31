package com.breakinblocks.animusnv.compat;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.sporebound.SpiritusSnareSpell;
import com.breakinblocks.animusnv.registry.AnimusCreativeTabs;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.altar.rune.EnumAltarRuneType;
import com.mojang.serialization.MapCodec;
import dev.traverse.sporebound.api.SpellEffect;
import dev.traverse.sporebound.cultivation.ColonyBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SporeboundCompat {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Constants.Mod.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.Mod.MODID);
    private static final DeferredRegister<MapCodec<? extends SpellEffect>> SPELLS =
            DeferredRegister.create(SpellEffect.REGISTRY_KEY, Constants.Mod.MODID);
    private static final DeferredBlock<Block> RUNE = BLOCKS.registerBlock("mycelial_rune",
            Block::new, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS));

    public static void register(IEventBus bus) {
        BLOCKS.registerBlock("bloodcap_colony", ColonyBlock::new,
                () -> BlockBehaviour.Properties.ofFullCopy(Blocks.RED_MUSHROOM).randomTicks());
        ITEMS.registerSimpleItem("bloodcap");
        ITEMS.registerSimpleItem("bloodcap_powder");
        ITEMS.registerSimpleItem("concentrated_spores");
        ITEMS.registerSimpleBlockItem("mycelial_rune", RUNE);
        SPELLS.register("spiritus_snare", () -> SpiritusSnareSpell.CODEC);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        SPELLS.register(bus);
        bus.addListener(SporeboundCompat::addPacks);
        bus.addListener(SporeboundCompat::commonSetup);
        bus.addListener(SporeboundCompat::populateTab);
    }

    private static void addPacks(AddPackFindersEvent event) {
        event.addPackFinders(Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "packs/sporebound"),
                event.getPackType(), Component.literal("Animus Sporebound integration"), PackSource.BUILT_IN,
                true, Pack.Position.TOP);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> NeoVitaeAPI.getInstance().getRuneRegistry()
                .registerRuneBlock(RUNE.get(), EnumAltarRuneType.SACRIFICE, 1));
    }

    private static void populateTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == AnimusCreativeTabs.ANIMUS_TAB.get()) {
            ITEMS.getEntries().forEach(item -> event.accept(item.get()));
        }
    }
}
