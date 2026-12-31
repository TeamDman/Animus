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

public class SeveredHexesEntry extends EntryProvider {

    public SeveredHexesEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("multiblock", () -> BookMultiblockPageModel.create()
                .withMultiblockId(ResourceLocation.fromNamespaceAndPath("neovitae", "ritual/ritual_severed_hexes"))
                .withMultiblockName("Ritual of Severed Hexes")
                .withText(this.context().pageText()));
        this.pageText("[#](2E8B57)Use a Ritual Diviner [Dusk] for easier construction.[#]()");

        this.page("intro", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Ritual of Severed Hexes");
        this.pageText("A curse is a thread tied to your blood. This ritual cuts it, at a price.\\\n\\\nEvery Witchery "
                + "curse on every player within 5 blocks is removed at once, no matter how strong the witch who cast "
                + "it. The ritual then ends.\\\n\\\n[#](B8860B)Activation:[#]() 10,000 EV\\\n\\\n[#](2E8B57)It refuses "
                + "to start unless a cursed player is in range, so no EV is wasted.[#]()");
    }

    @Override
    protected String entryName() {
        return "Ritual of Severed Hexes";
    }

    @Override
    protected String entryDescription() {
        return "Cuts every curse from the players in range.";
    }

    @Override
    protected Pair<Integer, Integer> entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.SHEARS);
    }

    @Override
    protected String entryId() {
        return "severed_hexes";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery"));
    }
}
