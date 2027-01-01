package com.breakinblocks.animusnv.gametest;

import com.breakinblocks.animusnv.Animus;
import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.SentientUpgradeHelper;
import com.breakinblocks.animusnv.compat.ThaumaturgeCompat;
import com.breakinblocks.animusnv.compat.thaumaturge.BloodWand;
import com.breakinblocks.animusnv.compat.thaumaturge.SentientThaumaturgeHandler;
import com.breakinblocks.animusnv.compat.thaumaturge.ThaumaturgeHandler;
import com.breakinblocks.animusnv.gametest.base.AnimusTestRegistrar;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.common.block.BlockRitualStone;
import com.breakinblocks.neovitae.common.blockentity.MasterRitualStoneBlockEntity;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.common.datamap.NVDataMaps;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.klikli_dev.modonomicon.data.MultiblockDataManager;
import com.leclowndu93150.thaumaturge.api.aspect.AspectIndexAccess;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.items.GogglesAccess;
import com.leclowndu93150.thaumaturge.api.research.IResearchCategory;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.api.spell.CastStyle;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.TTSpellParts;
import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.leclowndu93150.thaumaturge.api.wands.WandVis;
import com.leclowndu93150.thaumaturge.content.golem.GolemProperties;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionStabilitySurvey;
import com.leclowndu93150.thaumaturge.content.research.ResearchGrants;
import com.leclowndu93150.thaumaturge.content.spell.casting.SpellCasting;
import com.leclowndu93150.thaumaturge.content.spell.item.FocusItems;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTEntities;
import com.leclowndu93150.thaumaturge.registry.TTGolemParts;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTWandParts;
import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class AnimusThaumaturgeTests {
    private AnimusThaumaturgeTests() {}

    public static void register(AnimusTestRegistrar r) {
        r.add("empty_blood_wand_casts_with_ev", AnimusThaumaturgeTests::empty_blood_wand_casts_with_ev);
        r.add("bought_vis_always_covers_the_rounded_cost", AnimusThaumaturgeTests::bought_vis_always_covers_the_rounded_cost);
        r.add("blood_wand_needs_ev_and_prefers_stored_vis", AnimusThaumaturgeTests::blood_wand_needs_ev_and_prefers_stored_vis);
        r.add("blood_wand_refills_from_the_carrier", AnimusThaumaturgeTests::blood_wand_refills_from_the_carrier);
        r.add("sanguine_caps_favour_aqua_and_perditio", AnimusThaumaturgeTests::sanguine_caps_favour_aqua_and_perditio);
        r.add("bleeding_aura_and_eldritch_will_trade_through_flux", AnimusThaumaturgeTests::bleeding_aura_and_eldritch_will_trade_through_flux);
        r.add("cleansing_destroys_seeds_then_ends", AnimusThaumaturgeTests::cleansing_destroys_seeds_then_ends);
        r.add("sentient_armor_reveals_and_discounts", AnimusThaumaturgeTests::sentient_armor_reveals_and_discounts);
        r.add("runic_ward_recharges_with_ev", 200, 0, AnimusThaumaturgeTests::runic_ward_recharges_with_ev);
        r.add("blood_golem_kills_feed_the_owner", AnimusThaumaturgeTests::blood_golem_kills_feed_the_owner);
        r.add("altar_runes_stabilise_infusion", AnimusThaumaturgeTests::altar_runes_stabilise_infusion);
        r.add("thaumaturge_data_resolves", AnimusThaumaturgeTests::thaumaturge_data_resolves);
        r.add("vitae_items_have_aspects", AnimusThaumaturgeTests::vitae_items_have_aspects);
    }

    private static Identifier id(String id) {
        return Identifier.parse(id);
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.getValue(id(id));
    }

    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(id(id)));
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.01;
    }

    private static IAnima anima(UUID owner, int ev) {
        IAnima anima = NeoVitaeAPI.getInstance().getAnima(owner);
        anima.set(AnimaTicket.create(ev), ev);
        return anima;
    }

    private static ServerPlayer player(GameTestHelper h) {
        var server = h.getLevel().getServer();
        UUID uuid = UUID.randomUUID();
        GameProfile profile = new GameProfile(uuid, "Thaum" + uuid.toString().substring(0, 8));
        ServerPlayer player = new ServerPlayer(server, h.getLevel(), profile, ClientInformation.createDefault());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        player.connection = new ServerGamePacketListenerImpl(server, connection, player,
                CommonListenerCookie.createInitial(profile, false)) {
            @Override
            public void send(Packet<?> packet) {
            }

            @Override
            public void send(Packet<?> packet, @Nullable ChannelFutureListener listener) {
            }
        };
        player.connection.markClientLoaded();
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        player.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        h.getLevel().addNewPlayer(player);
        return player;
    }

    private static void leave(GameTestHelper h, ServerPlayer player) {
        h.getLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
    }

    private static ItemStack wand(WandCap cap, WandRod rod) {
        ItemStack wand = ItemWand.create(TTItems.WAND.get(), cap, rod, false);
        WandVisHelper.writeCharge(wand, new WandVis(Map.of()));
        return wand;
    }

    private static ItemStack healingFocus() {
        ItemStack focus = new ItemStack(TTItems.FOCUS_3.get());
        focus.set(TTDataComponents.SPELL.get(), new Spell(CastStyle.INSTANT, SpellNode.of(Spell.ORIGIN)
            .then(SpellNode.of(TTSpellParts.SELF).then(SpellNode.of(TTSpellParts.HEAL)))));
        return focus;
    }

    private static int stored(ItemStack wand) {
        return TTAspects.PRIMALS.stream().mapToInt(aspect -> WandVisHelper.storedIn(wand, aspect)).sum();
    }

    private static boolean castHeal(ServerPlayer player, ItemStack wand) {
        ResearchGrants.grantAll(player);
        ItemStack focus = healingFocus();
        ((ItemWand) wand.getItem()).setFocus(wand, focus);
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        player.setHealth(4.0F);
        SpellCasting.use(player.level(), player, InteractionHand.MAIN_HAND, wand, ((ItemWand) wand.getItem()).getFocusStack(wand));
        return player.getHealth() > 4.0F;
    }

    private static void wearSentient(ServerPlayer player) {
        for (String slot : List.of("helmet", "plate", "leggings", "boots")) {
            ItemStack armor = item("neovitae:sentient_" + slot);
            player.setItemSlot(player.getEquipmentSlotForItem(armor), armor);
        }
    }

    private static MasterRitualStoneBlockEntity buildRitual(GameTestHelper h, BlockPos pos, Ritual ritual) {
        h.getLevel().setBlockAndUpdate(pos, block("neovitae:master_ritual_stone").defaultBlockState());
        ritual.gatherComponents(component -> {
            Block rune = BuiltInRegistries.BLOCK.stream()
                .filter(b -> b instanceof BlockRitualStone stone && stone.getRuneType() == component.runeType())
                .findFirst().orElseThrow();
            h.getLevel().setBlockAndUpdate(pos.offset(component.offset()), rune.defaultBlockState());
        });
        return (MasterRitualStoneBlockEntity) h.getLevel().getBlockEntity(pos);
    }

    private static void clearRitual(GameTestHelper h, BlockPos pos, Ritual ritual) {
        ritual.gatherComponents(component -> h.getLevel().removeBlock(pos.offset(component.offset()), false));
        h.getLevel().removeBlock(pos, false);
    }

    private static double raw(GameTestHelper h, BlockPos pos) {
        return NeoVitaeAPI.getInstance().getSpiritusHandler().getCurrentSpiritus(h.getLevel(), pos, SpiritusType.RAW);
    }

    private static void setRaw(GameTestHelper h, BlockPos pos, double amount) {
        var spiritus = NeoVitaeAPI.getInstance().getSpiritusHandler();
        spiritus.drainSpiritus(h.getLevel(), pos, SpiritusType.RAW, raw(h, pos));
        if (amount > 0) {
            spiritus.addSpiritus(h.getLevel(), pos, SpiritusType.RAW, amount);
        }
    }

    private static void clearAura(GameTestHelper h, BlockPos pos) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos chunk = pos.offset(x * 16, 0, z * 16);
                AuraHelper.drainVis(h.getLevel(), chunk, 1000, false);
                AuraHelper.drainFlux(h.getLevel(), chunk, 1000, false);
            }
        }
    }

    private static void empty_blood_wand_casts_with_ev(GameTestHelper h) {
        ServerPlayer player = player(h);
        try {
            IAnima anima = anima(player.getUUID(), 100000);
            ItemStack plain = wand(TTWandParts.CAP_IRON.get(), TTWandParts.ROD_SILVERWOOD.get());
            h.assertTrue(!castHeal(player, plain) && anima.getCurrentEV() == 100000, "an ordinary empty wand cannot cast");

            ItemStack wand = wand(TTWandParts.CAP_IRON.get(), ThaumaturgeCompat.BLOOD_ROD.get());
            h.assertTrue(BloodWand.isBloodWand(wand), "recognised as a blood wand");
            h.assertTrue(castHeal(player, wand), "an empty blood wand casts");
            int spent = 100000 - anima.getCurrentEV();
            h.assertTrue(spent > 0, "the cast is paid with EV");
            h.assertTrue(stored(wand) == 0, "only the missing vis is bought, left " + stored(wand));
        } finally {
            leave(h, player);
        }
        h.succeed();
    }

    private static void bought_vis_always_covers_the_rounded_cost(GameTestHelper h) {
        ServerPlayer player = player(h);
        try {
            ItemStack focus = healingFocus();
            Spell spell = focus.get(TTDataComponents.SPELL.get());
            var summary = Spells.analyze(spell, Spells.tierOf(focus).orElse(null), player.registryAccess(), player);
            var aspects = FocusItems.aspects(summary, player.registryAccess());
            anima(player.getUUID(), 10000000);
            for (int centivis = 1; centivis <= 600; centivis++) {
                ItemStack wand = wand(ThaumaturgeCompat.SANGUINE_CAP.get(), ThaumaturgeCompat.BLOOD_STAFF.get());
                float visCost = centivis / 100.0F;
                var split = WandVisHelper.primalSplit(Math.round(visCost * 100), aspects);
                h.assertTrue(BloodWand.coverCast(wand, player, focus, spell, visCost), "EV covers " + centivis);
                h.assertTrue(WandVisHelper.payCosts(wand, player, split, true, false), "the wand can then pay " + centivis);
                h.assertTrue(stored(wand) == 0, "nothing extra is bought for " + centivis + ", left " + stored(wand));
            }
        } finally {
            leave(h, player);
        }
        h.succeed();
    }

    private static void blood_wand_needs_ev_and_prefers_stored_vis(GameTestHelper h) {
        ServerPlayer broke = player(h);
        ServerPlayer stocked = player(h);
        try {
            IAnima empty = anima(broke.getUUID(), 1);
            ItemStack wand = wand(TTWandParts.CAP_IRON.get(), ThaumaturgeCompat.BLOOD_ROD.get());
            h.assertTrue(!castHeal(broke, wand), "no vis and no EV means no cast");
            h.assertTrue(empty.getCurrentEV() == 1 && stored(wand) == 0, "a failed cast costs nothing");

            IAnima full = anima(stocked.getUUID(), 100000);
            ItemStack filled = wand(TTWandParts.CAP_IRON.get(), ThaumaturgeCompat.BLOOD_STAFF.get());
            WandVisHelper.fill(filled);
            int before = stored(filled);
            h.assertTrue(castHeal(stocked, filled) && stored(filled) < before, "a full staff casts from its own vis");
            h.assertTrue(full.getCurrentEV() == 100000, "and spends no EV");
        } finally {
            leave(h, broke);
            leave(h, stocked);
        }
        h.succeed();
    }

    private static void blood_wand_refills_from_the_carrier(GameTestHelper h) {
        ServerPlayer player = player(h);
        try {
            int price = AnimusConfig.thaumaturge.wandEvPerVis.get();
            IAnima anima = anima(player.getUUID(), price * 2);
            ItemStack wand = wand(TTWandParts.CAP_IRON.get(), ThaumaturgeCompat.BLOOD_ROD.get());
            h.assertTrue(BloodWand.refill(wand, player, 100) == 100 && stored(wand) == 100, "refills one vis");
            h.assertTrue(anima.getCurrentEV() == price, "at the configured price, left " + anima.getCurrentEV());
            BloodWand.refill(wand, player, 100);
            h.assertTrue(BloodWand.refill(wand, player, 100) == 0 && stored(wand) == 200, "stops without EV");
            h.assertTrue(TTAspects.PRIMALS.stream().allMatch(a -> WandVisHelper.storedIn(wand, a) <= 100), "spreads across aspects");

            anima(player.getUUID(), 100000);
            WandVisHelper.fill(wand);
            h.assertTrue(BloodWand.refill(wand, player, 100) == 0, "a full wand takes nothing");

            ItemStack carried = wand(TTWandParts.CAP_IRON.get(), ThaumaturgeCompat.BLOOD_ROD.get());
            player.tickCount = 20;
            carried.inventoryTick(h.getLevel(), player, null);
            h.assertTrue(stored(carried) == AnimusConfig.thaumaturge.wandRefillCentivisPerSecond.get(), "carrying the wand refills it");
        } finally {
            leave(h, player);
        }
        h.succeed();
    }

    private static void sanguine_caps_favour_aqua_and_perditio(GameTestHelper h) {
        ItemStack wand = wand(ThaumaturgeCompat.SANGUINE_CAP.get(), TTWandParts.ROD_SILVERWOOD.get());
        for (var aspect : TTAspects.PRIMALS) {
            float expected = aspect == TTAspects.AQUA || aspect == TTAspects.PERDITIO ? 0.8F : 0.95F;
            float modifier = WandVisHelper.costFactor(wand, null, aspect, false);
            h.assertTrue(near(modifier, expected), aspect.identifier() + " costs " + modifier);
        }
        h.succeed();
    }

    private static void bleeding_aura_and_eldritch_will_trade_through_flux(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        if (AuraHelper.getAuraBase(h.getLevel(), pos) == 0) {
            h.runAfterDelay(1, () -> bleeding_aura_and_eldritch_will_trade_through_flux(h));
            return;
        }
        ServerPlayer player = player(h);
        double originalRaw = raw(h, pos);
        Ritual bleeding = ThaumaturgeCompat.BLEEDING_AURA.get();
        Ritual eldritch = ThaumaturgeCompat.ELDRITCH_WILL.get();
        try {
            IAnima anima = anima(player.getUUID(), 100000);
            clearAura(h, pos);
            var master = buildRitual(h, pos, bleeding);
            h.assertTrue(master.activateRitual(bleeding, player, 4), "bleeding aura activates");
            h.assertTrue(anima.getCurrentEV() == 95000, "activation costs 5000 EV, left " + anima.getCurrentEV());
            master.performRitual();
            double vis = AnimusConfig.thaumaturge.bleedingAuraVisPerCycle.get();
            h.assertTrue(near(AuraHelper.getVis(h.getLevel(), pos), vis), "adds vis, got " + AuraHelper.getVis(h.getLevel(), pos));
            h.assertTrue(near(AuraHelper.getFlux(h.getLevel(), pos), vis * AnimusConfig.thaumaturge.bleedingAuraFluxPerVis.get()), "leaves flux");
            h.assertTrue(anima.getCurrentEV() == 95000 - vis * AnimusConfig.thaumaturge.bleedingAuraEvPerVis.get(), "charges per vis");

            AuraHelper.addVis(h.getLevel(), pos, 1000);
            int ev = anima.getCurrentEV();
            float full = AuraHelper.getVis(h.getLevel(), pos);
            master.performRitual();
            h.assertTrue(anima.getCurrentEV() == ev && AuraHelper.getVis(h.getLevel(), pos) == full, "a full aura costs nothing");
            master.stopRitual(Ritual.BreakType.DEACTIVATE);
            clearRitual(h, pos, bleeding);

            clearAura(h, pos);
            setRaw(h, pos, 0);
            anima(player.getUUID(), 100000);
            master = buildRitual(h, pos, eldritch);
            h.assertTrue(master.activateRitual(eldritch, player, 4), "eldritch will activates");
            ev = anima.getCurrentEV();
            master.performRitual();
            h.assertTrue(anima.getCurrentEV() == ev && near(raw(h, pos), 0), "no flux costs nothing");

            AuraHelper.addFlux(h.getLevel(), pos.offset(16, 0, 0), 5);
            master.performRitual();
            double drained = AnimusConfig.thaumaturge.eldritchWillFluxPerCycle.get();
            double gained = drained * AnimusConfig.thaumaturge.eldritchWillSpiritusPerFlux.get();
            h.assertTrue(near(raw(h, pos), gained), "flux next door becomes Spiritus, got " + raw(h, pos));
            h.assertTrue(near(AuraHelper.getFlux(h.getLevel(), pos.offset(16, 0, 0)), 5 - drained), "the flux is gone");
            h.assertTrue(anima.getCurrentEV() == ev - AnimusConfig.thaumaturge.eldritchWillEvCost.get(), "one cycle is charged");

            setRaw(h, pos, 1000000);
            ev = anima.getCurrentEV();
            master.performRitual();
            h.assertTrue(anima.getCurrentEV() == ev, "a full chunk costs nothing");
            master.stopRitual(Ritual.BreakType.DEACTIVATE);
        } finally {
            clearRitual(h, pos, bleeding);
            clearRitual(h, pos, eldritch);
            clearAura(h, pos);
            setRaw(h, pos, originalRaw);
            leave(h, player);
        }
        h.succeed();
    }

    private static void cleansing_destroys_seeds_then_ends(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        ServerPlayer player = player(h);
        double originalRaw = raw(h, pos);
        Ritual ritual = ThaumaturgeCompat.CLEANSING.get();
        try {
            IAnima anima = anima(player.getUUID(), 100000);
            var master = buildRitual(h, pos, ritual);
            h.assertTrue(!master.activateRitual(ritual, player, 4) && anima.getCurrentEV() == 100000, "refuses with nothing to cleanse");

            var seed = TTEntities.TAINT_SEED.get().create(h.getLevel(), EntitySpawnReason.COMMAND);
            seed.snapTo(pos.getX() + 0.5, pos.getY() + 3, pos.getZ() + 0.5);
            h.getLevel().addFreshEntity(seed);
            h.assertTrue(master.activateRitual(ritual, player, 4), "activates near a taint seed");
            h.assertTrue(anima.getCurrentEV() == 90000, "costs 10,000 EV, left " + anima.getCurrentEV());

            double price = AnimusConfig.thaumaturge.cleansingSpiritusPerSeed.get();
            setRaw(h, pos, price - 1);
            master.performRitual();
            h.assertTrue(seed.isAlive() && master.isActive() && near(raw(h, pos), price - 1), "waits for enough Spiritus");
            setRaw(h, pos, price + 50);
            master.performRitual();
            h.assertTrue(!seed.isAlive(), "the seed is destroyed");
            h.assertTrue(near(raw(h, pos), 50), "for its price in Spiritus, left " + raw(h, pos));
            for (int i = 0; i < 40 && master.isActive(); i++) {
                master.performRitual();
            }
            h.assertTrue(!master.isActive(), "ends once the land is clean");
        } finally {
            clearRitual(h, pos, ritual);
            setRaw(h, pos, originalRaw);
            leave(h, player);
        }
        h.succeed();
    }

    private static void sentient_armor_reveals_and_discounts(GameTestHelper h) {
        ServerPlayer player = player(h);
        var handler = new SentientThaumaturgeHandler();
        try {
            wearSentient(player);
            handler.refresh(player);
            h.assertTrue(!GogglesAccess.wearsRevealingGear(player) && GogglesAccess.totalVisDiscount(player) == 0, "nothing before training");

            h.assertTrue(SentientUpgradeHelper.addExperience(player, SentientThaumaturgeHandler.REVEALING, 600), "revealing trains");
            h.assertTrue(SentientUpgradeHelper.addExperience(player, SentientThaumaturgeHandler.VIS_CONDUIT, 200)
                && SentientUpgradeHelper.addExperience(player, SentientThaumaturgeHandler.VIS_CONDUIT, 600), "vis conduit trains");
            handler.refresh(player);
            h.assertTrue(GogglesAccess.wearsRevealingGear(player), "the helmet reveals");
            h.assertTrue(GogglesAccess.totalVisDiscount(player) == 6, "level 2 gives 6%, got " + GogglesAccess.totalVisDiscount(player));

            ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
            player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            handler.refresh(player);
            ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
            h.assertTrue(!GogglesAccess.isRevealing(helmet) && !helmet.has(ThaumaturgeCompat.REVEALING_GRANTED.get()), "a broken set reveals nothing");
            h.assertTrue(GogglesAccess.totalVisDiscount(player) == 0, "and gives no discount");

            helmet.set(TTDataComponents.GOGGLES_UPGRADE.get(), Unit.INSTANCE);
            player.setItemSlot(EquipmentSlot.FEET, boots);
            handler.refresh(player);
            player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            handler.refresh(player);
            h.assertTrue(GogglesAccess.isRevealing(helmet), "goggles infused by the player are never removed");
        } finally {
            leave(h, player);
        }
        h.succeed();
    }

    private static void runic_ward_recharges_with_ev(GameTestHelper h) {
        ServerPlayer player = player(h);
        var handler = new SentientThaumaturgeHandler();
        try {
            wearSentient(player);
            h.assertTrue(SentientUpgradeHelper.addExperience(player, SentientThaumaturgeHandler.RUNIC_WARD, 200), "runic ward trains");
            int price = AnimusConfig.thaumaturge.wardEvPerPoint.get();
            IAnima anima = anima(player.getUUID(), price);
            handler.refresh(player);
            h.assertTrue(near(player.getAttributeValue(Attributes.MAX_ABSORPTION), 2), "level 1 allows 2 points");
            var tick = new PlayerTickEvent.Post(player);
            player.tickCount = 1;
            handler.onPlayerTick(tick);
            h.assertTrue(near(player.getAbsorptionAmount(), 1) && anima.getCurrentEV() == 0, "one point is bought with EV");
            handler.onPlayerTick(tick);
            h.assertTrue(near(player.getAbsorptionAmount(), 1), "the next point waits for the recharge time");
            h.runAfterDelay(AnimusConfig.thaumaturge.wardRechargeTicks.get() + 1, () -> {
                player.tickCount = 1;
                handler.onPlayerTick(tick);
                float withoutEv = player.getAbsorptionAmount();
                anima(player.getUUID(), price * 5);
                handler.onPlayerTick(tick);
                float withEv = player.getAbsorptionAmount();
                player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
                handler.refresh(player);
                float removed = player.getAbsorptionAmount();
                leave(h, player);
                h.assertTrue(near(withoutEv, 1), "no EV, no recharge, got " + withoutEv);
                h.assertTrue(near(withEv, 2), "recharges to the limit, got " + withEv);
                h.assertTrue(near(removed, 0), "a broken set drops the ward, got " + removed);
                h.succeed();
            });
        } catch (RuntimeException e) {
            leave(h, player);
            throw e;
        }
    }

    private static void blood_golem_kills_feed_the_owner(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        ServerPlayer owner = player(h);
        leave(h, owner);
        IAnima anima = anima(owner.getUUID(), 0);
        for (var material : List.of(TTGolemParts.WOOD.get(), ThaumaturgeCompat.BLOOD_GOLEM.get())) {
            var golem = TTEntities.THAUMATURGE_GOLEM.get().create(h.getLevel(), EntitySpawnReason.COMMAND);
            golem.setProperties(new GolemProperties(material, TTGolemParts.HEAD_SMART.get(), TTGolemParts.ARMS_BASIC.get(),
                TTGolemParts.LEGS_WALKER.get(), TTGolemParts.ADDON_NONE.get(), 0));
            golem.setOwner(owner);
            golem.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            var cow = EntityType.COW.create(h.getLevel(), EntitySpawnReason.COMMAND);
            cow.snapTo(pos.getX() + 1.5, pos.getY(), pos.getZ() + 0.5);
            h.getLevel().addFreshEntity(cow);
            cow.hurtServer(h.getLevel(), h.getLevel().damageSources().mobAttack(golem), 1000);
            h.assertTrue(cow.isDeadOrDying(), "the cow dies");
            int expected = material == ThaumaturgeCompat.BLOOD_GOLEM.get() ? ThaumaturgeHandler.getGolemEv(cow.getMaxHealth()) : 0;
            h.assertTrue(anima.getCurrentEV() == expected, "owner gains " + expected + ", got " + anima.getCurrentEV());
        }
        h.assertTrue(ThaumaturgeHandler.getGolemEv(100000) == AnimusConfig.thaumaturge.golemMaxEvPerKill.get(), "a single kill is capped");
        h.succeed();
    }

    private static void altar_runes_stabilise_infusion(GameTestHelper h) {
        BlockPos matrix = h.absolutePos(new BlockPos(2, 2, 2));
        float before = InfusionStabilitySurvey.survey(h.getLevel(), matrix).stabilityReplenish();
        h.getLevel().setBlockAndUpdate(matrix.east(2), block("neovitae:rune_speed").defaultBlockState());
        h.getLevel().setBlockAndUpdate(matrix.west(2), block("neovitae:rune_speed").defaultBlockState());
        float after = InfusionStabilitySurvey.survey(h.getLevel(), matrix).stabilityReplenish();
        h.getLevel().removeBlock(matrix.east(2), false);
        h.getLevel().removeBlock(matrix.west(2), false);
        h.assertTrue(after > before, "a pair of runes adds stability, " + before + " to " + after);
        h.succeed();
    }

    private static void thaumaturge_data_resolves(GameTestHelper h) {
        var access = h.getLevel().registryAccess();
        h.assertTrue(access.lookupOrThrow(IResearchCategory.REGISTRY_KEY).containsKey(id("animusnv:vitaemancy")), "category loads");
        var research = access.lookupOrThrow(IResearchEntry.REGISTRY_KEY);
        Set<Identifier> entries = research.keySet().stream()
            .filter(entry -> entry.getNamespace().equals(Constants.Mod.MODID)).collect(Collectors.toSet());
        h.assertTrue(entries.size() == 11, "all research loads, got " + entries.size());
        var recipes = h.getLevel().recipeAccess();
        for (Identifier entry : entries) {
            IResearchEntry value = research.getValue(entry);
            value.parents().forEach(parent ->
                h.assertTrue(research.containsKey(parent.id()), entry + " has unknown parent " + parent.id()));
            value.stages().forEach(stage -> stage.recipes().forEach(recipe ->
                h.assertTrue(recipes.byKey(ResourceKey.create(Registries.RECIPE, recipe)).isPresent(), entry + " shows missing recipe " + recipe)));
        }
        long loaded = recipes.getRecipes().stream().map(holder -> holder.id().identifier())
            .filter(recipe -> recipe.getNamespace().equals(Constants.Mod.MODID) && recipe.getPath().startsWith("thaumaturge/")).count();
        h.assertTrue(loaded == 5, "all recipes load, got " + loaded);

        for (Ritual ritual : List.of(ThaumaturgeCompat.ELDRITCH_WILL.get(), ThaumaturgeCompat.BLEEDING_AURA.get(), ThaumaturgeCompat.CLEANSING.get())) {
            h.assertTrue(MultiblockDataManager.get().getMultiblocks().containsKey(id("neovitae:ritual/" + ritual.getName())),
                ritual.getName() + " has a guide multiblock");
        }
        h.assertTrue(ThaumaturgeCompat.CLEANSING.getData(NVDataMaps.RITUAL_STATS) != null, "ritual stats load");
        h.assertTrue(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(BuiltInRegistries.ENTITY_TYPE.getValue(id("thaumaturge:pech")))
            .getData(NVDataMaps.ENTITY_SACRIFICE_VALUE) != null, "sacrifice values load");
        h.assertTrue(BuiltInRegistries.BLOCK.wrapAsHolder(block("thaumaturge:shimmerleaf")).getData(NVDataMaps.TRANQUILITY) != null,
            "tranquility values load");
        h.succeed();
    }

    private static void vitae_items_have_aspects(GameTestHelper h) {
        AspectList shard = AspectIndexAccess.of(item("neovitae:weak_blood_shard"));
        h.assertTrue(shard.amountOf(TTAspects.VICTUS, h.getLevel().registryAccess()) == 15, "listed aspects load");
        AspectList slate = AspectIndexAccess.of(item("neovitae:tabula_rasa"));
        h.assertTrue(slate.amountOf(TTAspects.VICTUS, h.getLevel().registryAccess()) > 0, "altar recipes give victus, got " + slate);

        List<String> bare = BuiltInRegistries.ITEM.keySet().stream()
            .filter(key -> key.getNamespace().equals("animusnv") || key.getNamespace().equals("neovitae"))
            .filter(key -> AspectIndexAccess.of(BuiltInRegistries.ITEM.getValue(key)).isEmpty())
            .map(Identifier::toString).sorted().toList();
        Animus.LOGGER.info("Items without aspects ({}): {}", bare.size(), bare);
        h.succeed();
    }
}
