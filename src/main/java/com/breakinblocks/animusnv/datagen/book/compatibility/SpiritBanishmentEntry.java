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

public class SpiritBanishmentEntry extends EntryProvider {

    public SpiritBanishmentEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("multiblock", () -> BookMultiblockPageModel.create()
                .withMultiblockId(Identifier.fromNamespaceAndPath("neovitae", "ritual/ritual_spirit_banishment"))
                .withMultiblockName("Ritual of Spirit Banishment")
                .withText(this.context().pageText()));
        this.pageText("[#](2E8B57)Use a Ritual Diviner [Dusk] for easier construction.[#]()");

        this.page("intro", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Ritual of Spirit Banishment");
        this.pageText("Sends your own bound spirits back where they came from, one at a time. Each gives twice the "
                + "Spiritus you would get by killing it with a Sentient weapon, stored in the "
                + "chunk.\\\n\\\n[#](B8860B)Activation:[#]() 2,000 EV\\\n[#](B8860B)Range:[#]() 5 "
                + "blocks\\\n\\\nAn Afrit or Marid has an even chance to leave its essence behind.");

        this.page("rules", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Before You Banish");
        this.pageText("Only spirits bound to you are taken, so move any you want to keep out of range. Whatever a "
                + "spirit carries is dropped.\\\n\\\nThe ritual waits while the chunk has no room for more "
                + "Spiritus. It ends when no spirits are left, and will not start without one.");
    }

    @Override
    protected String entryName() {
        return "Ritual of Spirit Banishment";
    }

    @Override
    protected String entryDescription() {
        return "Turns bound spirits into Spiritus.";
    }

    @Override
    protected GuiSprite entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.SOUL_LANTERN);
    }

    @Override
    protected String entryId() {
        return "spirit_banishment";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("occultism"));
    }
}
