package com.breakinblocks.animusnv.gametest;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.SentientUpgradeHelper;
import com.breakinblocks.animusnv.compat.WitcheryCompat;
import com.breakinblocks.animusnv.compat.witchery.BlockEntityCrucibleRectifier;
import com.breakinblocks.animusnv.compat.witchery.CrimsonThirstSigilEffect;
import com.breakinblocks.animusnv.compat.witchery.SympathySigilEffect;
import com.breakinblocks.animusnv.compat.witchery.VampireHandler;
import com.breakinblocks.animusnv.compat.witchery.WitcheryBridge;
import com.breakinblocks.animusnv.gametest.base.AnimusTestRegistrar;
import com.breakinblocks.animusnv.registry.AnimusBlocks;
import com.breakinblocks.animusnv.registry.AnimusItems;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.common.block.BlockRitualStone;
import com.breakinblocks.neovitae.common.blockentity.AraVitaeTile;
import com.breakinblocks.neovitae.common.blockentity.MasterRitualStoneBlockEntity;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.datacomponent.NVDataComponents;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.common.datamap.NVDataMaps;
import com.breakinblocks.neovitae.common.item.sigil.SigilItem;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualComponent;
import com.breakinblocks.neovitae.ritual.RitualRegistry;
import com.breakinblocks.neovitae.util.AltarUtil;
import com.klikli_dev.modonomicon.data.MultiblockDataManager;
import com.mojang.authlib.GameProfile;
import dev.sterner.witchery.content.block.altar.AltarBlockEntity;
import dev.sterner.witchery.content.block.crucible.BloodCrucibleBlockEntity;
import dev.sterner.witchery.content.item.taglock.TaglockItem;
import dev.sterner.witchery.core.api.event.VampireAfflictionEvent;
import dev.sterner.witchery.core.reload_listener.NaturePowerReloadListener;
import dev.sterner.witchery.feature.affliction.vampire.VampireLeveling;
import dev.sterner.witchery.feature.blood_pool.BloodPoolAttachment;
import dev.sterner.witchery.feature.curse.CurseHandler;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AnimusWitcheryTests {
    private AnimusWitcheryTests() {}

    public static void register(AnimusTestRegistrar r) {
        r.add("rectifier_moves_blood_both_ways_at_a_loss", AnimusWitcheryTests::rectifier_moves_blood_both_ways_at_a_loss);
        r.add("verdant_and_withered_altars_exchange_at_configured_rates", AnimusWitcheryTests::verdant_and_withered_altars_exchange_at_configured_rates);
        r.add("severed_hexes_needs_a_cursed_player_and_ends_after_one_use", AnimusWitcheryTests::severed_hexes_needs_a_cursed_player_and_ends_after_one_use);
        r.add("thin_blood_raises_ev_costs_only_while_cursed", AnimusWitcheryTests::thin_blood_raises_ev_costs_only_while_cursed);
        r.add("vampires_pay_self_sacrifice_from_blood", AnimusWitcheryTests::vampires_pay_self_sacrifice_from_blood);
        r.add("crimson_thirst_refills_vampires_only", AnimusWitcheryTests::crimson_thirst_refills_vampires_only);
        r.add("umbral_ward_charges_once_per_second", AnimusWitcheryTests::umbral_ward_charges_once_per_second);
        r.add("umbral_ward_price_falls_each_level", AnimusWitcheryTests::umbral_ward_price_falls_each_level);
        r.add("sympathy_casts_the_offhand_sigil_on_the_taglocked_target", AnimusWitcheryTests::sympathy_casts_the_offhand_sigil_on_the_taglocked_target);
        r.add("witchery_data_loads", AnimusWitcheryTests::witchery_data_loads);
        r.add("ingots_tag_survives_without_a_silver_mod", AnimusWitcheryTests::ingots_tag_survives_without_a_silver_mod);
        r.add("witchery_ritual_patterns_are_unique", AnimusWitcheryTests::witchery_ritual_patterns_are_unique);
    }

    private static Identifier id(String id) {
        return Identifier.parse(id);
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.getValue(id(id));
    }

    private static IAnima anima(UUID owner, int ev) {
        IAnima anima = NeoVitaeAPI.getInstance().getAnima(owner);
        anima.set(AnimaTicket.create(ev), ev);
        return anima;
    }

    private static ItemStack bound(ItemStack stack, ServerPlayer player) {
        stack.set(NVDataComponents.BINDING.get(), new Binding(player.getUUID(), "WitchTest"));
        return stack;
    }

    private static ServerPlayer onlinePlayer(GameTestHelper h) {
        var server = h.getLevel().getServer();
        UUID uuid = UUID.randomUUID();
        GameProfile profile = new GameProfile(uuid, "Witch" + uuid.toString().substring(0, 8));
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
        onlinePlayers(h).add(player);
        playersById(h).put(uuid, player);
        return player;
    }

    @SuppressWarnings("unchecked")
    private static <T> T playerListField(GameTestHelper h, String name) {
        try {
            var field = PlayerList.class.getDeclaredField(name);
            field.setAccessible(true);
            return (T) field.get(h.getLevel().getServer().getPlayerList());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static List<ServerPlayer> onlinePlayers(GameTestHelper h) {
        return playerListField(h, "players");
    }

    private static Map<UUID, ServerPlayer> playersById(GameTestHelper h) {
        return playerListField(h, "playersByUUID");
    }

    private static void leave(GameTestHelper h, ServerPlayer player) {
        onlinePlayers(h).remove(player);
        playersById(h).remove(player.getUUID());
        h.getLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
    }

    private static void makeVampire(ServerPlayer player, int maxBlood, int blood) {
        VampireLeveling.INSTANCE.setLevel(player, 5);
        BloodPoolAttachment.setData(player, new BloodPoolAttachment.Data(maxBlood, blood));
    }

    private static AltarBlockEntity altar(GameTestHelper h, BlockPos pos, int power, int maxPower) {
        h.getLevel().setBlockAndUpdate(pos, block("witchery:altar").defaultBlockState());
        AltarBlockEntity altar = (AltarBlockEntity) h.getLevel().getBlockEntity(pos);
        altar.onLoad();
        altar.setMaxPower(maxPower);
        altar.setCurrentPower(power);
        return altar;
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

    private static void setRaw(GameTestHelper h, BlockPos pos, double amount) {
        var spiritus = NeoVitaeAPI.getInstance().getSpiritusHandler();
        spiritus.drainSpiritus(h.getLevel(), pos, SpiritusType.RAW, spiritus.getCurrentSpiritus(h.getLevel(), pos, SpiritusType.RAW));
        if (amount > 0) {
            spiritus.addSpiritus(h.getLevel(), pos, SpiritusType.RAW, amount);
        }
    }

    private static double raw(GameTestHelper h, BlockPos pos) {
        return NeoVitaeAPI.getInstance().getSpiritusHandler().getCurrentSpiritus(h.getLevel(), pos, SpiritusType.RAW);
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    private static void rectifier_moves_blood_both_ways_at_a_loss(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        h.getLevel().setBlockAndUpdate(pos.west(), block("witchery:blood_crucible").defaultBlockState());
        h.getLevel().setBlockAndUpdate(pos.east(), block("neovitae:ara_vitae").defaultBlockState());
        h.getLevel().setBlockAndUpdate(pos, WitcheryCompat.CRUCIBLE_RECTIFIER.get().defaultBlockState());
        var crucible = (BloodCrucibleBlockEntity) h.getLevel().getBlockEntity(pos.west());
        var altar = (AraVitaeTile) h.getLevel().getBlockEntity(pos.east());
        var rectifier = (BlockEntityCrucibleRectifier) h.getLevel().getBlockEntity(pos);
        h.assertTrue(pos.east().equals(rectifier.linkAltar()), "rectifier links the nearest altar");

        crucible.addBlood(100);
        int evBefore = altar.getInputTank();
        rectifier.transfer();
        int moved = 100 - crucible.getBloodAmount();
        h.assertTrue(moved > 0, "blood leaves the crucible");
        h.assertTrue(altar.getInputTank() - evBefore == (int) (moved * AnimusConfig.witchery.rectifierBloodToEv.get()),
            "altar receives the configured EV");

        UUID owner = UUID.randomUUID();
        IAnima anima = anima(owner, 1000);
        ItemStack orb = new ItemStack(BuiltInRegistries.ITEM.getValue(id("neovitae:blood_orb_weak")));
        orb.set(NVDataComponents.BINDING.get(), new Binding(owner, "WitchTest"));
        rectifier.setOrbStack(orb);
        int before = crucible.getBloodAmount();
        int altarBefore = altar.getInputTank();
        rectifier.transfer();
        int gained = crucible.getBloodAmount() - before;
        h.assertTrue(gained > 0, "an orb fills the crucible");
        h.assertTrue(1000 - anima.getCurrentEV() == gained * AnimusConfig.witchery.rectifierEvPerBlood.get(), "network pays per unit");
        h.assertTrue(altar.getInputTank() == altarBefore, "the altar is left alone while an orb is inserted");

        crucible.addBlood(100000);
        int ev = anima.getCurrentEV();
        rectifier.transfer();
        h.assertTrue(anima.getCurrentEV() == ev && WitcheryBridge.getCrucibleSpace(crucible) == 0, "a full crucible costs nothing");
        h.assertTrue(AnimusConfig.witchery.rectifierEvPerBlood.get() > AnimusConfig.witchery.rectifierBloodToEv.get(),
            "default rates lose EV on a round trip");
        h.succeed();
    }

    private static void verdant_and_withered_altars_exchange_at_configured_rates(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        BlockPos altarPos = pos.above(4);
        AltarBlockEntity altar = altar(h, altarPos, 0, 1000);
        double originalRaw = raw(h, pos);
        var player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "WitchAltar"));
        try {
            for (Ritual ritual : List.of(WitcheryCompat.VERDANT_ALTAR.get(), WitcheryCompat.WITHERED_ALTAR.get())) {
                boolean verdant = ritual == WitcheryCompat.VERDANT_ALTAR.get();
                IAnima anima = anima(player.getUUID(), 5000);
                var master = buildRitual(h, pos, ritual);
                h.assertTrue(master.activateRitual(ritual, player, 4), ritual.getName() + " activates");
                h.assertTrue(anima.getCurrentEV() == 4000, "activation costs 1000 EV, left " + anima.getCurrentEV());

                if (verdant) {
                    setRaw(h, pos, 10);
                    altar.setCurrentPower(0);
                    master.performRitual();
                    int rate = AnimusConfig.witchery.verdantAltarPowerPerSpiritus.get();
                    h.assertTrue(altar.getCurrentPower() == 2 * rate, "two Spiritus become power, got " + altar.getCurrentPower());
                    h.assertTrue(near(raw(h, pos), 8), "Spiritus is consumed, left " + raw(h, pos));
                    altar.setCurrentPower(1000);
                    master.performRitual();
                    h.assertTrue(near(raw(h, pos), 8) && altar.getCurrentPower() == 1000, "a full altar costs nothing");
                    setRaw(h, pos, 0);
                    altar.setCurrentPower(0);
                    master.performRitual();
                    h.assertTrue(altar.getCurrentPower() == 0, "no Spiritus gives no power");
                } else {
                    setRaw(h, pos, 0);
                    altar.setCurrentPower(1000);
                    master.performRitual();
                    int rate = AnimusConfig.witchery.witheredAltarPowerPerSpiritus.get();
                    h.assertTrue(altar.getCurrentPower() == 1000 - rate, "one Spiritus costs its rate, left " + altar.getCurrentPower());
                    h.assertTrue(near(raw(h, pos), 1), "Spiritus is created, got " + raw(h, pos));
                    setRaw(h, pos, 1000000);
                    double full = raw(h, pos);
                    int power = altar.getCurrentPower();
                    master.performRitual();
                    h.assertTrue(altar.getCurrentPower() == power && near(raw(h, pos), full), "a full chunk draws no power");
                    setRaw(h, pos, 0);
                    altar.setCurrentPower(0);
                    master.performRitual();
                    h.assertTrue(near(raw(h, pos), 0), "an empty altar gives nothing");
                }
                h.assertTrue(anima.getCurrentEV() == 4000, "running the ritual costs no EV");
                master.stopRitual(Ritual.BreakType.DEACTIVATE);
                clearRitual(h, pos, ritual);
            }
            h.assertTrue(AnimusConfig.witchery.verdantAltarPowerPerSpiritus.get() < AnimusConfig.witchery.witheredAltarPowerPerSpiritus.get(),
                "default rates lose value on a round trip");
        } finally {
            setRaw(h, pos, originalRaw);
            h.getLevel().removeBlock(altarPos, false);
        }
        h.succeed();
    }

    private static void severed_hexes_needs_a_cursed_player_and_ends_after_one_use(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        ServerPlayer player = onlinePlayer(h);
        Ritual ritual = WitcheryCompat.SEVERED_HEXES.get();
        try {
            IAnima anima = anima(player.getUUID(), 20000);
            var master = buildRitual(h, pos, ritual);
            h.assertTrue(!master.activateRitual(ritual, player, 4) && anima.getCurrentEV() == 20000, "refuses without a curse, for free");

            h.assertTrue(CurseHandler.INSTANCE.addCurse(player, player, id("witchery:hunger"), false, 24000, 1000), "first curse applied");
            h.assertTrue(CurseHandler.INSTANCE.addCurse(player, player, id("witchery:fragility"), false, 24000, 1000), "second curse applied");
            h.assertTrue(master.activateRitual(ritual, player, 4), "activates for a cursed player");
            h.assertTrue(anima.getCurrentEV() == 10000, "costs 10,000 EV, left " + anima.getCurrentEV());
            master.performRitual();
            h.assertTrue(!WitcheryBridge.isCursed(player), "every curse is gone, however strong");
            h.assertTrue(!master.isActive(), "the ritual ends after severing");
        } finally {
            clearRitual(h, pos, ritual);
            leave(h, player);
        }
        h.succeed();
    }

    private static void thin_blood_raises_ev_costs_only_while_cursed(GameTestHelper h) {
        ServerPlayer player = onlinePlayer(h);
        try {
            IAnima anima = anima(player.getUUID(), 10000);
            h.assertTrue(anima.syphon(AnimaTicket.create(1000)) == 1000 && anima.getCurrentEV() == 9000, "normal cost without the curse");

            var server = h.getLevel().getServer();
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS),
                "witchery curse apply " + player.getGameProfile().name() + " animusnv:thin_blood 0");
            h.assertTrue(WitcheryBridge.hasCurse(player, WitcheryCompat.THIN_BLOOD.get()), "Witchery's ritual command applies the curse");

            h.assertTrue(anima.syphon(AnimaTicket.create(1000)) == 1000, "the caller is still told the normal amount");
            int expected = 9000 - 1000 - 10 * AnimusConfig.witchery.thinBloodExtraCostPercent.get();
            h.assertTrue(anima.getCurrentEV() == expected, "the network loses extra, left " + anima.getCurrentEV());
            anima(player.getUUID(), 1000);
            anima.syphon(AnimaTicket.create(900));
            h.assertTrue(anima.getCurrentEV() == 0, "the extra loss stops at zero");
        } finally {
            leave(h, player);
        }
        h.succeed();
    }

    private static void vampires_pay_self_sacrifice_from_blood(GameTestHelper h) {
        ServerPlayer player = onlinePlayer(h);
        Consumer<VampireAfflictionEvent.BloodHealing> stopNaturalHealing = event -> {
            if (event.getPlayer() == player) {
                event.setCanceled(true);
            }
        };
        NeoForge.EVENT_BUS.addListener(VampireAfflictionEvent.BloodHealing.class, stopNaturalHealing);
        try {
            int perHealth = AnimusConfig.witchery.selfSacrificeBloodPerHealth.get();
            int reserve = AnimusConfig.witchery.selfSacrificeBloodReserve.get();
            player.setHealth(20);
            float lost = AltarUtil.takeSacrifice(h.getLevel(), player, 2);
            NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(player));
            h.assertTrue(lost == 2 && player.getHealth() == 18, "mortals pay in health");

            makeVampire(player, 6000, reserve + perHealth * 3);
            player.setHealth(20);
            lost = AltarUtil.takeSacrifice(h.getLevel(), player, 2);
            h.assertTrue(lost == 2, "the altar still sees the wound");
            NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(player));
            h.assertTrue(near(player.getHealth(), 20), "blood closes the wound, health " + player.getHealth());
            h.assertTrue(WitcheryBridge.getBlood(player) == reserve + perHealth, "blood is spent, left " + WitcheryBridge.getBlood(player));

            AltarUtil.takeSacrifice(h.getLevel(), player, 2);
            NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(player));
            h.assertTrue(near(player.getHealth(), 19) && WitcheryBridge.getBlood(player) == reserve, "the reserve is never spent, health " + player.getHealth() + ", blood " + WitcheryBridge.getBlood(player));
        } finally {
            NeoForge.EVENT_BUS.unregister(stopNaturalHealing);
            leave(h, player);
        }
        h.succeed();
    }

    private static void crimson_thirst_refills_vampires_only(GameTestHelper h) {
        ServerPlayer player = onlinePlayer(h);
        try {
            IAnima anima = anima(player.getUUID(), 10000);
            ItemStack sigil = bound(new ItemStack(WitcheryCompat.SIGIL_CRIMSON_THIRST.get()), player);
            h.assertTrue(CrimsonThirstSigilEffect.restoreBlood(player, sigil) == 0 && anima.getCurrentEV() == 10000, "nothing for mortals");

            makeVampire(player, 1500, 0);
            int rate = AnimusConfig.witchery.crimsonThirstBloodPerSecond.get();
            int price = AnimusConfig.witchery.crimsonThirstEvPerBlood.get();
            h.assertTrue(CrimsonThirstSigilEffect.restoreBlood(player, sigil) == rate, "restores the configured rate");
            h.assertTrue(WitcheryBridge.getBlood(player) == rate && anima.getCurrentEV() == 10000 - rate * price, "charges per unit");
            BloodPoolAttachment.setData(player, new BloodPoolAttachment.Data(1500, 1500));
            h.assertTrue(CrimsonThirstSigilEffect.restoreBlood(player, sigil) == 0, "a full pool costs nothing");
            h.assertTrue(((SigilItem) sigil.getItem()).isToggleable(sigil, h.getLevel()), "sigil type loaded and toggleable");
        } finally {
            leave(h, player);
        }
        h.succeed();
    }

    private static void umbral_ward_charges_once_per_second(GameTestHelper h) {
        ServerPlayer player = onlinePlayer(h);
        try {
            h.assertTrue(!NeoForge.EVENT_BUS.post(new VampireAfflictionEvent.SunDamageApplied(player)).isCanceled(),
                "no protection without the upgrade");
            for (String slot : List.of("helmet", "plate", "leggings", "boots")) {
                ItemStack armor = new ItemStack(BuiltInRegistries.ITEM.getValue(id("neovitae:sentient_" + slot)));
                h.assertTrue(!armor.isEmpty(), "sentient " + slot + " exists");
                player.setItemSlot(player.getEquipmentSlotForItem(armor), armor);
            }
            h.assertTrue(SentientUpgradeHelper.addExperience(player, VampireHandler.UMBRAL_WARD, 200),
                "upgrade is registered and can be trained");
            h.assertTrue(SentientUpgradeHelper.getUpgradeLevel(player, VampireHandler.UMBRAL_WARD) == 1,
                "upgrade reaches level 1");

            int cost = VampireHandler.getWardCost(1);
            IAnima anima = anima(player.getUUID(), cost);
            for (int i = 0; i < 10; i++) {
                h.assertTrue(NeoForge.EVENT_BUS.post(new VampireAfflictionEvent.SunDamageApplied(player)).isCanceled(), "sun is blocked");
            }
            h.assertTrue(anima.getCurrentEV() == 0, "ten hits in one tick cost one payment");
            h.runAfterDelay(25, () -> {
                boolean blocked = NeoForge.EVENT_BUS.post(new VampireAfflictionEvent.SunDamageApplied(player)).isCanceled();
                leave(h, player);
                h.assertTrue(!blocked, "an empty network gives no protection");
                h.succeed();
            });
        } catch (RuntimeException e) {
            leave(h, player);
            throw e;
        }
    }

    private static void umbral_ward_price_falls_each_level(GameTestHelper h) {
        int base = AnimusConfig.witchery.umbralWardEvPerSecond.get();
        for (int level = 1; level <= 5; level++) {
            h.assertTrue(VampireHandler.getWardCost(level) == base * (6 - level) / 5, "cost at level " + level);
        }
        h.succeed();
    }

    private static void sympathy_casts_the_offhand_sigil_on_the_taglocked_target(GameTestHelper h) {
        ServerPlayer player = onlinePlayer(h);
        ServerPlayer victim = onlinePlayer(h);
        try {
            player.getAbilities().instabuild = false;
            victim.getAbilities().instabuild = false;
            var effect = new SympathySigilEffect();
            ItemStack sympathy = bound(new ItemStack(WitcheryCompat.SIGIL_SYMPATHY.get()), player);
            player.setItemInHand(InteractionHand.MAIN_HAND, sympathy);
            IAnima anima = anima(player.getUUID(), 100000);
            Cow cow = h.spawn(EntityType.COW, new BlockPos(1, 2, 1));
            ItemStack chains = bound(new ItemStack(AnimusItems.SIGIL_CHAINS.get()), player);

            h.assertTrue(!effect.useOnAir(h.getLevel(), player, sympathy), "needs an off hand sigil");
            player.setItemInHand(InteractionHand.OFF_HAND, chains);
            h.assertTrue(!effect.useOnAir(h.getLevel(), player, sympathy), "needs a taglock");

            ItemStack taglock = new ItemStack(BuiltInRegistries.ITEM.getValue(id("witchery:taglock")));
            TaglockItem.Companion.bindEntity(cow, taglock);
            player.getInventory().setItem(5, taglock);
            h.assertTrue(effect.useOnAir(h.getLevel(), player, sympathy), "captures the cow from afar");
            h.assertTrue(cow.isRemoved(), "the cow is gone");
            int cost = SympathySigilEffect.getCost((SigilItem) chains.getItem(), chains, h.getLevel());
            h.assertTrue(cost == 1000 && anima.getCurrentEV() == 100000 - cost, "costs double, left " + anima.getCurrentEV());

            ItemStack playerTaglock = new ItemStack(taglock.getItem());
            TaglockItem.Companion.bindEntity(victim, playerTaglock);
            player.getInventory().setItem(5, playerTaglock);
            player.setItemInHand(InteractionHand.OFF_HAND, bound(new ItemStack(AnimusItems.SIGIL_HEAVENLY_WRATH.get()), player));
            h.assertTrue(!effect.useOnAir(h.getLevel(), player, sympathy) && !victim.hasEffect(MobEffects.LEVITATION),
                "harmful sigils do not reach players by default");

            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
            player.setItemInHand(InteractionHand.OFF_HAND, bound(new ItemStack(AnimusItems.SIGIL_REMEDIUM.get()), player));
            h.assertTrue(effect.useOnAir(h.getLevel(), player, sympathy) && !victim.hasEffect(MobEffects.POISON), "Remedium cleanses a player");
        } finally {
            leave(h, player);
            leave(h, victim);
        }
        h.succeed();
    }

    private static void ingots_tag_survives_without_a_silver_mod(GameTestHelper h) {
        h.assertTrue(new ItemStack(Items.IRON_INGOT).is(Tags.Items.INGOTS), "c:ingots still holds iron ingots");
        h.assertTrue(h.getLevel().getServer().getRecipeManager()
            .byKey(ResourceKey.create(Registries.RECIPE, id("neovitae:hellfire_forge/primitive_resonator"))).isPresent(),
            "recipes using c:ingots load");
        h.succeed();
    }

    private static void witchery_data_loads(GameTestHelper h) {
        var recipes = h.getLevel().getServer().getRecipeManager();
        for (String recipe : List.of("array/sigil_crimson_thirst", "array/sigil_sympathy", "hellfire_forge/crucible_rectifier", "ritual/curse_of_thin_blood")) {
            h.assertTrue(recipes.byKey(ResourceKey.create(Registries.RECIPE, id("animusnv:" + recipe))).isPresent(), recipe + " loads");
        }
        for (Ritual ritual : List.of(WitcheryCompat.VERDANT_ALTAR.get(), WitcheryCompat.WITHERED_ALTAR.get(), WitcheryCompat.SEVERED_HEXES.get())) {
            h.assertTrue(MultiblockDataManager.get().getMultiblocks().containsKey(id("neovitae:ritual/" + ritual.getName())),
                ritual.getName() + " has a guide multiblock");
        }
        h.assertTrue(WitcheryCompat.SEVERED_HEXES.getData(NVDataMaps.RITUAL_STATS) != null, "ritual stats load");

        var vampire = BuiltInRegistries.ENTITY_TYPE.get(id("witchery:vampire")).orElseThrow();
        h.assertTrue(vampire.getData(NVDataMaps.ENTITY_SACRIFICE_VALUE) != null, "sacrifice values load");
        h.assertTrue(BuiltInRegistries.ENTITY_TYPE.get(id("witchery:lilith")).orElseThrow().is(Constants.Tags.DISALLOW_SACRIFICE),
            "bosses cannot be sacrificed");
        h.assertTrue(BuiltInRegistries.BLOCK.wrapAsHolder(block("witchery:wispy_cotton")).getData(NVDataMaps.TRANQUILITY) != null,
            "tranquility loads");
        Integer power = NaturePowerReloadListener.INSTANCE.getPower(AnimusBlocks.BLOCK_BLOOD_LEAVES.get().defaultBlockState());
        h.assertTrue(power != null && power == 4, "Blood Leaves feed the altar, got " + power);
        h.assertTrue(new ItemStack(WitcheryCompat.CRUCIBLE_RECTIFIER_ITEM.get()).has(DataComponents.MAX_STACK_SIZE), "rectifier item exists");
        h.succeed();
    }

    private static void witchery_ritual_patterns_are_unique(GameTestHelper h) {
        var registry = h.getLevel().registryAccess().lookupOrThrow(RitualRegistry.RITUAL_REGISTRY_KEY);
        List<Ritual> ours = List.of(WitcheryCompat.VERDANT_ALTAR.get(), WitcheryCompat.WITHERED_ALTAR.get(), WitcheryCompat.SEVERED_HEXES.get());
        for (Ritual mine : ours) {
            Set<String> pattern = pattern(mine, 0);
            h.assertTrue(!pattern.isEmpty(), mine.getName() + " has runes");
            for (Ritual other : registry) {
                if (other == mine) {
                    continue;
                }
                for (int turns = 0; turns < 4; turns++) {
                    Set<String> theirs = pattern(other, turns);
                    h.assertTrue(theirs.isEmpty() || !pattern.containsAll(theirs) && !theirs.containsAll(pattern),
                        mine.getName() + " overlaps " + other.getName());
                }
            }
        }
        h.succeed();
    }

    private static Set<String> pattern(Ritual ritual, int turns) {
        List<RitualComponent> components = new ArrayList<>();
        ritual.gatherComponents(components::add);
        Set<String> pattern = new HashSet<>();
        for (RitualComponent component : components) {
            int x = component.offset().getX();
            int z = component.offset().getZ();
            for (int turn = 0; turn < turns; turn++) {
                int rotated = -z;
                z = x;
                x = rotated;
            }
            pattern.add(x + ":" + component.offset().getY() + ":" + z + ":" + component.runeType());
        }
        return pattern;
    }
}
