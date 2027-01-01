package com.breakinblocks.animusnv.compat.thaumaturge;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.compat.ThaumaturgeCompat;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.leclowndu93150.thaumaturge.api.golems.IGolemAPI;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellCastEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

public class ThaumaturgeHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onSpellCast(SpellCastEvent.Pre event) {
        if (!(event.caster() instanceof ServerPlayer player) || player.getAbilities().instabuild || event.visCost() <= 0) {
            return;
        }
        ItemStack wand = BloodWand.findCastingWand(player, event.focus());
        if (BloodWand.isBloodWand(wand)) {
            BloodWand.coverCast(wand, player, event.focus(), event.spell(), event.visCost());
        }
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()
                || !(event.getSource().getEntity() instanceof IGolemAPI golem)
                || golem.properties().material() != ThaumaturgeCompat.BLOOD_GOLEM.get()) {
            return;
        }
        int gained = getGolemEv(victim.getMaxHealth());
        if (gained <= 0) {
            return;
        }
        golem.ownerIdentity().ifPresent(owner -> {
            IAnima anima = NeoVitaeAPI.getInstance().getAnima(owner);
            if (anima != null) {
                anima.add(AnimaTicket.create(gained), AnimusConfig.thaumaturge.golemEvLimit.get());
            }
        });
    }

    public static int getGolemEv(float maxHealth) {
        return Math.min(AnimusConfig.thaumaturge.golemMaxEvPerKill.get(),
            Math.round(maxHealth * AnimusConfig.thaumaturge.golemEvPerHealth.get()));
    }
}
