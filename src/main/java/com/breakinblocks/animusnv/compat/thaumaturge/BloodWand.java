package com.breakinblocks.animusnv.compat.thaumaturge;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.compat.ThaumaturgeCompat;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellSummary;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.leclowndu93150.thaumaturge.api.wands.WandVis;
import com.leclowndu93150.thaumaturge.content.spell.item.FocusItems;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

public final class BloodWand {

    private static final int CENTIVIS_PER_VIS = 100;

    private BloodWand() {
    }

    public static boolean isBloodWand(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemWand)) {
            return false;
        }
        WandRod rod = WandVisHelper.getParts(stack).rod();
        return rod == ThaumaturgeCompat.BLOOD_ROD.get() || rod == ThaumaturgeCompat.BLOOD_STAFF.get();
    }

    public static int evCost(int centivis) {
        return (int) Math.min(Integer.MAX_VALUE,
            (long) Math.ceil((double) centivis * AnimusConfig.thaumaturge.wandEvPerVis.get() / CENTIVIS_PER_VIS));
    }

    public static ItemStack findCastingWand(ServerPlayer player, ItemStack focus) {
        InteractionHand used = player.isUsingItem() ? player.getUsedItemHand() : InteractionHand.MAIN_HAND;
        InteractionHand other = used == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        for (InteractionHand hand : new InteractionHand[] {used, other}) {
            ItemStack held = player.getItemInHand(hand);
            if (held.getItem() instanceof ItemWand wand
                    && ItemStack.isSameItemSameComponents(wand.socketedFocus(held), focus)) {
                return held;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean coverCast(ItemStack wand, ServerPlayer player, ItemStack focus, Spell spell, float visCost) {
        SpellSummary summary = Spells.analyze(spell, Spells.tierOf(focus).orElse(null), player.registryAccess(), player);
        Map<ResourceKey<IAspect>, Integer> split = WandVisHelper.primalSplit(
            Math.round(visCost * CENTIVIS_PER_VIS), FocusItems.aspects(summary, player.registryAccess()));

        int capacity = WandVisHelper.getMaxVis(wand);
        WandVis filled = WandVisHelper.getAllVis(wand);
        long missing = 0;
        for (Map.Entry<ResourceKey<IAspect>, Integer> entry : split.entrySet()) {
            double modifier = WandVisHelper.getConsumptionModifier(wand, player, entry.getKey(), false);
            int owed = (int) Math.min(Integer.MAX_VALUE, (long) (entry.getValue() * modifier));
            int held = filled.amount(entry.getKey());
            if (owed > capacity) {
                return false;
            }
            if (held < owed) {
                missing += owed - held;
                filled = filled.with(entry.getKey(), owed);
            }
        }
        if (missing <= 0) {
            return true;
        }
        if (missing > Integer.MAX_VALUE || !spend(player, evCost((int) missing))) {
            return false;
        }
        WandVisHelper.setAllVis(wand, filled);
        return true;
    }

    public static int refill(ItemStack wand, ServerPlayer player, int centivis) {
        if (centivis <= 0) {
            return 0;
        }
        int capacity = WandVisHelper.getMaxVis(wand);
        WandVis vis = WandVisHelper.getAllVis(wand);
        ResourceKey<IAspect> lowest = null;
        int least = capacity;
        for (ResourceKey<IAspect> primal : TTAspects.PRIMALS) {
            if (vis.amount(primal) < least) {
                least = vis.amount(primal);
                lowest = primal;
            }
        }
        if (lowest == null) {
            return 0;
        }
        int added = Math.min(centivis, capacity - least);
        if (!spend(player, evCost(added))) {
            return 0;
        }
        WandVisHelper.setAllVis(wand, vis.with(lowest, least + added));
        return added;
    }

    private static boolean spend(ServerPlayer player, int cost) {
        if (cost <= 0 || player.getAbilities().instabuild) {
            return true;
        }
        IAnima anima = NeoVitaeAPI.getInstance().getAnima(player.getUUID());
        if (anima == null || anima.getCurrentEV() < cost) {
            return false;
        }
        return anima.syphon(AnimaTicket.create(cost)) >= cost;
    }
}
