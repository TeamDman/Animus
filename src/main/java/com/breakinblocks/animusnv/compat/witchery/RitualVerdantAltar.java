package com.breakinblocks.animusnv.compat.witchery;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.rituals.RitualAreaDescriptors;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.spiritus.ISpiritusHandler;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.ritual.EnumRuneType;
import com.breakinblocks.neovitae.ritual.IMasterRitualStone;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualComponent;
import dev.sterner.witchery.content.block.altar.AltarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

import java.util.function.Consumer;

public class RitualVerdantAltar extends Ritual {
    public static final String ALTAR_RANGE = "altar";
    private static final int DEFAULT_RADIUS = 10;
    private static final int MAX_RADIUS = 24;

    public RitualVerdantAltar() {
        super(Constants.Rituals.VERDANT_ALTAR, 0, 1000, "ritual." + Constants.Mod.MODID + "." + Constants.Rituals.VERDANT_ALTAR);
        addBlockRange(ALTAR_RANGE, RitualAreaDescriptors.symmetricCube(DEFAULT_RADIUS));
        setMaximumVolumeAndDistanceOfRange(ALTAR_RANGE,
            RitualAreaDescriptors.maximumVolume(MAX_RADIUS, MAX_RADIUS), MAX_RADIUS, MAX_RADIUS);
    }

    @Override
    public void performRitual(IMasterRitualStone mrs) {
        if (!(mrs.getWorldObj() instanceof ServerLevel level)) {
            return;
        }

        BlockPos masterPos = mrs.getMasterBlockPos();
        AltarBlockEntity altar = WitcheryBridge.findAltar(level, masterPos, getBlockRange(ALTAR_RANGE).getAABB(masterPos),
            candidate -> candidate.getCurrentPower() < candidate.getMaxPower());
        if (altar == null) {
            return;
        }

        ISpiritusHandler spiritus = NeoVitaeAPI.getInstance().getSpiritusHandler();
        int powerPerSpiritus = AnimusConfig.witchery.verdantAltarPowerPerSpiritus.get();
        double available = Math.min(AnimusConfig.witchery.verdantAltarSpiritusPerCycle.get(),
            spiritus.getCurrentSpiritus(level, masterPos, SpiritusType.RAW));
        int power = Math.min(altar.getMaxPower() - altar.getCurrentPower(), (int) Math.floor(available * powerPerSpiritus));
        if (power <= 0) {
            return;
        }

        spiritus.drainSpiritus(level, masterPos, SpiritusType.RAW, (double) power / powerPerSpiritus);
        WitcheryBridge.changeAltarPower(altar, power);

        BlockPos altarPos = altar.getBlockPos();
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, altarPos.getX() + 0.5, altarPos.getY() + 1.2, altarPos.getZ() + 0.5,
            6, 0.6, 0.2, 0.6, 0.0);
    }

    @Override
    public int getRefreshCost() {
        return 0;
    }

    @Override
    public void gatherComponents(Consumer<RitualComponent> components) {
        addCornerRunes(components, 1, 0, EnumRuneType.EARTH);
        addParallelRunes(components, 2, 0, EnumRuneType.TENEBRAE);
        addCornerRunes(components, 3, 0, EnumRuneType.WATER);
        addParallelRunes(components, 3, 1, EnumRuneType.EARTH);
    }

    @Override
    public Ritual getNewCopy() {
        return new RitualVerdantAltar();
    }
}
