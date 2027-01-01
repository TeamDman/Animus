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

public class BloodAndPentaclesEntry extends EntryProvider {

    public BloodAndPentaclesEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("multiblock", () -> BookMultiblockPageModel.create()
                .withMultiblockId(Identifier.fromNamespaceAndPath("neovitae", "ritual/ritual_substitute_sacrifice"))
                .withMultiblockName("Ritual of Substitute Sacrifice")
                .withText(this.context().pageText()));
        this.pageText("[#](2E8B57)Use a Ritual Diviner [Dusk] for easier construction.[#]()");

        this.page("intro", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Ritual of Substitute Sacrifice");
        this.pageText("When a golden sacrificial bowl within 10 blocks is waiting for a sacrifice, this ritual pays "
                + "EV in its place. It stays active and serves one bowl at a "
                + "time.\\\n\\\n[#](B8860B)Activation:[#]() 5,000 EV\\\n[#](B8860B)Price:[#]() 2,000 to 40,000 "
                + "EV, depending on the creature\\\n[#](B8860B)Villagers:[#]() 50,000 EV");

        this.page("offerings", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Offerings by Ritual");
        this.pageText("A pentacle normally asks for a kill by your own hand. Creatures killed by the Well of "
                + "Suffering and similar rituals now count as well, as long as they die within 8 blocks of the "
                + "waiting bowl and are of the kind it wants.");

        this.page("spiritus", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Spiritus from Spirits");
        this.pageText("Killing a spirit with a Sentient weapon releases extra "
                + "Spiritus.\\\n\\\n[#](B8860B)Foliot:[#]() 5 Raw\\\n[#](B8860B)Djinni:[#]() 10 "
                + "Invictus\\\n[#](B8860B)Afrit:[#]() 25 Nihilum\\\n[#](B8860B)Marid:[#]() 60 "
                + "Vindicta\\\n[#](B8860B)Wild and possessed:[#]() 5 Ruina");
    }

    @Override
    protected String entryName() {
        return "Blood and Pentacles";
    }

    @Override
    protected String entryDescription() {
        return "Paying a pentacle with EV and ritual kills.";
    }

    @Override
    protected GuiSprite entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.GOLD_INGOT);
    }

    @Override
    protected String entryId() {
        return "blood_and_pentacles";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("occultism"));
    }
}
