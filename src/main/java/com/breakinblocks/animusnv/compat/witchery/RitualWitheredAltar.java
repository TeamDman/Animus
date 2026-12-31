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

public class RitualWitheredAltar extends Ritual {
    public static final String ALTAR_RANGE = "altar";
    private static final int DEFAULT_RADIUS = 10;
    private static final int MAX_RADIUS = 24;

    public RitualWitheredAltar() {
        super(Constants.Rituals.WITHERED_ALTAR, 0, 1000, "ritual." + Constants.Mod.MODID + "." + Constants.Rituals.WITHERED_ALTAR);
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
            candidate -> candidate.getCurrentPower() > 0);
        if (altar == null) {
            return;
        }

        ISpiritusHandler spiritus = NeoVitaeAPI.getInstance().getSpiritusHandler();
        int powerPerSpiritus = AnimusConfig.witchery.witheredAltarPowerPerSpiritus.get();
        double room = spiritus.getMaxSpiritus(level, masterPos, SpiritusType.RAW)
            - spiritus.getCurrentSpiritus(level, masterPos, SpiritusType.RAW);
        double wanted = Math.min(AnimusConfig.witchery.witheredAltarSpiritusPerCycle.get(), room);
        int power = Math.min(altar.getCurrentPower(), (int) Math.ceil(wanted * powerPerSpiritus));
        if (power <= 0) {
            return;
        }

        double gained = Math.min(wanted, (double) power / powerPerSpiritus);
        WitcheryBridge.changeAltarPower(altar, -power);
        spiritus.addSpiritus(level, masterPos, SpiritusType.RAW, gained);

        BlockPos altarPos = altar.getBlockPos();
        level.sendParticles(ParticleTypes.SMOKE, altarPos.getX() + 0.5, altarPos.getY() + 1.2, altarPos.getZ() + 0.5,
            10, 0.6, 0.2, 0.6, 0.01);
    }

    @Override
    public int getRefreshCost() {
        return 0;
    }

    @Override
    public void gatherComponents(Consumer<RitualComponent> components) {
        addCornerRunes(components, 1, 0, EnumRuneType.TENEBRAE);
        addParallelRunes(components, 2, 0, EnumRuneType.EARTH);
        addCornerRunes(components, 3, 0, EnumRuneType.FIRE);
        addParallelRunes(components, 3, 1, EnumRuneType.TENEBRAE);
    }

    @Override
    public Ritual getNewCopy() {
        return new RitualWitheredAltar();
    }
}
