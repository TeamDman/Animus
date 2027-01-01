package com.breakinblocks.animusnv.mixin;

import com.breakinblocks.animusnv.items.ItemSentientShield;
import com.breakinblocks.neovitae.common.item.soul.HellforgedHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerDisableShieldMixin {
    @Inject(method = "disableShield", at = @At("HEAD"), cancellable = true)
    private void animusnv$keepHellforgedShield(CallbackInfo ci) {
        ItemStack shield = ((Player) (Object) this).getUseItem();
        if (shield.getItem() instanceof ItemSentientShield && HellforgedHelper.isHellforged(shield)) {
            ci.cancel();
        }
    }
}
