package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.rituals.RitualAreaDescriptors;
import com.breakinblocks.animusnv.util.AnimusRitualHelper;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.ritual.EnumRuneType;
import com.breakinblocks.neovitae.ritual.IMasterRitualStone;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualComponent;
import com.klikli_dev.occultism.common.blockentity.GoldenSacrificialBowlBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Consumer;

public class RitualSubstituteSacrifice extends Ritual {

    public static final String EFFECT_RANGE = "effect";
    private static final int DEFAULT_RADIUS = 10;
    private static final int MAX_RADIUS = 16;

    public RitualSubstituteSacrifice() {
        super(Constants.Rituals.SUBSTITUTE_SACRIFICE, 0, 5000,
            "ritual." + Constants.Mod.MODID + "." + Constants.Rituals.SUBSTITUTE_SACRIFICE);
        addBlockRange(EFFECT_RANGE, RitualAreaDescriptors.symmetricCube(DEFAULT_RADIUS));
        setMaximumVolumeAndDistanceOfRange(EFFECT_RANGE,
            RitualAreaDescriptors.maximumVolume(MAX_RADIUS, MAX_RADIUS), MAX_RADIUS, MAX_RADIUS);
    }

    @Override
    public void performRitual(IMasterRitualStone mrs) {
        if (!(mrs.getWorldObj() instanceof ServerLevel level)) {
            return;
        }
        BlockPos masterPos = mrs.getMasterBlockPos();
        IAnima anima = AnimusRitualHelper.getOwnerNetwork(mrs);
        if (anima == null) {
            return;
        }
        for (GoldenSacrificialBowlBlockEntity bowl : PentacleHelper.findWaitingBowls(level,
            getBlockRange(EFFECT_RANGE).getAABB(masterPos), masterPos)) {
            PentacleHelper.Substitute substitute =
                PentacleHelper.findSubstitute(bowl.getCurrentRitualRecipe().value()).orElse(null);
            if (substitute == null) {
                continue;
            }
            if (anima.getCurrentEV() < substitute.price()) {
                AnimusRitualHelper.emitSmokeParticles(level, masterPos);
                continue;
            }
            anima.syphon(AnimaTicket.create(substitute.price()));
            bowl.notifySacrifice(substitute.type().create(level, EntitySpawnReason.COMMAND) instanceof LivingEntity victim ? victim : null);
            BlockPos pos = bowl.getBlockPos();
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5,
                20, 0.3, 0.4, 0.3, 0.1);
            level.playSound(null, pos, SoundEvents.SOUL_ESCAPE.value(), SoundSource.BLOCKS, 1.0F, 0.6F);
            return;
        }
    }

    @Override
    public int getRefreshCost() {
        return 0;
    }

    @Override
    public void gatherComponents(Consumer<RitualComponent> components) {
        addParallelRunes(components, 1, 0, EnumRuneType.FIRE);
        addCornerRunes(components, 2, 0, EnumRuneType.TENEBRAE);
        addParallelRunes(components, 3, 0, EnumRuneType.WATER);
        addCornerRunes(components, 3, 0, EnumRuneType.FIRE);
        addOffsetRunes(components, 1, 3, 0, EnumRuneType.TENEBRAE);
        addCornerRunes(components, 3, 1, EnumRuneType.WATER);
        addCornerRunes(components, 3, 2, EnumRuneType.TENEBRAE);
    }

    @Override
    public Ritual getNewCopy() {
        return new RitualSubstituteSacrifice();
    }
}
