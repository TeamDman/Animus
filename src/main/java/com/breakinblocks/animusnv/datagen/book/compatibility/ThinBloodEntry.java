package com.breakinblocks.animusnv.datagen.book.compatibility;

import com.klikli_dev.modonomicon.api.datagen.CategoryProviderBase;
import com.klikli_dev.modonomicon.api.datagen.EntryBackground;
import com.klikli_dev.modonomicon.api.datagen.EntryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookEntryModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookModLoadedConditionModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.item.Items;

public class ThinBloodEntry extends EntryProvider {

    public ThinBloodEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("intro", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Curse of Thin Blood");
        this.pageText("Cast with a [#](8B0000)Witches' Altar[#]() and a filled [#](8B0000)Taglock[#](), this curse makes "
                + "the victim's [#](8B0000)Anima[#]() leak.\\\n\\\nWhenever EV is spent from their network, half as "
                + "much again is lost with it. The extra loss never wounds them, but it empties the network "
                + "quickly.\\\n\\\nA voodoo protection poppet guards against it, and the [#](4A0080)Ritual of Severed "
                + "Hexes[#]() removes it.");

        this.page("casting", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Casting It");
        this.pageText("Draw the same circle used for the Curse of Fragility: infernal chalk around a golden heart. It "
                + "needs 3,000 altar power, a cat and a thunderstorm.\\\n\\\nOffer these at the center:\n\n- A filled "
                + "Taglock\n\n- Exhale of the Horned One\n\n- Tabula Animata\n\n- Ghast Tear\n\n- Brew of the Grotesque");
    }

    @Override
    protected String entryName() {
        return "Curse of Thin Blood";
    }

    @Override
    protected String entryDescription() {
        return "A curse that bleeds the victim's Anima.";
    }

    @Override
    protected Pair<Integer, Integer> entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.GHAST_TEAR);
    }

    @Override
    protected String entryId() {
        return "thin_blood";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery"));
    }
}
