package com.breakinblocks.animusnv.datagen.book.compatibility;

import com.breakinblocks.animusnv.datagen.book.page.BookHellfireForgeRecipePageModel;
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

public class CrucibleRectifierEntry extends EntryProvider {

    public CrucibleRectifierEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("intro", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Crucible Rectifier");
        this.pageText("The [#](8B0000)Crucible Rectifier[#]() joins a witch's [#](8B0000)Blood Crucible[#]() to your own "
                + "art. Place it touching the crucible, within 10 blocks of an [#](8B0000)Ara "
                + "Vitae[#]().\\\n\\\n[#](B8860B)Empty:[#]() it pours the crucible into the altar, 1 EV for each unit "
                + "of blood. A full bottle is 300 units.\\\n\\\n[#](B8860B)Holding a bound Orb of Vitae:[#]() it fills "
                + "the crucible from the Orb's network, at 5 EV for each unit of blood.");

        this.page("use", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Using It");
        this.pageText("Right-click with a bound [#](8B0000)Orb of Vitae[#]() to insert it, and with an empty hand to take "
                + "it back.\\\n\\\nSneak and right-click with an empty hand to search for an altar again.\\\n\\\nIt "
                + "moves 30 units of blood every half second. The linked altar's [#](8B0000)Speed Runes[#]() raise "
                + "that.\\\n\\\n[#](2E8B57)Blood costs more EV to make than it gives back, so trading back and forth "
                + "loses value. All rates are configurable.[#]()");

        this.page("recipe", () -> BookHellfireForgeRecipePageModel.create()
                .withRecipeId1(ResourceLocation.fromNamespaceAndPath("animusnv", "hellfire_forge/crucible_rectifier")));
    }

    @Override
    protected String entryName() {
        return "Crucible Rectifier";
    }

    @Override
    protected String entryDescription() {
        return "Joins a Blood Crucible to your Ara Vitae and Anima.";
    }

    @Override
    protected Pair<Integer, Integer> entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.CAULDRON);
    }

    @Override
    protected String entryId() {
        return "crucible_rectifier";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery"));
    }
}
