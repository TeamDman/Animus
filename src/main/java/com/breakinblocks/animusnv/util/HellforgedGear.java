package com.breakinblocks.animusnv.util;

import com.breakinblocks.neovitae.NeoVitae;
import com.breakinblocks.neovitae.common.item.soul.HellforgedHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

public final class HellforgedGear {
    public static final int STRAIGHT_FLIGHT_TICKS = 100;

    private HellforgedGear() {
    }

    public static double damageMultiplier(ItemStack stack) {
        return HellforgedHelper.isHellforged(stack) ? NeoVitae.SERVER_CONFIG.HELLFORGED_DAMAGE_MULTIPLIER.get() : 1.0;
    }

    public static void appendPerk(ItemStack stack, Consumer<Component> tooltip, String perkKey) {
        if (HellforgedHelper.isHellforged(stack)) {
            tooltip.accept(line(Component.translatable(perkKey)));
        }
    }

    public static void appendWeaponPerks(ItemStack stack, Consumer<Component> tooltip, String flightKey) {
        if (!HellforgedHelper.isHellforged(stack)) {
            return;
        }
        tooltip.accept(line(Component.translatable(flightKey)));
        long damage = Math.round((damageMultiplier(stack) - 1.0) * 100);
        if (damage > 0) {
            tooltip.accept(line(Component.translatable("tooltip.animusnv.hellforged.damage", damage)));
        }
        long drain = Math.round((1.0 - HellforgedHelper.drainMultiplier(stack)) * 100);
        if (drain > 0) {
            tooltip.accept(line(Component.translatable("tooltip.animusnv.hellforged.drain", drain)));
        }
    }

    private static Component line(MutableComponent text) {
        return text.withStyle(ChatFormatting.GOLD);
    }
}
