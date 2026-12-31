package com.breakinblocks.animusnv.compat;

import com.breakinblocks.animusnv.Animus;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.witchery.BlockCrucibleRectifier;
import com.breakinblocks.animusnv.compat.witchery.BlockEntityCrucibleRectifier;
import com.breakinblocks.animusnv.compat.witchery.CrimsonThirstSigilEffect;
import com.breakinblocks.animusnv.compat.witchery.CurseOfThinBlood;
import com.breakinblocks.animusnv.compat.witchery.RitualSeveredHexes;
import com.breakinblocks.animusnv.compat.witchery.RitualVerdantAltar;
import com.breakinblocks.animusnv.compat.witchery.RitualWitheredAltar;
import com.breakinblocks.animusnv.compat.witchery.SympathySigilEffect;
import com.breakinblocks.animusnv.compat.witchery.VampireHandler;
import com.breakinblocks.neovitae.api.registry.NeoVitaeRegistries;
import com.breakinblocks.neovitae.api.sigil.ISigilEffect;
import com.breakinblocks.neovitae.common.item.sigil.SigilItem;
import com.breakinblocks.neovitae.registry.SigilTypeRegistry;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualRegistry;
import com.mojang.serialization.MapCodec;
import dev.sterner.witchery.core.api.Curse;
import dev.sterner.witchery.core.registry.WitcheryCurseRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;

public class WitcheryCompat implements ICompatModule {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Constants.Mod.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.Mod.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Constants.Mod.MODID);
    public static final DeferredRegister<Ritual> RITUALS =
        DeferredRegister.create(RitualRegistry.RITUAL_REGISTRY_KEY, Constants.Mod.MODID);
    public static final DeferredRegister<Curse> CURSES =
        DeferredRegister.create(WitcheryCurseRegistry.INSTANCE.getCURSE_REGISTRY_KEY(), Constants.Mod.MODID);
    @SuppressWarnings("unchecked")
    public static final DeferredRegister<MapCodec<? extends ISigilEffect>> SIGIL_EFFECTS =
        DeferredRegister.create(
            (ResourceKey<Registry<MapCodec<? extends ISigilEffect>>>) (ResourceKey<?>) NeoVitaeRegistries.SIGIL_EFFECT_TYPE_KEY,
            Constants.Mod.MODID
        );

    public static final DeferredHolder<Block, BlockCrucibleRectifier> CRUCIBLE_RECTIFIER =
        BLOCKS.registerBlock("crucible_rectifier", BlockCrucibleRectifier::new, BlockCrucibleRectifier::defaultProperties);

    public static final DeferredHolder<Item, BlockItem> CRUCIBLE_RECTIFIER_ITEM =
        ITEMS.registerItem("crucible_rectifier", props -> new BlockItem(CRUCIBLE_RECTIFIER.get(), props) {
            @Override
            public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
                tooltip.accept(Component.translatable("tooltip.animusnv.crucible_rectifier.desc")
                    .withStyle(ChatFormatting.GRAY));
                tooltip.accept(Component.translatable("tooltip.animusnv.crucible_rectifier.without_orb")
                    .withStyle(ChatFormatting.DARK_RED));
                tooltip.accept(Component.translatable("tooltip.animusnv.crucible_rectifier.with_orb")
                    .withStyle(ChatFormatting.DARK_RED));
                super.appendHoverText(stack, context, display, tooltip, flag);
            }
        }, Item.Properties::useBlockDescriptionPrefix);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockEntityCrucibleRectifier>> CRUCIBLE_RECTIFIER_BE =
        BLOCK_ENTITIES.register("crucible_rectifier", () -> new BlockEntityType<>(
            BlockEntityCrucibleRectifier::new,
            CRUCIBLE_RECTIFIER.get()
        ));

    public static final DeferredHolder<Item, SigilItem> SIGIL_CRIMSON_THIRST =
        ITEMS.registerItem("sigil_crimson_thirst", props -> new SigilItem(props, SigilTypeRegistry.key(id("crimson_thirst"))));

    public static final DeferredHolder<Item, SigilItem> SIGIL_SYMPATHY =
        ITEMS.registerItem("sigil_sympathy", props -> new SigilItem(props, SigilTypeRegistry.key(id("sympathy"))));

    public static final DeferredHolder<Ritual, RitualVerdantAltar> VERDANT_ALTAR =
        RITUALS.register(Constants.Rituals.VERDANT_ALTAR, RitualVerdantAltar::new);

    public static final DeferredHolder<Ritual, RitualWitheredAltar> WITHERED_ALTAR =
        RITUALS.register(Constants.Rituals.WITHERED_ALTAR, RitualWitheredAltar::new);

    public static final DeferredHolder<Ritual, RitualSeveredHexes> SEVERED_HEXES =
        RITUALS.register(Constants.Rituals.SEVERED_HEXES, RitualSeveredHexes::new);

    public static final DeferredHolder<Curse, CurseOfThinBlood> THIN_BLOOD =
        CURSES.register("thin_blood", CurseOfThinBlood::new);

    static {
        SIGIL_EFFECTS.register("crimson_thirst", () -> CrimsonThirstSigilEffect.CODEC);
        SIGIL_EFFECTS.register("sympathy", () -> SympathySigilEffect.CODEC);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Constants.Mod.MODID, path);
    }

    public static void registerDeferred(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        RITUALS.register(modEventBus);
        CURSES.register(modEventBus);
        SIGIL_EFFECTS.register(modEventBus);
    }

    @Override
    public void init() {
        NeoForge.EVENT_BUS.register(new VampireHandler());
        Animus.LOGGER.debug("Initialized Witchery compatibility");
    }

    @Override
    public String getModId() {
        return "witchery";
    }
}
