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

public class SentientThaumaturgyEntry extends EntryProvider {

    public SentientThaumaturgyEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("revealing", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Revealing");
        this.pageText("Your [#](8B0000)Sentient Armor[#]() learns to see the aura. Once learned, your helmet works "
                + "as Goggles of Revealing.\\\n\\\n[#](B8860B)Training:[#]() hold a Thaumometer, or wear "
                + "Goggles of Revealing in a Curios slot, while wearing the full set.");

        this.page("conduit", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Vis Conduit");
        this.pageText("The armor carries vis for you, so wands and spells cost "
                + "less.\\\n\\\n[#](B8860B)Training:[#]() cast spells\\\n[#](B8860B)Discount:[#]() 3%% each "
                + "level, up to 15%% at level 5\\\n\\\nThis adds to the discount from any other gear you wear.");

        this.page("ward", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Runic Ward");
        this.pageText("The armor raises a shield of its own. It absorbs damage before you are hurt and slowly "
                + "recharges with EV.\\\n\\\n[#](B8860B)Training:[#]() take hits while you have absorption "
                + "hearts or a runic shield\\\n[#](B8860B)Shield:[#]() 2 points each level, up to 10 at level "
                + "5\\\n[#](B8860B)Cost:[#]() 100 EV for each point\\\n\\\nRecharging pauses for 4 seconds "
                + "after you are hurt. The ward stacks with Runic Shielding.");
    }

    @Override
    protected String entryName() {
        return "Thaumaturge's Sentient Armor";
    }

    @Override
    protected String entryDescription() {
        return "Upgrades for the working thaumaturge.";
    }

    @Override
    protected GuiSprite entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.SPYGLASS);
    }

    @Override
    protected String entryId() {
        return "sentient_thaumaturgy";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("thaumaturge"));
    }
}
