package com.breakinblocks.animusnv.compat;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.sporebound.MycelialRuneBonus;
import com.breakinblocks.animusnv.compat.sporebound.SpiritusSnareSpell;
import com.breakinblocks.animusnv.registry.AnimusCreativeTabs;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.altar.rune.EnumAltarRuneType;
import com.breakinblocks.neovitae.api.event.AltarRuneEvent;
import com.mojang.serialization.MapCodec;
import dev.traverse.sporebound.api.SpellEffect;
import dev.traverse.sporebound.breeding.SporeItem;
import dev.traverse.sporebound.breeding.SporeStats;
import dev.traverse.sporebound.cultivation.ColonyBlock;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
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
    private static final DeferredBlock<ColonyBlock> COLONY = BLOCKS.registerBlock("bloodcap_colony",
            ColonyBlock::new, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.RED_MUSHROOM).randomTicks());

    public static void register(IEventBus bus) {
        ITEMS.registerSimpleItem("bloodcap");
        ITEMS.registerItem("bloodcap_spores", SporeItem::new, SporeboundCompat::withSporeStats);
        ITEMS.registerSimpleItem("bloodcap_powder");
        ITEMS.registerItem("dried_bloodcap", Item::new, properties -> properties.food(
                new FoodProperties(3, 0.9f, false),
                Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(
                        new MobEffectInstance(MobEffects.REGENERATION, 100, 0))).build()));
        ITEMS.registerSimpleItem("concentrated_spores");
        ITEMS.registerSimpleBlockItem("mycelial_rune", RUNE);
        SPELLS.register("spiritus_snare", () -> SpiritusSnareSpell.CODEC);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        SPELLS.register(bus);
        bus.addListener(SporeboundCompat::addPacks);
        bus.addListener(SporeboundCompat::commonSetup);
        bus.addListener(SporeboundCompat::addColonyBlock);
        bus.addListener(SporeboundCompat::populateTab);
        NeoForge.EVENT_BUS.addListener((AltarRuneEvent.CalculateStats event) ->
                MycelialRuneBonus.apply(event, RUNE.get(), COLONY.get()));
    }

    @SuppressWarnings("unchecked")
    private static Item.Properties withSporeStats(Item.Properties properties) {
        var type = (DataComponentType<SporeStats>) BuiltInRegistries.DATA_COMPONENT_TYPE
                .getValueOrThrow(ResourceKey.create(Registries.DATA_COMPONENT_TYPE, sporebound("spore_stats")));
        return properties.component(type, SporeStats.ZERO);
    }

    private static void addColonyBlock(BlockEntityTypeAddBlocksEvent event) {
        event.modify(ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, sporebound("colony")), COLONY.get());
    }

    private static Identifier sporebound(String path) {
        return Identifier.fromNamespaceAndPath("sporebound", path);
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
