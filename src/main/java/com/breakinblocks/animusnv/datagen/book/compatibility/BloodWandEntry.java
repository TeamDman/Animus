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

public class BloodWandEntry extends EntryProvider {

    public BloodWandEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("rod", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Blood Wood Rod");
        this.pageText("A wand or staff with a Blood Wood core is fed by the [#](8B0000)Anima[#]() of whoever "
                + "carries it.\\\n\\\nWhile carried it refills 1 vis each second, lowest aspect first, for 50 "
                + "EV.\\\n\\\nWhen a spell needs more vis than the wand holds, EV pays the difference at the "
                + "same price and the spell is cast anyway.");

        this.page("limits", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Limits");
        this.pageText("[#](B8860B)Wand capacity:[#]() 100 vis\\\n[#](B8860B)Staff capacity:[#]() 225 vis\\\n\\\nA "
                + "single cast can never use more of one aspect than the wand can hold. Digging, crafting and "
                + "other wand work only use the vis already stored.\\\n\\\n[#](2E8B57)The recipes are in the "
                + "Vitaemancy tab of the Thaumonomicon.[#]()");

        this.page("cap", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Sanguine Cap");
        this.pageText("Sanguine Caps make a wand spend 5%% less vis on every aspect, and 20%% less on Aqua and "
                + "Perditio.");
    }

    @Override
    protected String entryName() {
        return "Blood Wood Wands";
    }

    @Override
    protected String entryDescription() {
        return "Wands that drink from your Anima.";
    }

    @Override
    protected GuiSprite entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.STICK);
    }

    @Override
    protected String entryId() {
        return "blood_wand";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("thaumaturge"));
    }
}
