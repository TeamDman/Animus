package com.breakinblocks.animusnv.compat.thaumaturge;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.api.spiritus.ISpiritusHandler;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.ritual.EnumRuneType;
import com.breakinblocks.neovitae.ritual.IMasterRitualStone;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualComponent;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

import java.util.function.Consumer;

public class RitualEldritchWill extends Ritual {

    private static final int CHUNK = 16;

    public RitualEldritchWill() {
        super(Constants.Rituals.ELDRITCH, 0, 5000, "ritual." + Constants.Mod.MODID + "." + Constants.Rituals.ELDRITCH);
    }

    @Override
    public void performRitual(IMasterRitualStone mrs) {
        if (!(mrs.getWorldObj() instanceof ServerLevel level)) {
            return;
        }
        BlockPos masterPos = mrs.getMasterBlockPos();
        ISpiritusHandler spiritus = NeoVitaeAPI.getInstance().getSpiritusHandler();
        double rate = AnimusConfig.thaumaturge.eldritchWillSpiritusPerFlux.get();
        double room = spiritus.getMaxSpiritus(level, masterPos, SpiritusType.RAW)
            - spiritus.getCurrentSpiritus(level, masterPos, SpiritusType.RAW);
        float wanted = (float) Math.min(AnimusConfig.thaumaturge.eldritchWillFluxPerCycle.get(), room / rate);
        if (wanted <= 0) {
            return;
        }

        int radius = AnimusConfig.thaumaturge.eldritchWillChunkRadius.get();
        if (drainFlux(level, masterPos, radius, wanted, true) <= 0) {
            return;
        }

        IAnima anima = NeoVitaeAPI.getInstance().getAnima(mrs.getOwner());
        int cost = getRefreshCost();
        if (anima == null || anima.getCurrentEV() < cost) {
            return;
        }
        anima.syphon(AnimaTicket.create(cost));

        float drained = drainFlux(level, masterPos, radius, wanted, false);
        spiritus.addSpiritus(level, masterPos, SpiritusType.RAW, drained * rate);
        level.sendParticles(ParticleTypes.WITCH, masterPos.getX() + 0.5, masterPos.getY() + 1.2, masterPos.getZ() + 0.5,
            8, 0.4, 0.3, 0.4, 0.01);
    }

    private static float drainFlux(ServerLevel level, BlockPos center, int radius, float wanted, boolean simulate) {
        float drained = 0;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                BlockPos pos = center.offset(x * CHUNK, 0, z * CHUNK);
                if (drained < wanted && level.isLoaded(pos)) {
                    drained += AuraHelper.drainFlux(level, pos, wanted - drained, simulate);
                }
            }
        }
        return drained;
    }

    @Override
    public int getRefreshCost() {
        return AnimusConfig.thaumaturge.eldritchWillEvCost.get();
    }

    @Override
    public void gatherComponents(Consumer<RitualComponent> components) {
        addCornerRunes(components, 2, 1, EnumRuneType.EARTH);
        addParallelRunes(components, 2, 0, EnumRuneType.TENEBRAE);
        addCornerRunes(components, 1, 0, EnumRuneType.AIR);
        addCornerRunes(components, 3, 0, EnumRuneType.TENEBRAE);
        addParallelRunes(components, 3, 1, EnumRuneType.WATER);
    }

    @Override
    public Ritual getNewCopy() {
        return new RitualEldritchWill();
    }
}
