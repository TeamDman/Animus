package com.breakinblocks.animusnv.gametest;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.IronsSpellsCompat;
import com.breakinblocks.animusnv.compat.ironsspells.ItemBloodInfusedSpellbook;
import com.breakinblocks.animusnv.compat.ironsspells.ItemSanguineScroll;
import com.breakinblocks.animusnv.compat.ironsspells.SpellCastingHandler;
import com.breakinblocks.animusnv.registry.AnimusItems;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.datacomponent.NVDataComponents;
import com.breakinblocks.neovitae.common.item.IActivatable;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookContainer;
import io.redspace.ironsspellbooks.item.spell_containers.SpellbookSkillContainer;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.spells.SpellCastSources;
import io.redspace.ironsspellbooks.spells.SpellcastingComponentTypes;
import io.redspace.skillcasting.cast.CastContext;
import io.redspace.skillcasting.cast.CastSource;
import io.redspace.skillcasting.cast.CasterRef;
import io.redspace.skillcasting.cast.SkillcastingData;
import io.redspace.skillcasting.cast.SkillcastingManager;
import io.redspace.skillcasting.event.BuildCastContextEvent;
import io.redspace.skillcasting.event.SkillCastEvent;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.registry.SkillcastingRegistries;
import io.redspace.skillcasting.skill.AbstractSkill;
import io.redspace.skillcasting.skill.SkillData;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder(Constants.Mod.MODID)
@PrefixGameTestTemplate(false)
public class AnimusSpellTests {
    private static final String TEMPLATE = "empty_5x5x7";
    private static final int EV = 1000000;

    private IAnima fund(ServerPlayer player) {
        ItemStack orb = new ItemStack(AnimusItems.BLOOD_ORB_TRANSCENDENT.get());
        orb.set(NVDataComponents.BINDING.get(), new Binding(player.getUUID(), "Regression"));
        player.getInventory().add(orb);
        IAnima network = NeoVitaeAPI.getInstance().getAnima(player.getUUID());
        network.set(AnimaTicket.create(EV), EV);
        return network;
    }

    private static CastSource spellbook() {
        return CastSource.of(SpellCastSources.SPELLBOOK, "");
    }

    private static CastContext context(ServerPlayer player, Holder<AbstractSkill> spell) {
        return SkillcastingManager.buildCastContext(CasterRef.entity(player), spell, 1, spellbook());
    }

    private static int mana(ServerPlayer player, Holder<AbstractSkill> spell) {
        return context(player, spell).getOrDefault(SpellcastingComponentTypes.MANA_COST, 0);
    }

    private static boolean cast(ServerPlayer player, Holder<AbstractSkill> spell) {
        return SkillcastingManager.attemptInitiateCast(CasterRef.entity(player), spell, 1, spellbook());
    }

    private static List<CastContext> recordCasts(ServerPlayer player) {
        List<CastContext> casts = new ArrayList<>();
        NeoForge.EVENT_BUS.addListener(SkillCastEvent.PostCast.class, event -> {
            if (event.getCastContext().entityOwner() == player) casts.add(event.getCastContext());
        });
        return casts;
    }

    @GameTest(template = TEMPLATE)
    public void ev_casting_checks_are_read_only_and_payment_is_exact(GameTestHelper h) {
        ServerPlayer player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "ReviewMana"));
        ItemStack orb = new ItemStack(AnimusItems.BLOOD_ORB_TRANSCENDENT.get());
        orb.set(NVDataComponents.BINDING.get(), new Binding(player.getUUID(), "ReviewMana"));
        player.getInventory().add(orb);
        var network = NeoVitaeAPI.getInstance().getAnima(player.getUUID());
        network.set(AnimaTicket.create(100000), 100000);
        var spell = SpellRegistry.FIREBOLT_SPELL.get();
        var cast = SkillcastingManager.buildCastContext(CasterRef.entity(player), SpellRegistry.FIREBOLT_SPELL, 1, CastSource.of(SpellCastSources.SPELLBOOK, ""));
        int mana = spell.getManaCost(cast);
        var magic = MagicData.get(player);
        magic.setMana(0);
        h.assertTrue(spell.canBeCastBy(cast).isSuccess(), "EV makes the spell castable without mana");
        h.assertTrue(magic.getMana() == 0, "eligibility must not grant mana");
        h.assertTrue(SpellCastingHandler.payAndSupplyMana(player, mana), "funded payment succeeds");
        h.assertTrue(network.getCurrentEV() == 100000 - mana * 100, "actual mana deficit is paid");
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void completed_ev_cast_pays_deficit_once(GameTestHelper h) {
        var player = RegressionTestSupport.player(h.getLevel());
        var network = fund(player);
        var data = MagicData.get(player);
        int mana = mana(player, SpellRegistry.FIREBOLT_SPELL);
        data.setMana(mana / 2f);
        int cost = (int) Math.ceil(mana / 2f * AnimusConfig.ironsSpells.evPerMana.get());
        h.assertTrue(cast(player, SpellRegistry.FIREBOLT_SPELL), "EV covers the missing mana");
        h.assertTrue(network.getCurrentEV() == EV, "starting a cast costs nothing");
        h.runAfterDelay(4, () -> {
            h.assertTrue(network.getCurrentEV() == EV - cost, "only deficit paid");
            h.assertTrue(data.getMana() == 0, "no synthetic mana left");
            h.assertTrue(SkillcastingData.get(player).cooldowns().isOnCooldown(SpellRegistry.FIREBOLT_SPELL), "completed cast starts its cooldown");
            SkillcastingData.get(player).cooldowns().clear();
            h.assertTrue(cast(player, SpellRegistry.FIREBOLT_SPELL), "second cast starts");
        });
        h.runAfterDelay(8, () -> {
            h.assertTrue(network.getCurrentEV() == EV - cost - mana * AnimusConfig.ironsSpells.evPerMana.get(), "next cast paid once");
            h.assertTrue(data.getMana() == 0, "no synthetic mana left after the second cast");
            h.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public void ev_cast_uses_event_adjusted_cost(GameTestHelper h) {
        var player = RegressionTestSupport.player(h.getLevel());
        var network = fund(player);
        var data = MagicData.get(player);
        data.setMana(0);
        Consumer<BuildCastContextEvent.Post> discount = event -> {
            if (event.context().entityOwner() == player) event.context().set(SpellcastingComponentTypes.MANA_COST, 7);
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, BuildCastContextEvent.Post.class, discount);
        h.assertTrue(cast(player, SpellRegistry.FIREBOLT_SPELL), "discounted cast starts");
        NeoForge.EVENT_BUS.unregister(discount);
        h.runAfterDelay(4, () -> {
            h.assertTrue(network.getCurrentEV() == EV - 7 * AnimusConfig.ironsSpells.evPerMana.get(), "final event cost paid");
            h.assertTrue(data.getMana() == 0, "mana fully consumed");
            h.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public void cast_without_mana_or_ev_is_rejected(GameTestHelper h) {
        var player = RegressionTestSupport.player(h.getLevel());
        var network = fund(player);
        network.set(AnimaTicket.create(0), EV);
        MagicData.get(player).setMana(0);
        h.assertTrue(!cast(player, SpellRegistry.FIREBOLT_SPELL), "nothing can pay for the spell");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void charged_cast_does_not_fire_when_ev_runs_out(GameTestHelper h) {
        var player = RegressionTestSupport.player(h.getLevel());
        var network = fund(player);
        var data = MagicData.get(player);
        data.setMana(0);
        var casts = recordCasts(player);
        h.assertTrue(cast(player, SpellRegistry.FIREBALL_SPELL), "charged cast starts");
        network.set(AnimaTicket.create(0), EV);
        h.runAfterDelay(5, () -> h.assertTrue(SkillcastingData.get(player).isCasting(), "spell is still charging"));
        h.runAfterDelay(120, () -> {
            h.assertTrue(!SkillcastingData.get(player).isCasting(), "cast ended");
            h.assertTrue(casts.isEmpty(), "unpaid spell never fires");
            h.assertTrue(network.getCurrentEV() == 0 && data.getMana() == 0, "nothing charged");
            h.assertTrue(!SkillcastingData.get(player).cooldowns().isOnCooldown(SpellRegistry.FIREBALL_SPELL), "no cooldown for an unpaid spell");
            h.succeed();
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public void channelled_cast_never_pulses_unpaid(GameTestHelper h) {
        var player = RegressionTestSupport.player(h.getLevel());
        var network = fund(player);
        MagicData.get(player).setMana(0);
        int mana = mana(player, SpellRegistry.FIRE_BREATH_SPELL);
        var casts = recordCasts(player);
        h.assertTrue(cast(player, SpellRegistry.FIRE_BREATH_SPELL), "channelled cast starts");
        h.runAfterDelay(120, () -> {
            h.assertTrue(!SkillcastingData.get(player).isCasting(), "channel ended");
            h.assertTrue(!casts.isEmpty(), "spell fired");
            h.assertTrue(network.getCurrentEV() == EV - casts.size() * mana * AnimusConfig.ironsSpells.evPerMana.get(), "every pulse was paid for");
            h.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public void crimson_will_lasts_through_spell_execution(GameTestHelper h) {
        var player = RegressionTestSupport.player(h.getLevel());
        var network = fund(player);
        MagicData.get(player).setMana(100);
        float baseline = context(player, SpellRegistry.FIREBOLT_SPELL).getOrDefault(SkillcastingComponentTypes.DAMAGE, 0f);
        int mana = mana(player, SpellRegistry.FIREBOLT_SPELL);
        var sigil = new ItemStack(IronsSpellsCompat.SIGIL_CRIMSON_WILL.get());
        ((IActivatable) sigil.getItem()).setActivatedState(sigil, true);
        sigil.set(NVDataComponents.BINDING.get(), new Binding(player.getUUID(), "Regression"));
        player.getInventory().add(sigil);
        context(player, SpellRegistry.FIREBOLT_SPELL);
        h.assertTrue(network.getCurrentEV() == EV, "previewing a spell costs nothing");
        var casts = recordCasts(player);
        h.assertTrue(cast(player, SpellRegistry.FIREBOLT_SPELL), "empowered cast starts");
        h.runAfterDelay(4, () -> {
            h.assertTrue(casts.size() == 1, "spell fired once");
            float damage = casts.getFirst().getOrDefault(SkillcastingComponentTypes.DAMAGE, 0f);
            h.assertTrue(Math.abs(damage - baseline * 1.3f) < 0.01f, "30% bonus reaches the spell, got " + damage + " from " + baseline);
            h.assertTrue(network.getCurrentEV() == EV - mana * AnimusConfig.ironsSpells.crimsonWillEVPerMana.get(), "empowering paid once");
            for (ItemStack stack : player.getInventory().items) {
                if (stack.is(IronsSpellsCompat.SIGIL_CRIMSON_WILL.get())) ((IActivatable) stack.getItem()).setActivatedState(stack, false);
            }
            h.assertTrue(context(player, SpellRegistry.FIREBOLT_SPELL).getOrDefault(SkillcastingComponentTypes.DAMAGE, 0f) == baseline, "bonus removed with the sigil off");
            h.succeed();
        });
    }

    private static ItemStack scroll(ServerPlayer player) {
        var scroll = new ItemStack(IronsSpellsCompat.SANGUINE_SCROLL_RASA.get());
        ItemSanguineScroll.setSpell(scroll, "irons_spellbooks:firebolt", 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, scroll);
        return scroll;
    }

    @GameTest(template = TEMPLATE)
    public void rejected_sanguine_scroll_refunds_ev_and_preserves_durability(GameTestHelper h) {
        var player = RegressionTestSupport.player(h.getLevel());
        var network = fund(player);
        var scroll = scroll(player);
        Consumer<SkillCastEvent.PreCast> deny = event -> { if (event.getCastContext().entityOwner() == player) event.setCanceled(true); };
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, SkillCastEvent.PreCast.class, deny);
        try {
            scroll.getItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
            h.assertTrue(network.getCurrentEV() == EV, "rejected cast refunded");
            h.assertTrue(scroll.getDamageValue() == 0, "rejected cast does not wear scroll");
            h.assertTrue(!SkillcastingData.get(player).cooldowns().isOnCooldown(SpellRegistry.FIREBOLT_SPELL), "no rejection cooldown");
        } finally {
            NeoForge.EVENT_BUS.unregister(deny);
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void sanguine_scroll_casts_for_ev_and_is_not_consumed(GameTestHelper h) {
        var player = RegressionTestSupport.player(h.getLevel());
        var network = fund(player);
        var scroll = scroll(player);
        MagicData.get(player).setMana(0);
        int cost = (int) Math.ceil((double) mana(player, SpellRegistry.FIREBOLT_SPELL) * AnimusConfig.ironsSpells.evPerMana.get()
            * AnimusConfig.ironsSpells.sanguineScrollEVMultiplier.get());
        var casts = recordCasts(player);
        scroll.getItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.runAfterDelay(4, () -> {
            h.assertTrue(casts.size() == 1, "scroll cast its spell");
            h.assertTrue(network.getCurrentEV() == EV - cost, "scroll charged its EV cost once");
            h.assertTrue(MagicData.get(player).getMana() == 0, "scroll supplies no mana");
            h.assertTrue(player.getMainHandItem() == scroll && scroll.getCount() == 1 && scroll.getDamageValue() == 1, "scroll keeps all but one use");
            h.assertTrue(SkillcastingData.get(player).cooldowns().isOnCooldown(SpellRegistry.FIREBOLT_SPELL), "scroll cast starts the cooldown");
            h.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public void upgrading_a_larger_infused_spellbook_never_loses_slots(GameTestHelper h) {
        var book = new ItemStack(IronsSpellsCompat.BLOOD_INFUSED_SPELLBOOK.get());
        var full = SpellbookSkillContainer.create(12).mutableCopy();
        SkillcastingRegistries.SKILL_REGISTRY.holders().filter(skill -> skill.value() instanceof AbstractSpell).limit(12)
            .forEach(skill -> full.addSkill(new SkillData(skill, 1)));
        h.assertTrue(full.getActiveSkillCount() == 12, "book starts full");
        SpellbookContainer.set(book, full.toImmutable());
        for (int tier = 1; tier <= 6; tier++) {
            ItemBloodInfusedSpellbook.setInfusionTier(book, tier);
            var container = SpellbookContainer.get(book);
            h.assertTrue(container.getMaxSkillCount() == 12, "tier " + tier + " keeps twelve slots, got " + container.getMaxSkillCount());
            h.assertTrue(container.getActiveSkillCount() == 12, "tier " + tier + " keeps every spell");
            h.assertTrue(ItemBloodInfusedSpellbook.getMaxSpellSlots(book) == 12, "tier " + tier + " reports its real slot count");
        }
        var small = new ItemStack(IronsSpellsCompat.BLOOD_INFUSED_SPELLBOOK.get());
        int[] slots = {6, 7, 8, 10, 11, 12};
        for (int tier = 1; tier <= 6; tier++) {
            ItemBloodInfusedSpellbook.setInfusionTier(small, tier);
            h.assertTrue(SpellbookContainer.get(small).getMaxSkillCount() == slots[tier - 1], "tier " + tier + " still grows a small book");
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void infused_spellbook_keeps_slots_and_spells(GameTestHelper h) {
        var netherite = new ItemStack(ItemRegistry.NETHERITE_SPELL_BOOK.get());
        var infused = new ItemStack(IronsSpellsCompat.BLOOD_INFUSED_SPELLBOOK.get());
        ItemBloodInfusedSpellbook.inheritSpellSlots(netherite, infused);
        h.assertTrue(SpellbookContainer.get(infused).getMaxSkillCount() == 12, "empty book keeps its slot count");
        var book = new ItemStack(IronsSpellsCompat.BLOOD_INFUSED_SPELLBOOK.get());
        ItemBloodInfusedSpellbook.setInfusionTier(book, 1);
        var mutable = SpellbookContainer.get(book).mutableCopy();
        mutable.addSkill(new SkillData(SpellRegistry.FIREBOLT_SPELL, 3));
        SpellbookContainer.set(book, mutable.toImmutable());
        ItemBloodInfusedSpellbook.setInfusionTier(book, 6);
        h.assertTrue(SpellbookContainer.get(book).getMaxSkillCount() == 12, "tier 6 has twelve slots");
        h.assertTrue(SpellbookContainer.get(book).getSkillAtIndex(0).getLevel() == 3, "upgrading keeps inscribed spells");
        h.succeed();
    }
}
