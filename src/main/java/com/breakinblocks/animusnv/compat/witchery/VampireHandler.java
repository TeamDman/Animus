package com.breakinblocks.animusnv.compat.witchery;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.SentientUpgradeHelper;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.common.tag.NVTags;
import dev.sterner.witchery.core.api.event.VampireAfflictionEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VampireHandler {

    public static final ResourceLocation UMBRAL_WARD =
        ResourceLocation.fromNamespaceAndPath(Constants.Mod.MODID, "umbral_ward");

    private static final int WARD_INTERVAL = 20;
    private static final int WARD_MAX_LEVEL = 5;
    private static final float WARD_EXPERIENCE = 5.0F;

    private final Map<UUID, Float> healthOwed = new HashMap<>();
    private final Map<UUID, Long> nextWardPayment = new HashMap<>();
    private final Map<UUID, Long> nextWardExperience = new HashMap<>();

    @SubscribeEvent
    public void onSelfSacrifice(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getSource().is(NVTags.DamageTypes.SELF_SACRIFICE)
                && AnimusConfig.witchery.selfSacrificeBloodPerHealth.get() > 0
                && WitcheryBridge.isVampire(player)) {
            healthOwed.merge(player.getUUID(), event.getNewDamage(), Float::sum);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        Float owed = healthOwed.remove(player.getUUID());
        if (owed == null || !player.isAlive()) {
            return;
        }

        int bloodPerHealth = AnimusConfig.witchery.selfSacrificeBloodPerHealth.get();
        int spendable = WitcheryBridge.getBlood(player) - AnimusConfig.witchery.selfSacrificeBloodReserve.get();
        if (bloodPerHealth <= 0 || spendable <= 0) {
            return;
        }

        float healed = Math.min(Math.min(owed, player.getMaxHealth() - player.getHealth()), (float) spendable / bloodPerHealth);
        if (healed <= 0) {
            return;
        }

        WitcheryBridge.takeBlood(player, Math.min(spendable, (int) Math.ceil(healed * bloodPerHealth)));
        player.setHealth(player.getHealth() + healed);
    }

    @SubscribeEvent
    public void onSunDamage(VampireAfflictionEvent.SunDamageApplied event) {
        ServerPlayer player = event.getPlayer();
        long now = player.level().getGameTime();

        if (now >= nextWardExperience.getOrDefault(player.getUUID(), Long.MIN_VALUE)) {
            nextWardExperience.put(player.getUUID(), now + WARD_INTERVAL);
            SentientUpgradeHelper.addExperience(player, UMBRAL_WARD, WARD_EXPERIENCE);
        }

        int level = Math.min(SentientUpgradeHelper.getUpgradeLevel(player, UMBRAL_WARD), WARD_MAX_LEVEL);
        if (level <= 0) {
            return;
        }

        if (now < nextWardPayment.getOrDefault(player.getUUID(), Long.MIN_VALUE)) {
            event.setCanceled(true);
            return;
        }

        int cost = getWardCost(level);
        IAnima anima = NeoVitaeAPI.getInstance().getAnima(player.getUUID());
        if (cost > 0) {
            if (anima == null || anima.getCurrentEV() < cost) {
                return;
            }
            anima.syphon(AnimaTicket.create(cost));
        }

        nextWardPayment.put(player.getUUID(), now + WARD_INTERVAL);
        event.setCanceled(true);
    }

    public static int getWardCost(int level) {
        return AnimusConfig.witchery.umbralWardEvPerSecond.get() * (WARD_MAX_LEVEL + 1 - level) / WARD_MAX_LEVEL;
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        healthOwed.remove(id);
        nextWardPayment.remove(id);
        nextWardExperience.remove(id);
    }
}
