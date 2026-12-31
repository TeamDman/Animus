package com.breakinblocks.animusnv.compat.ironsspells;

import com.breakinblocks.animusnv.Animus;
import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.compat.IronsSpellsCompat;
import com.breakinblocks.animusnv.util.AnimusRitualHelper;
import com.breakinblocks.animusnv.util.InventorySearchHelper;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.SpellcastingComponentTypes;
import io.redspace.skillcasting.cast.CastContext;
import io.redspace.skillcasting.event.BuildCastContextEvent;
import io.redspace.skillcasting.event.SkillCastEvent;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;

import java.util.Optional;
import java.util.function.Predicate;
import top.theillusivec4.curios.api.CuriosApi;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.spiritus.IPlayerSpiritusHandler;
import com.breakinblocks.neovitae.common.item.IActivatable;
import com.breakinblocks.neovitae.common.item.sigil.ItemSigilHolding;

/**
 * Handles spell power boosting for Sigil of Crimson Will
 *
 * When active:
 * - Boosts spell power and summon damage by 30% base + up to 20% from Spiritus (50% max)
 * - Applies temporary attribute modifiers during spell casting
 * - Consumes EV based on spell mana cost
 * - Consumes Spiritus from player's Anima
 *
 * Since Iron's Spells 4.0 the bonus is stored on the cast itself instead of in attribute modifiers.
 */
public class CrimsonWillSpellHandler {

    private static final double BASE_SPELL_POWER_BONUS = 0.30;
    private static final double MAX_SPIRITUS_BONUS = 0.20;
    private static final double MAX_SPIRITUS_AMOUNT = 4096.0;
    private static final double SPIRITUS_CONSUMED_PER_CAST = 5.0;

    public static void register() {
        NeoForge.EVENT_BUS.register(new CrimsonWillSpellHandler());
        Animus.LOGGER.debug("Registered Crimson Will Spell Handler for Iron's Spells");
    }

    public static void empower(CastContext castContext) {
        if (!(castContext.caster().get() instanceof Player player) || player.level().isClientSide()
            || castContext.getRecastsRemaining() > 0) {
            return;
        }

        ItemStack activeSigil = findActiveSigil(player);
        if (activeSigil == null) {
            return;
        }

        int evCost = getEVCost(castContext);
        IAnima network = AnimusRitualHelper.getNetworkForBoundItem(player, activeSigil);
        if (network == null || network.getCurrentEV() < evCost) {
            return;
        }

        IPlayerSpiritusHandler playerSpiritus = NeoVitaeAPI.getInstance().getPlayerSpiritusHandler();
        double currentSpiritus = playerSpiritus.getTotalSpiritus(SpiritusType.RAW, player);

        // Sigil works at 0 will (just with lower bonus)
        double spiritusMultiplier = Math.min(currentSpiritus / MAX_SPIRITUS_AMOUNT, 1.0);
        double spiritusBonus = MAX_SPIRITUS_BONUS * spiritusMultiplier;
        double totalBonus = BASE_SPELL_POWER_BONUS + spiritusBonus;

        castContext.mutate(SpellcastingComponentTypes.SPELL_POWER_MULTIPLIER, power -> (float) (power * (1 + totalBonus)));
        castContext.set(IronsSpellsCompat.CRIMSON_WILL_CHARGE, new CrimsonWillCharge(totalBonus, evCost));
    }

    @SubscribeEvent
    public void onBuildCast(BuildCastContextEvent.Post event) {
        if (event.context().skill().value() == SpellRegistry.SACRIFICE_SPELL.get()) {
            event.context().find(IronsSpellsCompat.CRIMSON_WILL_CHARGE).ifPresent(charge ->
                event.context().mutate(SkillcastingComponentTypes.DAMAGE, damage -> (float) (damage * (1 + charge.bonus()))));
        }
    }

    private static int getEVCost(CastContext castContext) {
        return castContext.getOrDefault(SpellcastingComponentTypes.MANA_COST, 0) * AnimusConfig.ironsSpells.crimsonWillEVPerMana.get();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onSpellCast(SkillCastEvent.PreCast event) {
        CastContext castContext = event.getCastContext();
        if (!(castContext.caster().get() instanceof Player player) || castContext.getRecastsRemaining() > 0) {
            return;
        }

        if (player.level().isClientSide()) {
            return;
        }

        ItemStack activeSigil = findActiveSigil(player);
        if (activeSigil == null) {
            return;
        }

        CrimsonWillCharge charge = castContext.getOrNull(IronsSpellsCompat.CRIMSON_WILL_CHARGE);
        int evCost = charge == null ? getEVCost(castContext) : charge.evCost();
        IAnima network = AnimusRitualHelper.getNetworkForBoundItem(player, activeSigil);
        if (charge == null || network == null || network.getCurrentEV() < evCost) {
            player.displayClientMessage(
                Component.literal("Not enough EV! Need " + evCost + " EV")
                    .withStyle(ChatFormatting.RED),
                true
            );
            return;
        }

        IPlayerSpiritusHandler playerSpiritus = NeoVitaeAPI.getInstance().getPlayerSpiritusHandler();
        double currentSpiritus = playerSpiritus.getTotalSpiritus(SpiritusType.RAW, player);

        network.syphon(AnimaTicket.create(evCost));
        if (currentSpiritus >= SPIRITUS_CONSUMED_PER_CAST) {
            playerSpiritus.consumeSpiritus(SpiritusType.RAW, player, SPIRITUS_CONSUMED_PER_CAST);
        }

        if (player.level() instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 10; i++) {
                double offsetX = (serverLevel.random.nextDouble() - 0.5) * 2;
                double offsetY = serverLevel.random.nextDouble() * 2;
                double offsetZ = (serverLevel.random.nextDouble() - 0.5) * 2;

                serverLevel.sendParticles(
                    ParticleTypes.CRIMSON_SPORE,
                    player.getX() + offsetX,
                    player.getY() + offsetY,
                    player.getZ() + offsetZ,
                    1,
                    0.1, 0.1, 0.1,
                    0.05
                );
            }

            for (int i = 0; i < 5; i++) {
                double offsetX = (serverLevel.random.nextDouble() - 0.5);
                double offsetY = serverLevel.random.nextDouble();
                double offsetZ = (serverLevel.random.nextDouble() - 0.5);

                serverLevel.sendParticles(
                    ParticleTypes.SOUL,
                    player.getX() + offsetX,
                    player.getY() + offsetY,
                    player.getZ() + offsetZ,
                    1,
                    0, 0.2, 0,
                    0.1
                );
            }

            serverLevel.playSound(
                null,
                player.blockPosition(),
                SoundEvents.EVOKER_PREPARE_ATTACK,
                SoundSource.PLAYERS,
                0.3F,
                1.5F + serverLevel.random.nextFloat() * 0.4F
            );
        }

        Animus.LOGGER.debug("Crimson Will empowered spell: {} EV, {} will, {}% bonus",
            evCost, SPIRITUS_CONSUMED_PER_CAST, (int)(charge.bonus() * 100));
    }

    private static ItemStack findActiveSigil(Player player) {
        Predicate<ItemStack> isActiveCrimsonWill = stack -> {
            if (!stack.is(IronsSpellsCompat.SIGIL_CRIMSON_WILL.get())) return false;
            if (stack.getItem() instanceof IActivatable activatable) {
                return activatable.getActivated(stack);
            }
            return false;
        };

        var fromInventory = InventorySearchHelper.findFirst(player, isActiveCrimsonWill);
        if (fromInventory.isPresent()) {
            return fromInventory.get();
        }

        var curiosResult = CuriosApi.getCuriosInventory(player)
            .map(inv -> inv.findFirstCurio(isActiveCrimsonWill))
            .orElse(Optional.empty());

        if (curiosResult.isPresent()) {
            return curiosResult.get().stack();
        }

        var sigilHoldings = InventorySearchHelper.findAll(player,
            stack -> stack.getItem() instanceof ItemSigilHolding);

        for (ItemStack holdingStack : sigilHoldings) {
            NonNullList<ItemStack> holdingInv =
                ItemSigilHolding.getInternalInventory(holdingStack);
            for (ItemStack heldStack : holdingInv) {
                if (isActiveCrimsonWill.test(heldStack)) {
                    return heldStack;
                }
            }
        }

        return null;
    }
}
