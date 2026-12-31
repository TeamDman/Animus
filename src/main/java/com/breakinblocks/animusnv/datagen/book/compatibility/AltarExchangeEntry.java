package com.breakinblocks.animusnv.datagen.book.compatibility;

import com.klikli_dev.modonomicon.api.datagen.CategoryProviderBase;
import com.klikli_dev.modonomicon.api.datagen.EntryBackground;
import com.klikli_dev.modonomicon.api.datagen.EntryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookEntryModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookModLoadedConditionModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookMultiblockPageModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

public class AltarExchangeEntry extends EntryProvider {

    public AltarExchangeEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("verdant_multiblock", () -> BookMultiblockPageModel.create()
                .withMultiblockId(ResourceLocation.fromNamespaceAndPath("neovitae", "ritual/ritual_verdant_altar"))
                .withMultiblockName("Ritual of the Verdant Altar")
                .withText(this.context().pageText()));
        this.pageText("[#](2E8B57)Use a Ritual Diviner [Dusk] for easier construction.[#]()");

        this.page("verdant", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Ritual of the Verdant Altar");
        this.pageText("Feeds a [#](8B0000)Witches' Altar[#]() within 10 blocks on [#](4A0080)Raw Spiritus[#]() from the "
                + "chunk.\\\n\\\n[#](B8860B)Activation:[#]() 1,000 EV\\\n[#](B8860B)Exchange:[#]() 50 altar power for "
                + "each point of Raw Spiritus\\\n[#](B8860B)Limit:[#]() 2 Raw Spiritus each second\\\n\\\nNothing is "
                + "spent while the altar is full.");

        this.page("withered_multiblock", () -> BookMultiblockPageModel.create()
                .withMultiblockId(ResourceLocation.fromNamespaceAndPath("neovitae", "ritual/ritual_withered_altar"))
                .withMultiblockName("Ritual of the Withered Altar")
                .withText(this.context().pageText()));
        this.pageText("[#](2E8B57)Use a Ritual Diviner [Dusk] for easier construction.[#]()");

        this.page("withered", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Ritual of the Withered Altar");
        this.pageText("The reverse. It draws power from the altar and gathers it in the chunk as [#](4A0080)Raw "
                + "Spiritus[#]().\\\n\\\n[#](B8860B)Activation:[#]() 1,000 EV\\\n[#](B8860B)Exchange:[#]() 200 altar "
                + "power for each point of Raw Spiritus\\\n[#](B8860B)Limit:[#]() 1 Raw Spiritus each second\\\n\\\nIt "
                + "stops once the chunk holds all the Raw Spiritus it can.\\\n\\\n[#](2E8B57)Both exchange rates are "
                + "configurable. By default a round trip loses three quarters of its value.[#]()");
    }

    @Override
    protected String entryName() {
        return "Verdant and Withered Altars";
    }

    @Override
    protected String entryDescription() {
        return "Trade Spiritus for a Witches' Altar's power, and back.";
    }

    @Override
    protected Pair<Integer, Integer> entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.OAK_SAPLING);
    }

    @Override
    protected String entryId() {
        return "altar_exchange";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery"));
    }
}
