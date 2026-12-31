package com.breakinblocks.animusnv.datagen.book.compatibility;

import com.breakinblocks.animusnv.datagen.book.page.BookAlchemyArrayRecipePageModel;
import com.klikli_dev.modonomicon.api.datagen.CategoryProviderBase;
import com.klikli_dev.modonomicon.api.datagen.EntryBackground;
import com.klikli_dev.modonomicon.api.datagen.EntryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookEntryModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookModLoadedConditionModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

public class SigilSympathyEntry extends EntryProvider {

    public SigilSympathyEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("recipe", () -> BookAlchemyArrayRecipePageModel.create()
                .withRecipeId1(ResourceLocation.fromNamespaceAndPath("animusnv", "array/sigil_sympathy")));

        this.page("intro", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Sigil of Sympathy");
        this.pageText("Hold this sigil in your main hand and another sigil in your off hand, and carry a filled "
                + "[#](8B0000)Taglock[#](). Right-click, and the other sigil acts on the taglock's owner wherever they "
                + "stand.\\\n\\\nIf you carry several taglocks, the first in your inventory is used, starting from the "
                + "hotbar.\\\n\\\n[#](B8860B)Cost:[#]() 500 EV, plus twice the normal cost of the other "
                + "sigil\\\n[#](B8860B)Reach:[#]() 256 blocks, in the same dimension");

        this.page("sigils", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Sigils It Can Carry");
        this.pageText("- [#](B8860B)Storm[#]() strikes the target with lightning\n\n- [#](B8860B)Phantom Chain[#]() "
                + "captures the creature\n\n- [#](B8860B)Heavenly Wrath[#]() lifts the target and drops it\n\n- "
                + "[#](B8860B)Remedium[#]() cleanses the target of harmful effects\\\n\\\nHarmful sigils respect "
                + "protected land, and cannot touch other players unless the server allows it.");
    }

    @Override
    protected String entryName() {
        return "Sigil of Sympathy";
    }

    @Override
    protected String entryDescription() {
        return "Casts another sigil through a taglock.";
    }

    @Override
    protected Pair<Integer, Integer> entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.STRING);
    }

    @Override
    protected String entryId() {
        return "sigil_sympathy";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery"));
    }
}
