package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.neovitae.common.blockentity.AraVitaeTile;
import com.breakinblocks.neovitae.common.damagesource.NVDamageSources;
import com.breakinblocks.neovitae.common.datamap.EntitySacrificeHelper;
import com.breakinblocks.neovitae.common.tag.NVTags;
import com.klikli_dev.occultism.common.entity.familiar.IFamiliar;
import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;

import javax.annotation.Nullable;
import java.util.Comparator;

public class AltarTormentorJob extends BloodBoundJob<AraVitaeTile> {

    public static final TagKey<EntityType<?>> DISALLOW_TORMENT = TagKey.create(Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "disallow_torment"));

    private long nextStrike;

    public AltarTormentorJob(SpiritEntity entity) {
        super(entity, AraVitaeTile.class);
    }

    @Override
    protected void work(ServerLevel level, @Nullable AraVitaeTile altar) {
        if (altar == null || altar.getCurrentBlood() >= altar.getCapacity()) {
            entity.getNavigation().stop();
            return;
        }
        level.getEntitiesOfClass(Mob.class, workArea(), AltarTormentorJob::canTorment).stream()
            .sorted(Comparator.comparingDouble(entity::distanceToSqr))
            .filter(this::canReach)
            .findFirst()
            .ifPresent(victim -> {
                if (approach(victim) && level.getGameTime() >= nextStrike) {
                    nextStrike = level.getGameTime() + AnimusConfig.occultism.tormentorInterval.get();
                    entity.swing(InteractionHand.MAIN_HAND);
                    strike(level, altar, victim);
                }
            });
    }

    public static boolean canTorment(LivingEntity victim) {
        return victim.isAlive()
            && !victim.isInvulnerable()
            && !victim.hasCustomName()
            && !(victim instanceof SpiritEntity)
            && !(victim instanceof IFamiliar)
            && !(victim instanceof OwnableEntity pet && pet.getOwnerReference() != null)
            && !victim.getType().builtInRegistryHolder().is(DISALLOW_TORMENT)
            && !victim.getType().builtInRegistryHolder().is(NVTags.Entities.NO_SACRIFICE)
            && !victim.getType().builtInRegistryHolder().is(NVTags.Entities.WELL_OF_SUFFERING_BLACKLIST);
    }

    public static int strike(ServerLevel level, AraVitaeTile altar, LivingEntity victim) {
        float before = victim.getHealth();
        victim.hurtServer(level, level.damageSources().source(NVDamageSources.RITUAL), AnimusConfig.occultism.tormentorDamage.get().floatValue());
        float dealt = before - Math.max(0, victim.getHealth());
        if (dealt <= 0) {
            return 0;
        }
        int ev = EntitySacrificeHelper.calculateEV(victim, dealt);
        if (victim.isBaby()) {
            ev /= 2;
        }
        altar.addSacrificeEV(ev, true);
        return ev;
    }
}
