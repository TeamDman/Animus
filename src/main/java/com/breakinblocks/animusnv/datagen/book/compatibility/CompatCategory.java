package com.breakinblocks.animusnv.datagen.book.compatibility;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import com.klikli_dev.modonomicon.api.datagen.ModonomiconProviderBase;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookCategoryModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookCategoryHasVisibleEntriesConditionModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookModLoadedConditionModel;
import net.minecraft.world.item.Items;

public class CompatCategory extends CategoryProvider {

    public CompatCategory(ModonomiconProviderBase parent) {
        super(parent);
    }

    @Override
    protected String[] generateEntryMap() {
        return new String[]{
                "__a_b_c_d__",
                "__e_f_g_h__",
                "__i_j_k_l__",
                "__m_n_o_p__",
                "__q_r_s_t__",
                "__u_v_w_x__",
                "__y_z______"
        };
    }

    @Override
    protected void generateEntries() {
        // Ars Nouveau
        var arcaneRune = this.add(new ArcaneRuneEntry(this).generate('a')
                .withCondition(BookModLoadedConditionModel.create().withModId("ars_nouveau")));
        var runeUnleashedNature = this.add(new RuneUnleashedNatureEntry(this).generate('b')
                .withCondition(BookModLoadedConditionModel.create().withModId("botania")));
        var magi = this.add(new MagiEntry(this).generate('c')
                .withCondition(BookModLoadedConditionModel.create().withModId("ars_nouveau")));
        var arsVitae = this.add(new ArsVitaeEntry(this).generate('j')
                .withCondition(BookModLoadedConditionModel.create().withModId("ars_nouveau")));
        // Iron's Spells
        var bloodInfusedSpellbook = this.add(new BloodInfusedSpellbookEntry(this).generate('d')
                .withCondition(BookModLoadedConditionModel.create().withModId("irons_spellbooks")));
        var sanguineScrolls = this.add(new SanguineScrollsEntry(this).generate('e')
                .withCondition(BookModLoadedConditionModel.create().withModId("irons_spellbooks")));
        var ironHeart = this.add(new IronHeartEntry(this).generate('f')
                .withCondition(BookModLoadedConditionModel.create().withModId("irons_spellbooks")));
        // Botania
        var manasteelSoul = this.add(new ManasteelSoulEntry(this).generate('g')
                .withCondition(BookModLoadedConditionModel.create().withModId("botania")));
        // Malum
        var soulStainedBlood = this.add(new SoulStainedBloodEntry(this).generate('h')
                .withCondition(BookModLoadedConditionModel.create().withModId("malum")));
        // EvilCraft
        var sanguineRectifier = this.add(new SanguineRectifierEntry(this).generate('i')
                .withCondition(BookModLoadedConditionModel.create().withModId("evilcraft")));
        var artificeModifiers = this.add(new ArtificeModifiersEntry(this).generate('k')
                .withCondition(BookModLoadedConditionModel.create().withModId("irons_artifice")));
        var crucibleRectifier = this.add(new CrucibleRectifierEntry(this).generate('l')
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery")));
        var vampiricVitaemancy = this.add(new VampiricVitaemancyEntry(this).generate('m')
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery")));
        var altarExchange = this.add(new AltarExchangeEntry(this).generate('n')
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery")));
        var severedHexes = this.add(new SeveredHexesEntry(this).generate('o')
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery")));
        var thinBlood = this.add(new ThinBloodEntry(this).generate('p')
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery")));
        var sympathy = this.add(new SigilSympathyEntry(this).generate('q')
                .withCondition(BookModLoadedConditionModel.create().withModId("witchery")));
        var auraRituals = this.add(new AuraRitualsEntry(this).generate('r'));
        var cleansing = this.add(new CleansingEntry(this).generate('s'));
        var sentientThaumaturgy = this.add(new SentientThaumaturgyEntry(this).generate('t'));
        var bloodWand = this.add(new BloodWandEntry(this).generate('u'));
        var vitaeInfusion = this.add(new VitaeInfusionEntry(this).generate('v'));
        var bloodAndPentacles = this.add(new BloodAndPentaclesEntry(this).generate('w'));
        var spiritBanishment = this.add(new SpiritBanishmentEntry(this).generate('x'));
        var bloodBoundSpirits = this.add(new BloodBoundSpiritsEntry(this).generate('y'));
        var spiritSight = this.add(new SpiritSightEntry(this).generate('z'));
    }

    @Override
    protected String categoryName() {
        return "Compatibility";
    }

    @Override
    protected BookIconModel categoryIcon() {
        return BookIconModel.create(Items.ENDER_PEARL);
    }

    @Override
    public String categoryId() {
        return "compatibility";
    }

    /**
     * Every entry in here belongs to an optional mod, so the whole tab is hidden
     * when none of those mods are installed.
     */
    @Override
    protected BookCategoryModel additionalSetup(BookCategoryModel category) {
        return super.additionalSetup(category)
                .withCondition(BookCategoryHasVisibleEntriesConditionModel.create()
                        .withCategory(category.getId()));
    }
}
