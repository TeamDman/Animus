package com.breakinblocks.animusnv.datagen.book.compatibility;

import com.klikli_dev.modonomicon.api.datagen.CategoryProviderBase;
import com.klikli_dev.modonomicon.api.datagen.EntryBackground;
import com.klikli_dev.modonomicon.api.datagen.EntryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookEntryModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookModLoadedConditionModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel;
import com.klikli_dev.modonomicon.client.gui.book.theme.GuiSprite;
import net.minecraft.world.item.Items;

public class BloodBoundSpiritsEntry extends EntryProvider {

    public BloodBoundSpiritsEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("intro", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Vitae in the Pentacle");
        this.pageText("Some pentacle rituals draw on your Anima as well as the bowls. The EV is taken when the "
                + "ritual starts, and returned if it is interrupted. You must be the one to start "
                + "it.\\\n\\\nLook for them under Occultism's rituals in the recipe viewer, and hover over the "
                + "symbol in the corner of a ritual to see its EV cost.");

        this.page("gatherer", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Djinni Forge Gatherer");
        this.pageText("Carries dropped Spiritus to the gem in a Hellfire Forge. It also picks up items that match "
                + "the ingredients already in the forge, and ignores everything "
                + "else.\\\n\\\n[#](B8860B)Cost:[#]() 10,000 EV");

        this.page("tormentor", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Afrit Altar Tormentor");
        this.pageText("Hurts nearby creatures and sends the EV to an Ara Vitae, and stops while the altar is full. "
                + "It spares pets, named creatures, villagers, golems, familiars and other "
                + "spirits.\\\n\\\n[#](B8860B)Cost:[#]() 25,000 EV\\\n\\\nIts kills also count as offerings for "
                + "a waiting pentacle.");

        this.page("calling", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Giving Orders");
        this.pageText("Both spirits come with a Book of Calling, used like any other. Set the base and size of the "
                + "work area, and set the deposit to choose a forge or altar. Without a deposit they use the "
                + "nearest one in the work area.");

        this.page("miner", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Bound Blood Miner");
        this.pageText("A spirit for the dimensional mineshaft that finds sulfur, Raw Demonite, Spiritus Crystals "
                + "and other useful materials.\\\n\\\nWhile it is bound to you, it spends EV instead of wearing "
                + "out, and mends old damage in the mineshaft or in your inventory.\\\n\\\n[#](B8860B)Ritual "
                + "cost:[#]() 20,000 EV\\\n[#](B8860B)Upkeep:[#]() 50 EV for each point of durability");
    }

    @Override
    protected String entryName() {
        return "Blood-Bound Spirits";
    }

    @Override
    protected String entryDescription() {
        return "Spirits that work for your forge and altar.";
    }

    @Override
    protected GuiSprite entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.WRITABLE_BOOK);
    }

    @Override
    protected String entryId() {
        return "blood_bound_spirits";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("occultism"));
    }
}
