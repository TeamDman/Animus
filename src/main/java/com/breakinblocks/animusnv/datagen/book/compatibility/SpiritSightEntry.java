package com.breakinblocks.animusnv.datagen.book.compatibility;

import com.klikli_dev.modonomicon.api.datagen.CategoryProviderBase;
import com.klikli_dev.modonomicon.api.datagen.EntryBackground;
import com.klikli_dev.modonomicon.api.datagen.EntryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookEntryModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookModLoadedConditionModel;
import com.breakinblocks.animusnv.datagen.book.page.BookAlchemyArrayRecipePageModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel;
import com.klikli_dev.modonomicon.client.gui.book.theme.GuiSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

public class SpiritSightEntry extends EntryProvider {

    public SpiritSightEntry(CategoryProviderBase parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        this.page("recipe", () -> BookAlchemyArrayRecipePageModel.create()
                .withRecipeId1(Identifier.fromNamespaceAndPath("animusnv", "array/sigil_third_eye"))
                .withText(this.context().pageText()));
        this.pageText("Crafted in an Alchemy Array.");

        this.page("sigil", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Sigil of the Third Eye");
        this.pageText("Sneak + right-click to toggle the sigil on or off. While active, it grants "
                + "[#](8B0000)Third Eye[#](), revealing blocks that belong to "
                + "the Otherworld.\\\n\\\n[#](B8860B)Upkeep:[#]() 10 EV each second");

        this.page("pact", () -> BookTextPageModel.create()
                .withTitle(this.context().pageTitle())
                .withText(this.context().pageText()));
        this.pageTitle("Spirit Pact");
        this.pageText("Your [#](8B0000)Sentient Armor[#]() shares in the bond with your familiar and strengthens "
                + "every effect it gives you.\\\n\\\n[#](B8860B)Training:[#]() keep a familiar within 8 blocks, "
                + "or in a worn familiar ring, while wearing the full set\\\n[#](B8860B)Level 1:[#]() effects "
                + "are one level stronger\\\n[#](B8860B)Level 2:[#]() you also gain Third "
                + "Eye\\\n[#](B8860B)Level 3:[#]() effects are two levels stronger");
    }

    @Override
    protected String entryName() {
        return "Spirit Pact and Third Eye";
    }

    @Override
    protected String entryDescription() {
        return "Seeing the Otherworld and strengthening your familiar.";
    }

    @Override
    protected GuiSprite entryBackground() {
        return EntryBackground.DEFAULT;
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.ENDER_EYE);
    }

    @Override
    protected String entryId() {
        return "spirit_sight";
    }

    @Override
    protected BookEntryModel additionalSetup(BookEntryModel entry) {
        return super.additionalSetup(entry)
                .withCondition(BookModLoadedConditionModel.create().withModId("occultism"));
    }
}
