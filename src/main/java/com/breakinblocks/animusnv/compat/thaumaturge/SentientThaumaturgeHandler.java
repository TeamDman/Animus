package com.breakinblocks.animusnv.compat.thaumaturge;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.SentientUpgradeHelper;
import com.breakinblocks.animusnv.compat.ThaumaturgeCompat;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.leclowndu93150.thaumaturge.api.items.GogglesAccess;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellCastEvent;
import com.leclowndu93150.thaumaturge.registry.TTAttributes;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SentientThaumaturgeHandler {

    public static final ResourceLocation REVEALING = id("revealing");
    public static final ResourceLocation VIS_CONDUIT = id("vis_conduit");
    public static final ResourceLocation RUNIC_WARD = id("runic_ward");

    public static final int MAX_LEVEL = 5;
    public static final int WARD_PER_LEVEL = 2;
    public static final int DISCOUNT_PER_LEVEL = 3;

    private static final ResourceLocation THAUMATURGE_SHIELD =
        ResourceLocation.fromNamespaceAndPath("thaumaturge", "runic_shielding");
    private static final int SCAN_INTERVAL = 20;
    private static final int DAMAGE_DELAY = 80;
    private static final float REVEALING_EXPERIENCE = 2.0F;
    private static final float CAST_EXPERIENCE = 5.0F;
    private static final float WARD_EXPERIENCE = 10.0F;

    private final Map<UUID, Long> nextWardPoint = new HashMap<>();

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.Mod.MODID, path);
    }

    private static int activeLevel(ServerPlayer player, ResourceLocation upgrade) {
        return SentientUpgradeHelper.hasFullSet(player)
            ? Math.min(SentientUpgradeHelper.getUpgradeLevel(player, upgrade), MAX_LEVEL)
            : 0;
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) {
            return;
        }
        if (player.tickCount % SCAN_INTERVAL == 0) {
            refresh(player);
        }
        rechargeWard(player);
    }

    public void refresh(ServerPlayer player) {
        updateRevealing(player);
        setModifier(player, TTAttributes.VIS_DISCOUNT, VIS_CONDUIT,
            activeLevel(player, VIS_CONDUIT) * DISCOUNT_PER_LEVEL / 100.0);

        AttributeInstance absorption = player.getAttribute(Attributes.MAX_ABSORPTION);
        double before = absorption == null ? 0 : absorption.getValue();
        setModifier(player, Attributes.MAX_ABSORPTION, RUNIC_WARD, activeLevel(player, RUNIC_WARD) * WARD_PER_LEVEL);
        if (absorption != null && absorption.getValue() < before && player.getAbsorptionAmount() > absorption.getValue()) {
            player.setAbsorptionAmount((float) absorption.getValue());
        }
    }

    private void updateRevealing(ServerPlayer player) {
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        boolean granted = helmet.has(ThaumaturgeCompat.REVEALING_GRANTED.get());
        boolean active = activeLevel(player, REVEALING) > 0;
        if (active && !GogglesAccess.isRevealing(helmet)) {
            helmet.set(TTDataComponents.GOGGLES_UPGRADE.get(), Unit.INSTANCE);
            helmet.set(ThaumaturgeCompat.REVEALING_GRANTED.get(), Unit.INSTANCE);
        } else if (!active && granted) {
            helmet.remove(TTDataComponents.GOGGLES_UPGRADE.get());
            helmet.remove(ThaumaturgeCompat.REVEALING_GRANTED.get());
        }
        if (!active && (GogglesAccess.wearsRevealingGear(player) || player.isHolding(TTItems.THAUMOMETER.get()))) {
            SentientUpgradeHelper.addExperience(player, REVEALING, REVEALING_EXPERIENCE);
        }
    }

    private static void setModifier(ServerPlayer player, Holder<Attribute> attribute, ResourceLocation id, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier existing = instance.getModifier(id);
        if ((existing == null ? 0 : existing.amount()) == amount) {
            return;
        }
        instance.removeModifier(id);
        if (amount > 0) {
            instance.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private void rechargeWard(ServerPlayer player) {
        AttributeInstance absorption = player.getAttribute(Attributes.MAX_ABSORPTION);
        AttributeModifier ward = absorption == null ? null : absorption.getModifier(RUNIC_WARD);
        if (ward == null || !player.isAlive()) {
            return;
        }
        AttributeModifier shield = absorption.getModifier(THAUMATURGE_SHIELD);
        double limit = ward.amount() + (shield == null ? 0 : shield.amount());
        float current = player.getAbsorptionAmount();
        long now = player.level().getGameTime();
        if (current >= limit || now < nextWardPoint.getOrDefault(player.getUUID(), Long.MIN_VALUE)) {
            return;
        }

        int cost = AnimusConfig.thaumaturge.wardEvPerPoint.get();
        if (cost > 0 && !player.getAbilities().instabuild) {
            IAnima anima = NeoVitaeAPI.getInstance().getAnima(player.getUUID());
            if (anima == null || anima.getCurrentEV() < cost) {
                return;
            }
            anima.syphon(AnimaTicket.create(cost));
        }
        player.setAbsorptionAmount((float) Math.min(limit, current + 1));
        nextWardPoint.put(player.getUUID(), now + AnimusConfig.thaumaturge.wardRechargeTicks.get());
    }

    @SubscribeEvent
    public void onDamagePre(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getAbsorptionAmount() > 0) {
            SentientUpgradeHelper.addExperience(player, RUNIC_WARD, WARD_EXPERIENCE);
        }
    }

    @SubscribeEvent
    public void onDamagePost(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            nextWardPoint.merge(player.getUUID(), player.level().getGameTime() + DAMAGE_DELAY, Math::max);
        }
    }

    @SubscribeEvent
    public void onSpellCast(SpellCastEvent.Post event) {
        if (event.caster() instanceof ServerPlayer player) {
            SentientUpgradeHelper.addExperience(player, VIS_CONDUIT, CAST_EXPERIENCE);
        }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        nextWardPoint.remove(event.getEntity().getUUID());
    }
}
