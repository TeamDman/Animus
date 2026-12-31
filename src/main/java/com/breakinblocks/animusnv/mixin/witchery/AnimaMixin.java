package com.breakinblocks.animusnv.mixin.witchery;

import com.breakinblocks.animusnv.compat.witchery.CurseOfThinBlood;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.common.datacomponent.Anima;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Anima.class)
public abstract class AnimaMixin {

    @Inject(method = "syphon", at = @At("RETURN"))
    private void animusnv$bleedThinBlood(AnimaTicket ticket, CallbackInfoReturnable<Integer> cir) {
        CurseOfThinBlood.onSyphon((IAnima) this, cir.getReturnValue());
    }
}
