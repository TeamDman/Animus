package com.breakinblocks.animusnv.compat.sporebound;

import com.breakinblocks.neovitae.common.effect.NVMobEffects;
import com.mojang.serialization.MapCodec;
import dev.traverse.sporebound.api.SpellEffect;
import dev.traverse.sporebound.effect.SporePalette;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class SpiritusSnareSpell implements SpellEffect {
    public static final MapCodec<SpiritusSnareSpell> CODEC = MapCodec.unit(SpiritusSnareSpell::new);

    @Override
    public MapCodec<SpiritusSnareSpell> codec() {
        return CODEC;
    }

    @Override
    public boolean canAffect(Level level, Player player, HitResult hit) {
        return hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity target
                && target.isAlive() && target != player && !target.isAlliedTo(player)
                && (!(target instanceof Player other) || player.canHarmPlayer(other));
    }

    @Override
    public void affect(ServerLevel level, Player player, HitResult hit, SporePalette palette) {
        if (canAffect(level, player, hit)) {
            LivingEntity target = (LivingEntity) ((EntityHitResult) hit).getEntity();
            target.addEffect(new MobEffectInstance(NVMobEffects.SPIRITUS_SNARE, 60, 0), player);
        }
    }

    @Override
    public boolean canAffectSelf(Level level, Player player, SporePalette palette, boolean lasting) {
        return false;
    }

    @Override
    public void affectSelf(ServerLevel level, Player player, SporePalette palette, boolean lasting) {
    }
}
