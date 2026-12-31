package com.breakinblocks.animusnv.mixin;

import com.breakinblocks.animusnv.compat.ironsspells.CrimsonWillSpellHandler;
import com.breakinblocks.animusnv.compat.ironsspells.SpellCastingHandler;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.skillcasting.cast.CastContext;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractSpell.class, remap = false)
public class AbstractSpellMixin {
    /** Substitute only the value used for eligibility; never grant spendable mana here. */
    @Redirect(method = "canBeCastBy", at = @At(value = "INVOKE",
        target = "Lio/redspace/ironsspellbooks/data/MagicData;getMana()F"))
    private float animus$checkEV(MagicData data, CastContext castContext) {
        int cost = ((AbstractSpell) (Object) this).getManaCost(castContext);
        return castContext.caster().get() instanceof Player player && !player.level().isClientSide()
            && SpellCastingHandler.canPayWithEV(player, cost) ? Math.max(data.getMana(), cost) : data.getMana();
    }

    @Inject(method = "buildContextComponents", at = @At("TAIL"))
    private void animus$empowerCast(CastContext castContext, CallbackInfo ci) {
        CrimsonWillSpellHandler.empower(castContext);
    }
}
