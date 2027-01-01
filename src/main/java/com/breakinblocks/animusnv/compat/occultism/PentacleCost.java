package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.klikli_dev.occultism.crafting.recipe.RitualRecipe;
import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

import javax.annotation.Nullable;
import java.util.UUID;

public final class PentacleCost {

    private static final Codec<Integer> COST_CODEC = ExtraCodecs.NON_NEGATIVE_INT;

    public static final DataMapType<Item, Integer> EV_COST = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(Constants.Mod.MODID, "pentacle_ev_cost"),
        Registries.ITEM, COST_CODEC).synced(COST_CODEC, true).build();

    private PentacleCost() {}

    public static int get(ItemStack dummy) {
        Integer cost = dummy.getItemHolder().getData(EV_COST);
        return cost == null ? 0 : cost;
    }

    public static boolean canPay(RitualRecipe recipe, @Nullable ServerPlayer player) {
        int cost = get(recipe.getRitualDummy());
        if (cost <= 0) {
            return true;
        }
        if (player == null) {
            return false;
        }
        if (NeoVitaeAPI.getInstance().getAnima(player.getUUID()).getCurrentEV() >= cost) {
            return true;
        }
        player.displayClientMessage(Component.translatable("message.animusnv.pentacle.not_enough_ev", cost)
            .withStyle(ChatFormatting.RED), false);
        return false;
    }

    public static void pay(RitualRecipe recipe, @Nullable ServerPlayer player) {
        int cost = get(recipe.getRitualDummy());
        if (cost > 0 && player != null) {
            NeoVitaeAPI.getInstance().getAnima(player.getUUID()).syphon(AnimaTicket.create(cost));
        }
    }

    public static void refund(RitualRecipe recipe, @Nullable UUID caster) {
        int cost = get(recipe.getRitualDummy());
        if (cost > 0 && caster != null) {
            IAnima anima = NeoVitaeAPI.getInstance().getAnima(caster);
            anima.add(AnimaTicket.create(cost), Integer.MAX_VALUE);
        }
    }
}
