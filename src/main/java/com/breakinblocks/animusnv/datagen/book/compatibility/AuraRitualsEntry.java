package com.breakinblocks.animusnv.datagen.book.compatibility;

import com.klikli_dev.modonomicon.api.datagen.CategoryProviderBase;
import com.klikli_dev.modonomicon.api.datagen.EntryBackground;
import com.klikli_dev.modonomicon.api.datagen.EntryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookEntryModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookModLoadedConditionModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookMultiblockPageModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

public class AuraRitualsEntry extends EntryProvider {

    public AuraRitualsEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("multiblock_ritual_bleeding_aura", () -> BookMultiblockPageModel.create()
                .withMultiblockId(ResourceLocation.fromNamespaceAndPath("neovitae", "ritual/ritual_bleeding_aura"))
                .withMultiblockName("Ritual of the Bleeding Aura")
                .withText(this.context().pageText()));
        this.pageText("[#](2E8B57)Use a Ritual Diviner for easier construction.[#]()");

        this.page("bleeding", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Ritual of the Bleeding Aura");
        this.pageText("This ritual bleeds your [#](8B0000)Anima[#]() into the air. It returns vis to its own chunk "
                + "until the aura is back to its natural strength, then "
                + "waits.\\\n\\\n[#](B8860B)Activation:[#]() 5,000 EV\\\n[#](B8860B)Cost:[#]() 200 EV for each "
                + "vis\\\n[#](B8860B)Rate:[#]() up to 1 vis every 2 seconds\\\n\\\nEvery vis also leaves 0.1 "
                + "flux behind. Flux takes up room in the aura, so clear it out if you want the vis back in "
                + "full.");

        this.page("multiblock_ritual_eldritch_will", () -> BookMultiblockPageModel.create()
                .withMultiblockId(ResourceLocation.fromNamespaceAndPath("neovitae", "ritual/ritual_eldritch_will"))
                .withMultiblockName("Ritual of Eldritch Will")
                .withText(this.context().pageText()));
        this.pageText("[#](2E8B57)Use a Ritual Diviner [Dusk] for easier construction.[#]()");

        this.page("eldritch", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Ritual of Eldritch Will");
        this.pageText("Flux hungers, and Spiritus is hunger given form. This ritual drains flux from its chunk and "
                + "the 8 around it, and stores it in its own chunk as [#](8B0000)Raw "
                + "Spiritus[#]().\\\n\\\n[#](B8860B)Activation:[#]() 5,000 EV\\\n[#](B8860B)Cost:[#]() 100 EV "
                + "each cycle\\\n[#](B8860B)Rate:[#]() up to 2 flux every 2 seconds, 1 Raw Spiritus for each "
                + "flux\\\n\\\n[#](2E8B57)It spends nothing when there is no flux to drain or the chunk is full "
                + "of Spiritus.[#]()");
    }

    @Override
    protected String entryName() {
        return "Aura and Flux Rituals";
    }

    @Override
    protected String entryDescription() {
        return "Trade EV for vis, and flux for Spiritus.";
    }

    @Override
    protected Pair<Integer, Integer> entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.AMETHYST_CLUSTER);
    }

    @Override
    protected String entryId() {
        return "aura_rituals";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("thaumaturge"));
    }
}
