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
        this.pageText("Place a Cultivation Bed on stripped Blood Wood and add Rotcap Spores and Embercap Spores. Each batch takes 45 seconds and has a 25% base chance to grow a Bloodcap. Cut it with a Foraging Knife, or craft a picked Bloodcap into Bloodcap Spores. Plant the spores on Blood Wood, stripped Blood Wood, or a Mycelial Rune. Grind the harvest in a Mortar and Pestle for Bloodcap Powder.");

        this.page("grove", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Tending the Grove");
        this.pageText("Abundance can grow Blood Saplings and Bloodcaps. Harvest can pick the colony, and Nature's Leach leaves fungal colonies alone. Near a Neo Vitae Incense Altar, colonies count as crops for tranquility. For ordinary Mycowood, use Mycelial Mass on Blood Wood instead.");

        this.page("staff", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Staff and Pouch");
        this.pageText("At an Infusion Altar, inscribe a Blank Rune with two Bloodcap Powder and a Cobweb. Teach the rune to a staff at the Spore Altar to snare a living target with Spiritus Snare I for three seconds. Each cast costs two spores. For travel, stir Spore Dust, Bloodcap Powder and a Blood Apple eight times in a heated Fungal Cauldron. One dose of Concentrated Spores supplies eight spore power.");

        this.page("modifiers", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Blood in the Staff");
        this.pageText("Add a Self Modifier Rune to Spiritus Snare to cloak yourself in Hard Cloak for 30 seconds, or 90 seconds with Expansive as well. For a Sanguine Modifier Rune, inscribe a Blank Rune with two Bloodcap Powder, a Blood Apple and a Tabula Robur. It adds ten damage to a spell and triples its cost.");

        this.page("rune", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Mycelial Rune");
        this.pageText("In a heated Fungal Cauldron, stir a Rune of Sacrifice, a Mycelite ingot and Bloodcap Powder twelve times. Place the Mycelial Rune in an Ara Vitae rune slot. It adds 10% sacrifice yield and 10% base altar capacity. Plant spores directly on top: the rune supports all eight Sporebound colonies and Bloodcaps, even in daylight.");

        this.page("breeding", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Bred for Blood");
        this.pageText("Breed Bloodcaps for Gain. While a fully grown Bloodcap Colony stands on a Mycelial Rune in an altar slot, each point of its Gain adds another 1% sacrifice yield, up to 5% per rune. The altar notices within five seconds. Picking the colony pauses the bonus until it grows back.");

        this.page("drying", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Heat and Drying");
        this.pageText("Hang a Bloodcap on a Drying Rack for a Dried Bloodcap, a snack that grants Regeneration for five seconds. A Hellfire Forge gives off enough heat to warm a Fungal Cauldron or speed up a Drying Rack above it.");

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
        return "Cultivate Bloodcaps for staff runes, altar runes and alchemy.";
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
