package com.breakinblocks.animusnv.datagen.book.compatibility;

import com.klikli_dev.modonomicon.api.datagen.CategoryProviderBase;
import com.klikli_dev.modonomicon.api.datagen.EntryBackground;
import com.klikli_dev.modonomicon.api.datagen.EntryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel;
import com.klikli_dev.modonomicon.client.gui.book.theme.GuiSprite;
import net.minecraft.world.item.Items;

public class FungalVitaemancyEntry extends EntryProvider {

    public FungalVitaemancyEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("garden", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("The Bloodcap Garden");
        this.pageText("Place a Cultivation Bed on stripped Blood Wood. Plant a Rotcap and an Embercap, wait one minute, then pick the Bloodcap. Plant it on Blood Wood, stripped Blood Wood, or a Mycelial Rune to start a colony. Harvest mature colonies and grind the caps in a Mortar for Bloodcap Powder.");

        this.page("grove", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Tending the Grove");
        this.pageText("Abundance can grow Blood Saplings and Bloodcaps. Harvest can pick the colony, and Nature's Leach leaves fungal colonies alone. Near a Neo Vitae Incense Altar, colonies count as crops for tranquility. For ordinary Mycowood, use Mycelial Mass on Blood Wood instead.");

        this.page("staff", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Staff and Pouch");
        this.pageText("Imprint a staff with Bloodcap Powder to snare a living target with Spiritus Snare I for three seconds. Each cast costs two spores. For travel, stir Spore Dust, Bloodcap Powder and a Blood Apple eight times in a heated Infusion Basin. One dose of Concentrated Spores supplies eight spore power.");

        this.page("rune", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Mycelial Rune");
        this.pageText("In a heated Infusion Basin, stir a Rune of Sacrifice, a Mycelite ingot and Bloodcap Powder twelve times. Place the Mycelial Rune in an Ara Vitae rune slot. It adds 10% sacrifice yield and 10% base altar capacity. Plant mushrooms directly on top: the rune supports all six Sporebound colonies and Bloodcaps, even in daylight.");

        this.page("alchemy", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Fungal Alchemy");
        this.pageText("At the Tabula Vitae, combine a Rotcap, a Bloodcap, sugar cane and sugar for the Growth Reagent. This uses the usual tier-two orb, 2,000 EV and 200 ticks.");
    }

    @Override
    protected String entryName() {
        return "Fungal Vitaemancy";
    }

    @Override
    protected String entryDescription() {
        return "Cultivate Bloodcaps for staff imprints, altar runes and alchemy.";
    }

    @Override
    protected GuiSprite entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.RED_MUSHROOM);
    }

    @Override
    protected String entryId() {
        return "fungal_vitaemancy";
    }
}
