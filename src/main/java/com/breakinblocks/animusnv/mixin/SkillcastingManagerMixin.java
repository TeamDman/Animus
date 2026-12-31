package com.breakinblocks.animusnv.mixin;

import com.breakinblocks.animusnv.compat.ironsspells.SpellCastingHandler;
import io.redspace.skillcasting.cast.CastContext;
import io.redspace.skillcasting.cast.SkillcastingManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkillcastingManager.class, remap = false)
public class SkillcastingManagerMixin {
    @Inject(method = "onCast", at = @At("HEAD"), cancellable = true)
    private static void animus$payEV(CastContext castContext, CallbackInfo ci) {
        if (!SpellCastingHandler.payForCast(castContext)) {
            SpellCastingHandler.abortUnpaidCast(castContext);
            ci.cancel();
        }
    }
}
