package com.breakinblocks.animusnv.datagen.book.items;

import com.breakinblocks.animusnv.registry.AnimusItems;
import com.klikli_dev.modonomicon.api.datagen.CategoryProviderBase;
import com.klikli_dev.modonomicon.api.datagen.EntryBackground;
import com.klikli_dev.modonomicon.api.datagen.EntryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel;
import com.klikli_dev.modonomicon.client.gui.book.theme.GuiSprite;

public class HellforgingEntry extends EntryProvider {

    public HellforgingEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("intro", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Hellforging");
        this.pageText("The [#](8B0000)Ritual of Hellforging[#]() also accepts the Sentient Shield, "
                + "Sentient Bow and Sentient Javelin. Each one keeps its enchantments and no longer burns "
                + "in fire or lava.\\\n\\\n"
                + "A Hellforged Sentient Bow is not the same as the [#](8B0000)Hellforged Bow[#](), a "
                + "separate weapon that runs on EV and can't be used in the ritual.");

        this.page("shield", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Sentient Shield");
        this.pageText("Axes and other attacks can no longer disable a Hellforged Sentient Shield. "
                + "You can keep blocking until it breaks.");

        this.page("weapons", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Bow and Javelin");
        this.pageText("By default, both deal [#](B8860B)30%% more damage[#]() and use "
                + "[#](B8860B)25%% less Spiritus[#]().\\\n\\\n"
                + "Arrows from the bow fly straight and vanish after five seconds. A thrown javelin "
                + "flies straight for the same time, then starts to fall.");
    }

    @Override
    protected String entryName() {
        return "Hellforging";
    }

    @Override
    protected String entryDescription() {
        return "Upgrade the Sentient Shield, Bow and Javelin.";
    }

    @Override
    protected GuiSprite entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(AnimusItems.SENTIENT_BOW.get());
    }

    @Override
    protected String entryId() {
        return "hellforging";
    }
}
