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

public class VampiricVitaemancyEntry extends EntryProvider {

    public VampiricVitaemancyEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("intro", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Vampiric Vitaemancy");
        this.pageText("A vampire bleeds differently. When a self-sacrifice wounds you, your [#](8B0000)blood pool[#]() "
                + "closes the wound a moment later, at 75 blood for each point of health.\\\n\\\nThe last 300 blood "
                + "is never spent this way. Below that, you pay in health like any mortal.\\\n\\\n[#](2E8B57)This "
                + "covers the Ritual of the Feathered Knife and an altar feeding on you. A vampire using an Orb of "
                + "Vitae pours blood straight from the pool instead.[#]()");

        this.page("thirst_recipe", () -> BookAlchemyArrayRecipePageModel.create()
                .withRecipeId1(ResourceLocation.fromNamespaceAndPath("animusnv", "array/sigil_crimson_thirst")));

        this.page("thirst", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Sigil of the Crimson Thirst");
        this.pageText("Carry this sigil and sneak and right-click to wake it. While active it refills your blood pool from "
                + "the bound [#](8B0000)Anima[#]().\\\n\\\n[#](B8860B)Cost:[#]() 5 EV for each unit of "
                + "blood\\\n[#](B8860B)Rate:[#]() up to 40 blood each second\\\n\\\nIt spends nothing while your pool "
                + "is full, and does nothing for the living.");

        this.page("ward", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Umbral Ward");
        this.pageText("A [#](8B0000)Sentient Armor[#]() upgrade that turns sunlight aside. Your armor learns it by "
                + "burning, so train it once you are strong enough to survive the sun.\\\n\\\nWhile your network can "
                + "pay, the sun does not harm you at all. If it runs dry, you burn as "
                + "usual.\\\n\\\n[#](B8860B)Cost:[#]() 500 EV each second at level 1, falling by 100 each level to 100 "
                + "EV at level 5.");
    }

    @Override
    protected String entryName() {
        return "Vampiric Vitaemancy";
    }

    @Override
    protected String entryDescription() {
        return "What Vitaemancy offers a vampire.";
    }

    @Override
    protected Pair<Integer, Integer> entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.REDSTONE);
    }

    @Override
    protected String entryId() {
        return "vampiric_vitaemancy";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery"));
    }
}
