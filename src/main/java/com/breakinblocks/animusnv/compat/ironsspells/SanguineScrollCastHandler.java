package com.breakinblocks.animusnv.compat.ironsspells;

import io.redspace.ironsspellbooks.spells.SpellcastingComponentTypes;
import io.redspace.skillcasting.cast.CastContext;
import io.redspace.skillcasting.cast.CastResult;
import io.redspace.skillcasting.event.BuildCastContextEvent;
import io.redspace.skillcasting.event.SkillCastEvent;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;

public class SanguineScrollCastHandler {

    public static void register() {
        NeoForge.EVENT_BUS.register(SanguineScrollCastHandler.class);
    }

    @SubscribeEvent
    public static void onBuildCast(BuildCastContextEvent.Post event) {
        if (event.context().getCastSource().isType(ItemSanguineScroll.CAST_SOURCE)) {
            event.context().set(SpellcastingComponentTypes.IGNORE_MANA, Unit.INSTANCE);
        }
    }

    @SubscribeEvent
    public static void onCheckCast(SkillCastEvent.Check event) {
        CastContext castContext = event.getCastContext();
        if (event.getResult().isFailure() || !castContext.getCastSource().isType(ItemSanguineScroll.CAST_SOURCE)
            || !castContext.has(SkillcastingComponentTypes.RECAST_CONFIG)
            || castContext.entityOwner() instanceof Player player && player.isCreative()) {
            return;
        }
        event.setResult(CastResult.failure(Component.translatable("ui.irons_spellbooks.cast_error_scroll",
            Component.translatable(castContext.skill().value().getDescriptionId())).withStyle(ChatFormatting.RED)));
    }
}
