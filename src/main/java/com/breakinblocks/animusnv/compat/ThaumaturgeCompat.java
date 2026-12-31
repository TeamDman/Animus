package com.breakinblocks.animusnv.compat;

import com.breakinblocks.animusnv.Animus;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.thaumaturge.BloodWandRodUpdate;
import com.breakinblocks.animusnv.compat.thaumaturge.RitualBleedingAura;
import com.breakinblocks.animusnv.compat.thaumaturge.RitualCleansing;
import com.breakinblocks.animusnv.compat.thaumaturge.RitualEldritchWill;
import com.breakinblocks.animusnv.compat.thaumaturge.SentientThaumaturgeHandler;
import com.breakinblocks.animusnv.compat.thaumaturge.ThaumaturgeHandler;
import com.breakinblocks.animusnv.compat.thaumaturge.VitaeAspectContributor;
import com.breakinblocks.animusnv.registry.AnimusBlocks;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualRegistry;
import com.leclowndu93150.thaumaturge.api.aspect.RegisterAspectContributorsEvent;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.golems.parts.GolemMaterial;
import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.leclowndu93150.thaumaturge.content.wands.ItemWandCap;
import com.leclowndu93150.thaumaturge.content.wands.ItemWandRod;
import com.leclowndu93150.thaumaturge.registry.TTGolemTraits;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class ThaumaturgeCompat implements ICompatModule {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.createItems(Constants.Mod.MODID);
    public static final DeferredRegister<Ritual> RITUALS =
        DeferredRegister.create(RitualRegistry.RITUAL_REGISTRY_KEY, Constants.Mod.MODID);
    public static final DeferredRegister<WandRod> RODS =
        DeferredRegister.create(WandRod.REGISTRY_KEY, Constants.Mod.MODID);
    public static final DeferredRegister<WandCap> CAPS =
        DeferredRegister.create(WandCap.REGISTRY_KEY, Constants.Mod.MODID);
    public static final DeferredRegister<GolemMaterial> GOLEM_MATERIALS =
        DeferredRegister.create(GolemMaterial.REGISTRY_KEY, Constants.Mod.MODID);
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Constants.Mod.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> REVEALING_GRANTED =
        DATA_COMPONENTS.register("revealing_granted", () -> DataComponentType.<Unit>builder()
            .persistent(Codec.unit(Unit.INSTANCE))
            .networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
            .build());

    private static final ResourceLocation BLOOD_ROD_RESEARCH = id("vitae_wand_rod");
    private static final ResourceLocation BLOOD_ROD_TEXTURE = id("textures/models/wand_rod_blood_wood.png");

    public static final DeferredHolder<WandRod, WandRod> BLOOD_ROD = RODS.register("blood_wood", () -> new WandRod(
        100, 9, BLOOD_ROD_TEXTURE, new BloodWandRodUpdate(), false, false, false, BLOOD_ROD_RESEARCH));

    public static final DeferredHolder<WandRod, WandRod> BLOOD_STAFF = RODS.register("blood_wood_staff", () -> new WandRod(
        225, 20, BLOOD_ROD_TEXTURE, new BloodWandRodUpdate(), false, true, false, BLOOD_ROD_RESEARCH));

    public static final DeferredHolder<WandCap, WandCap> SANGUINE_CAP = CAPS.register("sanguine", () -> new WandCap(
        0.95F, List.of(TTAspects.AQUA, TTAspects.PERDITIO), 0.8F, 7, id("textures/models/wand_cap_sanguine.png")));

    public static final DeferredHolder<Item, ItemWandRod> BLOOD_ROD_ITEM =
        ITEMS.register("wand_rod_blood_wood", () -> new ItemWandRod(new Item.Properties(), BLOOD_ROD));

    public static final DeferredHolder<Item, ItemWandRod> BLOOD_STAFF_ITEM =
        ITEMS.register("staff_rod_blood_wood", () -> new ItemWandRod(new Item.Properties(), BLOOD_STAFF));

    public static final DeferredHolder<Item, ItemWandCap> SANGUINE_CAP_ITEM =
        ITEMS.register("wand_cap_sanguine", () -> new ItemWandCap(new Item.Properties(), SANGUINE_CAP));

    public static final DeferredHolder<GolemMaterial, GolemMaterial> BLOOD_GOLEM = GOLEM_MATERIALS.register("blood_wood",
        () -> new GolemMaterial(
            List.of(id("vitae_golem")),
            id("textures/block/bloodwood_planks.png"),
            0x7A1620,
            12,
            4,
            5,
            () -> new ItemStack(AnimusBlocks.BLOCK_BLOOD_WOOD_PLANKS.get()),
            () -> new ItemStack(TTItems.MECHANISM_SIMPLE.get()),
            List.of(TTGolemTraits.LIGHT)));

    public static final DeferredHolder<Ritual, RitualEldritchWill> ELDRITCH_WILL =
        RITUALS.register(Constants.Rituals.ELDRITCH, RitualEldritchWill::new);

    public static final DeferredHolder<Ritual, RitualBleedingAura> BLEEDING_AURA =
        RITUALS.register(Constants.Rituals.BLEEDING_AURA, RitualBleedingAura::new);

    public static final DeferredHolder<Ritual, RitualCleansing> CLEANSING =
        RITUALS.register(Constants.Rituals.CLEANSING, RitualCleansing::new);

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.Mod.MODID, path);
    }

    public static void registerDeferred(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        RITUALS.register(modEventBus);
        RODS.register(modEventBus);
        CAPS.register(modEventBus);
        GOLEM_MATERIALS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        modEventBus.addListener(RegisterAspectContributorsEvent.class,
            event -> event.register(new VitaeAspectContributor()));
    }

    @Override
    public void init() {
        NeoForge.EVENT_BUS.register(new ThaumaturgeHandler());
        NeoForge.EVENT_BUS.register(new SentientThaumaturgeHandler());
        Animus.LOGGER.debug("Initialized Thaumaturge compatibility");
    }

    @Override
    public String getModId() {
        return "thaumaturge";
    }
}
