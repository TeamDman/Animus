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

public class VitaeInfusionEntry extends EntryProvider {

    public VitaeInfusionEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("stabilise", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Steady Runes");
        this.pageText("Any rune made for an [#](8B0000)Ara Vitae[#]() also stabilises an infusion altar. Place them "
                + "in matching pairs on opposite sides of the matrix.");

        this.page("recipes", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Infusions");
        this.pageText("The Vitaemancy tab of the Thaumonomicon teaches two infusions.\\\n\\\nA Runic Sentient "
                + "Scythe becomes a Hand of Death that keeps its enchantments.\\\n\\\nAn Archmage's Blood Orb "
                + "becomes a Transcendent Blood Orb that stays bound to its owner, with no need for a top tier "
                + "altar.");

        this.page("golem", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Blood Wood Golems");
        this.pageText("Golems can be built from Blood Wood. They are light, sturdier than greatwood and hit much "
                + "harder.\\\n\\\nEach kill gives the golem's owner 5 EV for every point of the victim's max "
                + "health, up to 500 EV. This stops once the owner's Anima holds 100,000 EV.");
    }

    @Override
    protected String entryName() {
        return "Infusion and Golems";
    }

    @Override
    protected String entryDescription() {
        return "What blood lends to other arts.";
    }

    @Override
    protected GuiSprite entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.GOLD_BLOCK);
    }

    @Override
    protected String entryId() {
        return "vitae_infusion";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("thaumaturge"));
    }
}
