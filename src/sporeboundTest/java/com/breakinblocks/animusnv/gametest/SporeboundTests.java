package com.breakinblocks.animusnv.gametest;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.gametest.base.AnimusTestRegistrar;
import com.breakinblocks.animusnv.registry.AnimusBlocks;
import com.breakinblocks.animusnv.rituals.RitualNaturesLeach;
import com.breakinblocks.neovitae.common.block.NVBlocks;
import com.breakinblocks.neovitae.common.blockentity.AraVitaeTile;
import com.breakinblocks.neovitae.common.datamap.TranquilityHelper;
import com.breakinblocks.neovitae.common.effect.NVMobEffects;
import com.breakinblocks.neovitae.common.structure.NVMultiblock;
import com.breakinblocks.neovitae.incense.EnumTranquilityType;
import com.breakinblocks.neovitae.util.AltarUtil;
import dev.traverse.sporebound.api.SporePower;
import dev.traverse.sporebound.breeding.SporeItem;
import dev.traverse.sporebound.breeding.SporeStats;
import dev.traverse.sporebound.breeding.Spores;
import dev.traverse.sporebound.cultivation.ColonyBlock;
import dev.traverse.sporebound.cultivation.ColonyEntity;
import dev.traverse.sporebound.cultivation.ColonyGrowth;
import dev.traverse.sporebound.cultivation.CrossbreedingRecipe;
import dev.traverse.sporebound.processing.BasinEntity;
import dev.traverse.sporebound.processing.DryingRecipe;
import dev.traverse.sporebound.processing.InfusingRecipe;
import dev.traverse.sporebound.rune.InscribingRecipe;
import dev.traverse.sporebound.rune.Rune;
import dev.traverse.sporebound.spell.Imbued;
import dev.traverse.sporebound.spell.Modifier;
import dev.traverse.sporebound.spell.Spell;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.levelgen.feature.AbstractHugeMushroomFeature;
import net.minecraft.world.phys.EntityHitResult;

import java.util.List;

public final class SporeboundTests {
    public static void register(AnimusTestRegistrar r) {
        r.add("bloodcap_cultivation_and_tranquility", SporeboundTests::cultivation);
        r.add("mycelial_rune_updates_altar", SporeboundTests::altar);
        r.add("mycelial_rune_grows_mushrooms", SporeboundTests::mushrooms);
        r.add("bloodcap_fuel_and_snare", SporeboundTests::fuelAndSnare);
        r.add("bloodcap_spores_keep_their_stats", SporeboundTests::spores);
        r.add("bloodcap_gain_raises_sacrifice_yield", SporeboundTests::breedingBonus);
        r.add("sanguine_modifier_strengthens_spells", SporeboundTests::sanguine);
        r.add("bloodcap_drying_and_forge_heat", SporeboundTests::dryingAndHeat);
    }

    private static Recipe<?> recipe(GameTestHelper h, String name) {
        return h.getLevel().getServer().getRecipeManager()
                .byKey(ResourceKey.create(Registries.RECIPE, Constants.rl("sporebound/" + name)))
                .orElseThrow().value();
    }

    private static ItemStack stack(String id) {
        return BuiltInRegistries.ITEM.getValue(Identifier.parse(id)).getDefaultInstance();
    }

    private static void cultivation(GameTestHelper h) {
        var breed = (CrossbreedingRecipe) recipe(h, "bloodcap");
        var parents = new CrossbreedingRecipe.Input(stack("sporebound:rotcap_spores"), stack("sporebound:embercap_spores"));
        var level = h.getLevel();
        var bed = h.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(bed.below(), AnimusBlocks.BLOCK_BLOOD_WOOD.get().defaultBlockState());
        h.assertTrue(!breed.fits(level, bed), "Breeding requires stripped Blood Wood");
        level.setBlockAndUpdate(bed.below(), AnimusBlocks.BLOCK_BLOOD_WOOD_STRIPPED.get().defaultBlockState());
        h.assertTrue(breed.fits(level, bed) && breed.matches(parents, level), "Rotcap and Embercap spores breed on stripped wood");
        var colony = BuiltInRegistries.BLOCK.getValue(Constants.rl("bloodcap_colony"));
        h.assertTrue(breed.assemble(parents).is(ColonyGrowth.of(colony).spores()), "Offspring plants the new colony");
        for (var id : List.of("animusnv:bloodcap_colony", "sporebound:rotcap_colony")) {
            var block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(id));
            h.assertTrue(!RitualNaturesLeach.isConsumable(block), "Nature's Leach preserves " + id);
            h.assertTrue(TranquilityHelper.getTranquilityValue(block).type() == EnumTranquilityType.CROP,
                    "Incense altar recognizes " + id);
        }
        recipe(h, "reagent_growth");
        recipe(h, "bloodcap_powder");
        h.succeed();
    }

    private static void breedingBonus(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos, NVBlocks.ARA_VITAE.block().get().defaultBlockState());
        var altar = (AraVitaeTile) level.getBlockEntity(pos);
        BlockPos slot = null;
        for (var component : NVMultiblock.TIER_LIST[1].components()) {
            if (component.isUpgrade()) {
                slot = pos.offset(component.pos());
                break;
            }
        }
        level.setBlockAndUpdate(slot, BuiltInRegistries.BLOCK.getValue(Constants.rl("mycelial_rune")).defaultBlockState());
        var plant = slot.above();
        var colony = (ColonyBlock) BuiltInRegistries.BLOCK.getValue(Constants.rl("bloodcap_colony"));
        h.assertTrue(colony.plant(level, plant, new SporeStats(0, 5, 0), true), "Bloodcaps plant on the rune");
        assertSacrificeBonus(h, altar, pos, 0.10f, "A young colony adds nothing");
        level.setBlockAndUpdate(plant, colony.defaultBlockState().setValue(ColonyBlock.AGE, 3));
        assertSacrificeBonus(h, altar, pos, 0.15f, "Five Gain adds 5%");
        ColonyBlock.pick(level, plant, null);
        assertSacrificeBonus(h, altar, pos, 0.10f, "Picking the colony removes the bonus");
        level.removeBlock(plant, false);
        var other = (ColonyBlock) BuiltInRegistries.BLOCK.getValue(Identifier.parse("sporebound:rotcap_colony"));
        h.assertTrue(other.plant(level, plant, new SporeStats(0, 5, 0), true), "Rotcaps plant on the rune");
        level.setBlockAndUpdate(plant, other.defaultBlockState().setValue(ColonyBlock.AGE, 3));
        assertSacrificeBonus(h, altar, pos, 0.10f, "Other mushrooms add nothing");
        h.succeed();
    }

    private static void assertSacrificeBonus(GameTestHelper h, AraVitaeTile altar, BlockPos pos, float expected, String message) {
        var scan = AltarUtil.scanForRunes(1, h.getLevel(), pos);
        altar.calculateStats(scan.runeCounts(), scan.runeInstances());
        h.assertTrue(Math.abs(altar.getSacrificeBonus() - expected) < 0.0001f, message + ", got " + altar.getSacrificeBonus());
    }

    private static void sanguine(GameTestHelper h) {
        var level = h.getLevel();
        var id = Constants.rl("sanguine");
        var modifier = Modifier.find(level.registryAccess(), id);
        h.assertTrue(modifier != null && modifier.harm() == 10 && modifier.fuelMultiplier() == 3, "Sanguine modifier loads");
        var inscribing = (InscribingRecipe) recipe(h, "sanguine_rune");
        var input = new InscribingRecipe.Input(stack("sporebound:blank_rune"), List.of(stack("neovitae:tabula_robur"),
                stack("animusnv:blood_apple"), stack("animusnv:bloodcap_powder"), stack("animusnv:bloodcap_powder")));
        h.assertTrue(inscribing.matches(input, level) && Rune.of(inscribing.assemble(input)).modifier()
                .filter(id::equals).isPresent(), "Inscribing yields the Sanguine rune");
        var ready = new Imbued(Constants.rl("spiritus_snare"), List.of(id)).ready(level.registryAccess());
        h.assertTrue(ready != null && ready.cost() == 6 && ready.harm() == 10, "Sanguine triples cost and adds ten damage");
        h.succeed();
    }

    private static void dryingAndHeat(GameTestHelper h) {
        var level = h.getLevel();
        var drying = (DryingRecipe) recipe(h, "dried_bloodcap");
        var input = new SingleRecipeInput(stack("animusnv:bloodcap"));
        h.assertTrue(drying.matches(input, level) && drying.assemble(input).is(stack("animusnv:dried_bloodcap").getItem()),
                "A Bloodcap dries into a Dried Bloodcap");
        var pos = h.absolutePos(new BlockPos(2, 2, 2));
        h.assertTrue(!BasinEntity.heatedFromBelow(level, pos.above()), "No heat without a source");
        level.setBlockAndUpdate(pos, BuiltInRegistries.BLOCK.getValue(Identifier.parse("neovitae:hellfire_forge")).defaultBlockState());
        h.assertTrue(BasinEntity.heatedFromBelow(level, pos.above()), "The Hellfire Forge heats the block above");
        h.succeed();
    }

    private static void spores(GameTestHelper h) {
        var level = h.getLevel();
        var soil = h.absolutePos(new BlockPos(2, 2, 2));
        var plant = soil.above();
        var wood = AnimusBlocks.BLOCK_BLOOD_WOOD.get().defaultBlockState();
        level.setBlockAndUpdate(soil, wood);
        var item = stack("animusnv:bloodcap_spores");
        recipe(h, "bloodcap_spores");
        h.assertTrue(Spores.of(item) != null && Spores.of(item).mushroom() == stack("animusnv:bloodcap").getItem(),
                "The Cultivation Bed accepts Bloodcap Spores");
        var colony = SporeItem.colonyFor(item, wood);
        h.assertTrue(colony == BuiltInRegistries.BLOCK.getValue(Constants.rl("bloodcap_colony")), "Spores plant on Blood Wood");
        var stats = new SporeStats(3, 2, 1);
        h.assertTrue(colony.plant(level, plant, stats, true), "The colony can be planted");
        h.assertTrue(level.getBlockEntity(plant) instanceof ColonyEntity, "The colony stores its stats");
        level.setBlockAndUpdate(plant, colony.defaultBlockState().setValue(ColonyBlock.AGE, 3));
        var cut = ColonyBlock.cut(level, plant, null);
        h.assertTrue(cut.is(item.getItem()) && SporeStats.of(cut).equals(stats), "Cut spores keep the colony's stats");
        level.removeBlock(plant, false);
        h.assertTrue(colony.plant(level, plant, SporeStats.ZERO, true), "The colony can be replanted");
        level.setBlockAndUpdate(plant, colony.defaultBlockState().setValue(ColonyBlock.AGE, 3));
        h.assertTrue(ItemStack.isSameItemSameComponents(ColonyBlock.cut(level, plant, null), item),
                "Plain cut spores stack with crafted spores");
        h.succeed();
    }

    private static void mushrooms(GameTestHelper h) {
        var level = h.getLevel();
        var soil = h.absolutePos(new BlockPos(2, 2, 2));
        var plant = soil.above();
        var rune = BuiltInRegistries.BLOCK.getValue(Constants.rl("mycelial_rune")).defaultBlockState();
        level.setBlockAndUpdate(soil, rune);
        h.assertTrue(rune.is(BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT), "Mushrooms tolerate full daylight on the rune");
        for (var kind : List.of("red", "brown")) {
            var vanilla = kind.equals("red") ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM;
            h.assertTrue(vanilla.defaultBlockState().canSurvive(level, plant), "Supports vanilla " + kind + " mushrooms");
            var feature = level.registryAccess().lookupOrThrow(Registries.FEATURE)
                    .getValue(Identifier.withDefaultNamespace("huge_" + kind + "_mushroom"));
            h.assertTrue(feature instanceof AbstractHugeMushroomFeature huge && huge.canPlaceOn().test(level, soil),
                    "The huge " + kind + " mushroom accepts the rune");
        }
        for (var id : List.of("sporebound:embercap_colony", "sporebound:rotcap_colony", "sporebound:stonegill_colony",
                "sporebound:windcap_colony", "sporebound:red_mushroom_colony", "sporebound:brown_mushroom_colony",
                "sporebound:palehood_colony", "sporebound:glowveil_colony", "animusnv:bloodcap_colony")) {
            var colony = (ColonyBlock) BuiltInRegistries.BLOCK.getValue(Identifier.parse(id));
            var initial = colony.defaultBlockState();
            h.assertTrue(initial.canSurvive(level, plant), id + " accepts the rune");
            level.setBlockAndUpdate(plant, initial);
            for (int age = 1; age <= 3; age++) {
                colony.performBonemeal(level, level.getRandom(), plant, level.getBlockState(plant), BonemealSource.INTERACTION);
                h.assertTrue(level.getBlockState(plant).getValue(ColonyBlock.AGE) == age, id + " grew to age " + age);
            }
        }
        h.assertTrue(level.getBlockState(soil).equals(rune), "Growth preserves the altar rune");
        h.succeed();
    }

    private static void altar(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos, NVBlocks.ARA_VITAE.block().get().defaultBlockState());
        var altar = (AraVitaeTile) level.getBlockEntity(pos);
        int baseCapacity = altar.getMainCapacity();
        var recipe = (InfusingRecipe) recipe(h, "mycelial_rune");
        var ingredients = new InfusingRecipe.Input(List.of(stack("neovitae:rune_sacrifice"),
                stack("sporebound:mycelite"), stack("animusnv:bloodcap_powder")));
        h.assertTrue(recipe.matches(ingredients, level) && recipe.assemble(ingredients).is(stack("animusnv:mycelial_rune").getItem()),
                "A sacrifice rune infuses into a Mycelial Rune");
        var rune = BuiltInRegistries.BLOCK.getValue(Constants.rl("mycelial_rune"));
        for (var component : NVMultiblock.TIER_LIST[1].components()) {
            if (component.isUpgrade()) {
                level.setBlockAndUpdate(pos.offset(component.pos()), rune.defaultBlockState());
                break;
            }
        }
        var scan = AltarUtil.scanForRunes(1, level, pos);
        h.assertTrue(scan.getTotalRuneCount() == 1, "Altar finds the hybrid rune in a real upgrade position");
        altar.calculateStats(scan.runeCounts(), scan.runeInstances());
        h.assertTrue(altar.getMainCapacity() == Math.round(baseCapacity * 1.1f), "Rune adds 10% capacity");
        altar.addSacrificeEV(100, true);
        h.assertTrue(altar.getMainTank() == 110, "100 EV sacrificed yields 110 EV");
        h.succeed();
    }

    private static void fuelAndSnare(GameTestHelper h) {
        var level = h.getLevel();
        var fuel = (InfusingRecipe) recipe(h, "concentrated_spores");
        var ingredients = new InfusingRecipe.Input(List.of(stack("sporebound:spore_dust"),
                stack("animusnv:bloodcap_powder"), stack("animusnv:blood_apple")));
        h.assertTrue(fuel.matches(ingredients, level) && SporePower.fuelValue(fuel.assemble(ingredients)) == 8,
                "Infusion yields eight points of pouch fuel");
        var inscribing = (InscribingRecipe) recipe(h, "spiritus_snare");
        var reagents = new InscribingRecipe.Input(stack("sporebound:blank_rune"), List.of(stack("minecraft:cobweb"),
                stack("animusnv:bloodcap_powder"), stack("animusnv:bloodcap_powder")));
        h.assertTrue(inscribing.matches(reagents, level) && Rune.of(inscribing.assemble(reagents)).spell()
                .filter(Constants.rl("spiritus_snare")::equals).isPresent(), "Inscribing yields the Spiritus Snare rune");
        var spell = Spell.find(level.registryAccess(), Constants.rl("spiritus_snare"));
        var caster = RegressionTestSupport.player(level);
        var target = h.spawn(EntityTypes.COW, new BlockPos(2, 2, 2));
        var hit = new EntityHitResult(target);
        h.assertTrue(spell.cost() == 2 && spell.effect().canAffect(level, caster, hit), "Native staff spell accepts a living target");
        h.assertTrue(!spell.effect().canAffect(level, caster, new EntityHitResult(caster)), "Snare ignores the caster");
        h.assertTrue(spell.effect().canAffectSelf(level, caster, spell.palette(), false), "Self modifier can ward the caster");
        spell.effect().affectSelf(level, caster, spell.palette(), false);
        var ward = caster.getEffect(NVMobEffects.HARD_CLOAK);
        h.assertTrue(ward != null && ward.getDuration() == 600 && !caster.hasEffect(NVMobEffects.SPIRITUS_SNARE),
                "Self cast grants Hard Cloak without snaring the caster");
        h.assertTrue(!spell.effect().canAffectSelf(level, caster, spell.palette(), false), "A fresh ward is not recast");
        h.assertTrue(spell.effect().canAffectSelf(level, caster, spell.palette(), true), "Expansive can extend the ward");
        spell.effect().affectSelf(level, caster, spell.palette(), true);
        h.assertTrue(caster.getEffect(NVMobEffects.HARD_CLOAK).getDuration() == 1800, "Expansive ward lasts longer");
        spell.effect().affect(level, caster, hit, spell.palette());
        var effect = target.getEffect(NVMobEffects.SPIRITUS_SNARE);
        h.assertTrue(effect != null && effect.getDuration() == 60 && effect.getAmplifier() == 0, "Target receives Spiritus Snare I");
        h.succeed();
    }
}
