package com.breakinblocks.animusnv.compat.witchery;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.items.sigils.effects.ISympatheticSigilEffect;
import com.breakinblocks.neovitae.api.sigil.ISigilEffect;
import com.breakinblocks.neovitae.api.sigil.SigilType;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.item.sigil.SigilItem;
import com.breakinblocks.neovitae.util.helper.BlockProtectionHelper;
import com.breakinblocks.animusnv.util.AnimusRitualHelper;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

public record SympathySigilEffect() implements ISigilEffect {
    public static final MapCodec<SympathySigilEffect> CODEC = MapCodec.unit(SympathySigilEffect::new);

    private static final String MESSAGE = "text.component.animusnv.sympathy.";

    @Override
    public MapCodec<? extends ISigilEffect> codec() {
        return CODEC;
    }

    @Override
    public boolean useOnAir(Level level, Player player, ItemStack stack) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }

        ItemStack carried = player.getOffhandItem();
        if (!(carried.getItem() instanceof SigilItem sigil)
                || !(sigil.getSigilEffect(carried, level) instanceof ISympatheticSigilEffect effect)) {
            return refuse(player, "no_sigil");
        }

        Binding binding = sigil.getBinding(carried);
        if (binding == null || binding.isEmpty()) {
            return refuse(player, "unbound");
        }

        ItemStack taglock = WitcheryBridge.findTaglock(player);
        if (taglock == null) {
            return refuse(player, "no_taglock");
        }

        LivingEntity target = WitcheryBridge.getTaglockTarget(taglock, level);
        if (target == null || !target.isAlive() || target.level() != level
                || target.distanceTo(player) > AnimusConfig.witchery.sympathyRange.get()) {
            return refuse(player, "out_of_reach");
        }

        if (effect.isHarmful() && !mayHarm(player, target)) {
            return refuse(player, "protected");
        }

        IAnima anima = AnimusRitualHelper.getNetworkForBoundItem(player, carried);
        int cost = getCost(sigil, carried, level);
        if (!player.isCreative() && (anima == null || anima.getCurrentEV() < cost)) {
            return refuse(player, "no_ev");
        }

        if (!effect.castThroughTaglock(serverLevel, player, target)) {
            return refuse(player, "no_effect");
        }

        if (!player.isCreative() && cost > 0) {
            anima.syphon(AnimaTicket.create(cost));
        }

        serverLevel.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
            20, 0.4, 0.5, 0.4, 0.05);
        player.displayClientMessage(Component.translatable(MESSAGE + "cast", target.getDisplayName())
            .withStyle(ChatFormatting.DARK_PURPLE), true);
        return true;
    }

    public static int getCost(SigilItem sigil, ItemStack stack, Level level) {
        int cost = 0;
        for (SigilType.UseContext context : SigilType.UseContext.values()) {
            if (context != SigilType.UseContext.ACTIVE) {
                cost = Math.max(cost, sigil.getLpCost(stack, level, context));
            }
        }
        return (int) Math.min(Integer.MAX_VALUE, Math.ceil(cost * AnimusConfig.witchery.sympathyCostMultiplier.get()));
    }

    private static boolean mayHarm(Player caster, LivingEntity target) {
        if (target instanceof Player victim && victim != caster
                && (!AnimusConfig.witchery.sympathyAffectsPlayers.get() || victim.isCreative() || victim.isSpectator()
                || !caster.canHarmPlayer(victim))) {
            return false;
        }
        return BlockProtectionHelper.canModifyBlock(target.level(), target.blockPosition(), caster)
            && !NeoForge.EVENT_BUS.post(new AttackEntityEvent(caster, target)).isCanceled();
    }

    private static boolean refuse(Player player, String reason) {
        player.displayClientMessage(Component.translatable(MESSAGE + reason).withStyle(ChatFormatting.RED), true);
        return false;
    }
}
