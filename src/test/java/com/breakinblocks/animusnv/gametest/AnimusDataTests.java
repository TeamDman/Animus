package com.breakinblocks.animusnv.gametest;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.advancements.AnimusCriteriaTriggers;
import com.breakinblocks.animusnv.advancements.AltarTierTrigger;
import com.breakinblocks.animusnv.registry.AnimusCreativeTabs;
import com.breakinblocks.animusnv.registry.AnimusItems;
import com.breakinblocks.neovitae.common.datamap.NVDataMaps;
import com.breakinblocks.neovitae.ritual.RitualRegistry;
import com.google.gson.JsonParser;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.mojang.authlib.GameProfile;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriterionTrigger;
import com.breakinblocks.animusnv.registry.AnimusBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@GameTestHolder(Constants.Mod.MODID)
@PrefixGameTestTemplate(false)
public class AnimusDataTests {

    private static final String TEMPLATE = "empty_5x5x7";

    @GameTest(template = TEMPLATE)
    public void rectifier_loot_matches_item_registration(GameTestHelper helper) {
        var id = ResourceLocation.fromNamespaceAndPath(Constants.Mod.MODID, "sanguine_rectifier");
        var key = ResourceKey.create(Registries.LOOT_TABLE, id.withPrefix("blocks/"));
        var table = helper.getLevel().getServer().reloadableRegistries().getLootTable(key);
        helper.assertTrue((table != LootTable.EMPTY) == BuiltInRegistries.ITEM.containsKey(id),
                "rectifier loot table loads exactly when its item exists");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void every_guide_entry_loads(GameTestHelper helper) {
        var guide = BookDataManager.get().getBook(ResourceLocation.fromNamespaceAndPath(Constants.Mod.MODID, "guide"));
        String root = "modonomicon/books/guide/entries/";
        var files = helper.getLevel().getServer().getResourceManager().listResources("modonomicon/books/guide/entries",
                file -> file.getNamespace().equals(Constants.Mod.MODID) && file.getPath().endsWith(".json"));
        helper.assertTrue(files.size() > 50, "guide entries are found, got " + files.size());
        List<ResourceLocation> missing = new ArrayList<>();
        files.forEach((file, resource) -> {
            var entry = file.withPath(path -> path.substring(root.length(), path.length() - ".json".length()));
            if (guide.getCategories().values().stream().noneMatch(category -> category.getEntries().containsKey(entry))
                    && !requiresMissingMod(resource)) {
                missing.add(entry);
            }
        });
        helper.assertTrue(missing.isEmpty(), "guide entries failed to load: " + missing);
        helper.succeed();
    }

    private static boolean requiresMissingMod(Resource resource) {
        try (var reader = resource.openAsReader()) {
            var condition = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("condition");
            return condition != null && condition.has("mod_id") && !ModList.get().isLoaded(condition.get("mod_id").getAsString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @GameTest(template = TEMPLATE)
    public void every_imperfect_ritual_has_stats(GameTestHelper helper) {
        var rituals = helper.getLevel().registryAccess().registryOrThrow(RitualRegistry.IMPERFECT_RITUAL_REGISTRY_KEY);
        var keys = rituals.registryKeySet().stream()
                .filter(key -> key.location().getNamespace().equals(Constants.Mod.MODID)).toList();
        helper.assertTrue(keys.size() >= 8, "imperfect rituals are registered");
        for (var key : keys) {
            helper.assertTrue(rituals.getData(NVDataMaps.IMPERFECT_RITUAL_STATS, key) != null, "stats load for " + key.location());
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void blood_wood_strips_along_each_axis(GameTestHelper helper) {
        for (Direction.Axis axis : Direction.Axis.values()) {
            var log = AnimusBlocks.BLOCK_BLOOD_WOOD.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
            var stripped = AxeItem.getAxeStrippingState(log);
            helper.assertTrue(stripped != null && stripped.is(AnimusBlocks.BLOCK_BLOOD_WOOD_STRIPPED.get())
                    && stripped.getValue(RotatedPillarBlock.AXIS) == axis, "blood wood strips along " + axis);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void hand_of_death_is_hellforgeable(GameTestHelper helper) {
        var tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("neovitae", "hellforgeable"));
        helper.assertTrue(new ItemStack(AnimusItems.HAND_OF_DEATH.get()).is(tag), "Hellforging accepts Hand of Death");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void animus_advancements_load(GameTestHelper helper) {
        ServerAdvancementManager manager = helper.getLevel().getServer().getAdvancements();

        List<AdvancementHolder> ours = manager.getAllAdvancements().stream()
                .filter(a -> a.id().getNamespace().equals(Constants.Mod.MODID))
                .toList();

        if (ours.size() < 14) {
            helper.fail("only " + ours.size() + " Animus advancements loaded; check the data directory name and the criteria format");
            return;
        }

        for (AdvancementHolder holder : ours) {
            if (holder.value().criteria().isEmpty()) {
                helper.fail(holder.id() + " has no criteria, so it would be granted immediately");
                return;
            }

            Optional<ResourceLocation> parent = holder.value().parent();
            if (parent.isPresent() && manager.get(parent.get()) == null) {
                helper.fail(holder.id() + " has parent " + parent.get() + " which does not exist, so the tree cannot attach it");
                return;
            }
        }

        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void javelins_have_melee_attributes(GameTestHelper helper) {
        List<Item> javelins = List.of(
                AnimusItems.SPEAR_IRON.get(),
                AnimusItems.SPEAR_DIAMOND.get(),
                AnimusItems.SPEAR_BOUND.get(),
                AnimusItems.SPEAR_SENTIENT.get());
        for (Item javelin : javelins) {
            ItemAttributeModifiers modifiers = new ItemStack(javelin)
                    .getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
            boolean damage = modifiers.modifiers().stream()
                    .anyMatch(entry -> entry.attribute().equals(Attributes.ATTACK_DAMAGE) && entry.modifier().amount() > 0);
            boolean speed = modifiers.modifiers().stream()
                    .anyMatch(entry -> entry.attribute().equals(Attributes.ATTACK_SPEED));
            helper.assertTrue(damage && speed,
                    BuiltInRegistries.ITEM.getKey(javelin) + " needs attack damage and attack speed modifiers");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void transcendent_orb_in_creative_tab(GameTestHelper helper) {
        CreativeModeTab tab = AnimusCreativeTabs.ANIMUS_TAB.get();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(
                helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess()));
        helper.assertTrue(tab.getDisplayItems().stream()
                        .anyMatch(stack -> stack.is(AnimusItems.BLOOD_ORB_TRANSCENDENT.get())),
                "the Transcendent Orb of Vitae is listed in the Animus creative tab, which EMI indexes");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void altar_tier_trigger_tracks_listening_players(GameTestHelper helper) {
        AltarTierTrigger trigger = AnimusCriteriaTriggers.ALTAR_TIER.get();
        ServerPlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "AltarListener"));
        PlayerAdvancements advancements = player.getAdvancements();
        CriterionTrigger.Listener<AltarTierTrigger.Instance> first = new CriterionTrigger.Listener<>(
            new AltarTierTrigger.Instance(Optional.empty(), 5), null, "first");
        CriterionTrigger.Listener<AltarTierTrigger.Instance> second = new CriterionTrigger.Listener<>(
            new AltarTierTrigger.Instance(Optional.empty(), 3), null, "second");

        trigger.removePlayerListeners(advancements);
        helper.assertFalse(trigger.hasListeners(player), "a player with no altar criteria is skipped");

        trigger.addPlayerListener(advancements, first);
        trigger.addPlayerListener(advancements, second);
        helper.assertTrue(trigger.hasListeners(player), "a player working toward an altar advancement is checked");

        trigger.removePlayerListener(advancements, first);
        helper.assertTrue(trigger.hasListeners(player), "one remaining criterion keeps the player checked");

        trigger.removePlayerListener(advancements, second);
        helper.assertFalse(trigger.hasListeners(player), "a player who finished every altar criterion is skipped");

        trigger.addPlayerListener(advancements, first);
        trigger.removePlayerListeners(advancements);
        helper.assertFalse(trigger.hasListeners(player), "logging out clears the player");

        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void altar_tier_trigger_awards_and_stops_checking(GameTestHelper helper) {
        AltarTierTrigger trigger = AnimusCriteriaTriggers.ALTAR_TIER.get();
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
            new GameProfile(UUID.randomUUID(), "AltarAwardee"), ClientInformation.createDefault());
        PlayerAdvancements advancements = player.getAdvancements();
        AdvancementHolder ascension = helper.getLevel().getServer().getAdvancements()
            .get(ResourceLocation.fromNamespaceAndPath(Constants.Mod.MODID, "tier6_ascension"));

        try {
            helper.assertTrue(ascension != null, "tier6_ascension advancement loaded");
            helper.assertTrue(trigger.hasListeners(player), "a player without Tier 6 Ascension is checked");

            trigger.trigger(player, 4);
            helper.assertFalse(advancements.getOrStartProgress(ascension).isDone(), "a tier below the minimum does not award");

            trigger.trigger(player, 5);
            helper.assertTrue(advancements.getOrStartProgress(ascension).isDone(), "reaching the minimum tier awards the advancement");
            helper.assertFalse(trigger.hasListeners(player), "a player who has Tier 6 Ascension is no longer checked");
        } finally {
            advancements.stopListening();
        }

        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void altar_tier_trigger_registered(GameTestHelper helper) {
        if (AnimusCriteriaTriggers.ALTAR_TIER.get() == null) {
            helper.fail("the altar_tier criterion is not registered, so Tier 6 Ascension can never fire");
            return;
        }

        helper.succeed();
    }
}
