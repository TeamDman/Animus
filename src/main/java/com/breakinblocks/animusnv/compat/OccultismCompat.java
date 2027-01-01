package com.breakinblocks.animusnv.compat;

import com.breakinblocks.animusnv.Animus;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.occultism.AltarTormentorJob;
import com.breakinblocks.animusnv.compat.occultism.BloodBookOfCallingItem;
import com.breakinblocks.animusnv.compat.occultism.BoundBloodMinerItem;
import com.breakinblocks.animusnv.compat.occultism.ForgeGathererJob;
import com.breakinblocks.animusnv.compat.occultism.OccultismHandler;
import com.breakinblocks.animusnv.compat.occultism.PentacleCost;
import com.breakinblocks.animusnv.compat.occultism.PentacleRitualItem;
import com.breakinblocks.animusnv.compat.occultism.RitualSpiritBanishment;
import com.breakinblocks.animusnv.compat.occultism.RitualSubstituteSacrifice;
import com.breakinblocks.animusnv.compat.occultism.SpiritPactHandler;
import com.breakinblocks.animusnv.compat.occultism.ThirdEyeSigilEffect;
import com.breakinblocks.animusnv.compat.occultism.VitaeCraftRitual;
import com.breakinblocks.animusnv.compat.occultism.VitaeSummonRitual;
import com.breakinblocks.neovitae.api.registry.NeoVitaeRegistries;
import com.breakinblocks.neovitae.api.sigil.ISigilEffect;
import com.breakinblocks.neovitae.common.item.sigil.SigilItem;
import com.breakinblocks.neovitae.registry.SigilTypeRegistry;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualRegistry;
import com.klikli_dev.occultism.client.entities.SpiritJobClient;
import com.klikli_dev.occultism.common.entity.job.SpiritJobFactory;
import com.klikli_dev.occultism.common.ritual.RitualFactory;
import com.klikli_dev.occultism.registry.OccultismRituals;
import com.klikli_dev.occultism.registry.OccultismSpiritJobs;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public class OccultismCompat implements ICompatModule {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.createItems(Constants.Mod.MODID);
    public static final DeferredRegister<Ritual> RITUALS =
        DeferredRegister.create(RitualRegistry.RITUAL_REGISTRY_KEY, Constants.Mod.MODID);
    public static final DeferredRegister<RitualFactory> PENTACLE_RITUALS =
        DeferredRegister.create(OccultismRituals.RITUAL_FACTORIES_KEY, Constants.Mod.MODID);
    public static final DeferredRegister<SpiritJobFactory> JOBS =
        DeferredRegister.create(OccultismSpiritJobs.JOBS_KEY, Constants.Mod.MODID);
    @SuppressWarnings("unchecked")
    public static final DeferredRegister<MapCodec<? extends ISigilEffect>> SIGIL_EFFECTS =
        DeferredRegister.create(
            (ResourceKey<Registry<MapCodec<? extends ISigilEffect>>>) (ResourceKey<?>) NeoVitaeRegistries.SIGIL_EFFECT_TYPE_KEY,
            Constants.Mod.MODID
        );

    public static final DeferredHolder<Item, SigilItem> SIGIL_THIRD_EYE =
        ITEMS.register("sigil_third_eye", () -> new SigilItem(SigilTypeRegistry.key(id("third_eye"))));

    public static final DeferredHolder<Item, BoundBloodMinerItem> BOUND_BLOOD_MINER =
        ITEMS.register("bound_blood_miner", () -> new BoundBloodMinerItem(new Item.Properties()));

    public static final DeferredHolder<Item, BloodBookOfCallingItem> BOOK_FORGE_GATHERER =
        ITEMS.register("book_of_calling_forge_gatherer",
            () -> new BloodBookOfCallingItem(new Item.Properties(), "item.animusnv.book_of_calling_forge_gatherer",
                spirit -> spirit.getJob().orElse(null) instanceof ForgeGathererJob));

    public static final DeferredHolder<Item, BloodBookOfCallingItem> BOOK_ALTAR_TORMENTOR =
        ITEMS.register("book_of_calling_altar_tormentor",
            () -> new BloodBookOfCallingItem(new Item.Properties(), "item.animusnv.book_of_calling_altar_tormentor",
                spirit -> spirit.getJob().orElse(null) instanceof AltarTormentorJob));

    public static final DeferredHolder<SpiritJobFactory, SpiritJobFactory> FORGE_GATHERER =
        JOBS.register("forge_gatherer", () -> new SpiritJobFactory(ForgeGathererJob::new, SpiritJobClient.create()));

    public static final DeferredHolder<SpiritJobFactory, SpiritJobFactory> ALTAR_TORMENTOR =
        JOBS.register("altar_tormentor", () -> new SpiritJobFactory(AltarTormentorJob::new, SpiritJobClient.create()));

    public static final DeferredHolder<Ritual, RitualSubstituteSacrifice> SUBSTITUTE_SACRIFICE =
        RITUALS.register(Constants.Rituals.SUBSTITUTE_SACRIFICE, RitualSubstituteSacrifice::new);

    public static final DeferredHolder<Ritual, RitualSpiritBanishment> SPIRIT_BANISHMENT =
        RITUALS.register(Constants.Rituals.SPIRIT_BANISHMENT, RitualSpiritBanishment::new);

    static {
        for (String dummy : new String[]{
            "summon_forge_gatherer", "summon_altar_tormentor", "craft_bound_blood_miner",
            "craft_fragment_healing", "craft_spiritus_gem_greater", "craft_activation_crystal_awakened"
        }) {
            ITEMS.register("ritual_dummy/" + dummy, () -> new PentacleRitualItem(new Item.Properties()));
        }
        PENTACLE_RITUALS.register("vitae_craft", () -> new RitualFactory(VitaeCraftRitual::new));
        PENTACLE_RITUALS.register("vitae_summon", () -> new RitualFactory(VitaeSummonRitual::new));
        SIGIL_EFFECTS.register("third_eye", () -> ThirdEyeSigilEffect.CODEC);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.Mod.MODID, path);
    }

    public static void registerDeferred(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        RITUALS.register(modEventBus);
        PENTACLE_RITUALS.register(modEventBus);
        JOBS.register(modEventBus);
        SIGIL_EFFECTS.register(modEventBus);
        modEventBus.addListener(RegisterDataMapTypesEvent.class, event -> event.register(PentacleCost.EV_COST));
    }

    @Override
    public void init() {
        NeoForge.EVENT_BUS.register(new OccultismHandler());
        NeoForge.EVENT_BUS.register(new SpiritPactHandler());
        Animus.LOGGER.debug("Initialized Occultism compatibility");
    }

    @Override
    public String getModId() {
        return "occultism";
    }
}
