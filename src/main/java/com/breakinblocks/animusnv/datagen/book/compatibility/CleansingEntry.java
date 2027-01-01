package com.breakinblocks.animusnv.datagen.book.compatibility;

import com.klikli_dev.modonomicon.api.datagen.CategoryProviderBase;
import com.klikli_dev.modonomicon.api.datagen.EntryBackground;
import com.klikli_dev.modonomicon.api.datagen.EntryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookEntryModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookModLoadedConditionModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookMultiblockPageModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel;
import com.klikli_dev.modonomicon.client.gui.book.theme.GuiSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

public class CleansingEntry extends EntryProvider {

    public CleansingEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("multiblock_ritual_cleansing", () -> BookMultiblockPageModel.create()
                .withMultiblockId(Identifier.fromNamespaceAndPath("neovitae", "ritual/ritual_cleansing"))
                .withMultiblockName("Ritual of Cleansing")
                .withText(this.context().pageText()));
        this.pageText("[#](2E8B57)Needs a Ritual Diviner that can place Deus runes.[#]()");

        this.page("intro", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Ritual of Cleansing");
        this.pageText("Taint grows back for as long as its seeds live. This ritual destroys every taint seed within "
                + "16 blocks, one every 2 seconds, nearest first.\\\n\\\n[#](B8860B)Activation:[#]() 10,000 "
                + "EV\\\n[#](B8860B)Taint seed:[#]() 20 Raw Spiritus\\\n[#](B8860B)Prime taint seed:[#]() 80 "
                + "Raw Spiritus");

        this.page("after", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Cleaning Up");
        this.pageText("Once no seeds are left, the ritual scrubs the corruption out of the chunks in range for 1 "
                + "Raw Spiritus each cycle, then ends.\\\n\\\nIf the chunk runs out of Raw Spiritus the ritual "
                + "waits for more. A Ritual of Eldritch Will nearby can supply it.\\\n\\\n[#](2E8B57)It refuses "
                + "to start when there is nothing to cleanse, so no EV is wasted.[#]()");
    }

    @Override
    protected String entryName() {
        return "Ritual of Cleansing";
    }

    @Override
    protected String entryDescription() {
        return "Burns out taint at its source.";
    }

    @Override
    protected GuiSprite entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.GLOW_BERRIES);
    }

    @Override
    protected String entryId() {
        return "cleansing";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("thaumaturge"));
    }
}
