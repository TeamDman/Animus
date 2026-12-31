package com.breakinblocks.animusnv.compat.thaumaturge;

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
import com.leclowndu93150.thaumaturge.api.taint.TaintApi;
import com.leclowndu93150.thaumaturge.content.entity.AbstractTaintSeed;
import com.leclowndu93150.thaumaturge.content.entity.EntityTaintSeedPrime;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public class RitualCleansing extends Ritual {

    public static final String EFFECT_RANGE = "effect";
    private static final int DEFAULT_RADIUS = 16;
    private static final int MAX_RADIUS = 32;
    private static final int PRIME_COST_FACTOR = 4;
    private static final int CHUNK_CENTER = 8;
    private static final float CLEAN_PER_CYCLE = 0.1F;

    public RitualCleansing() {
        super(Constants.Rituals.CLEANSING, 0, 10000, "ritual." + Constants.Mod.MODID + "." + Constants.Rituals.CLEANSING);
        addBlockRange(EFFECT_RANGE, RitualAreaDescriptors.symmetricCube(DEFAULT_RADIUS));
        setMaximumVolumeAndDistanceOfRange(EFFECT_RANGE,
            RitualAreaDescriptors.maximumVolume(MAX_RADIUS, MAX_RADIUS), MAX_RADIUS, MAX_RADIUS);
    }

    private AABB area(IMasterRitualStone mrs) {
        return getBlockRange(EFFECT_RANGE).getAABB(mrs.getMasterBlockPos());
    }

    @Override
    public boolean canActivate(IMasterRitualStone mrs, Player player) {
        return !(mrs.getWorldObj() instanceof ServerLevel level)
            || !findSeeds(level, area(mrs)).isEmpty()
            || cleanChunks(level, mrs.getMasterBlockPos(), area(mrs), true);
    }

    @Override
    public void performRitual(IMasterRitualStone mrs) {
        if (!(mrs.getWorldObj() instanceof ServerLevel level)) {
            return;
        }
        BlockPos masterPos = mrs.getMasterBlockPos();
        AABB area = area(mrs);
        ISpiritusHandler spiritus = NeoVitaeAPI.getInstance().getSpiritusHandler();
        double stored = spiritus.getCurrentSpiritus(level, masterPos, SpiritusType.RAW);

        List<AbstractTaintSeed> seeds = findSeeds(level, area);
        if (!seeds.isEmpty()) {
            AbstractTaintSeed seed = seeds.stream()
                .min(Comparator.comparingDouble(found -> found.distanceToSqr(masterPos.getCenter()))).orElseThrow();
            double cost = AnimusConfig.thaumaturge.cleansingSpiritusPerSeed.get()
                * (seed instanceof EntityTaintSeedPrime ? PRIME_COST_FACTOR : 1);
            if (stored < cost) {
                return;
            }
            spiritus.drainSpiritus(level, masterPos, SpiritusType.RAW, cost);
            BlockPos seedPos = seed.blockPosition();
            seed.discard();
            TaintApi.removeTaintSeed(level, seedPos);
            TaintApi.cleanEcologicalPressure(level, seedPos, 1.0F);
            level.sendParticles(ParticleTypes.END_ROD, seed.getX(), seed.getY() + 0.8, seed.getZ(), 40, 0.5, 0.8, 0.5, 0.05);
            level.playSound(null, seedPos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0F, 1.4F);
            return;
        }

        if (!cleanChunks(level, masterPos, area, true)) {
            mrs.stopRitual(BreakType.DEACTIVATE);
            return;
        }
        double cost = AnimusConfig.thaumaturge.cleansingSpiritusPerCycle.get();
        if (stored >= cost) {
            spiritus.drainSpiritus(level, masterPos, SpiritusType.RAW, cost);
            cleanChunks(level, masterPos, area, false);
        }
    }

    public static List<AbstractTaintSeed> findSeeds(Level level, AABB area) {
        return level.getEntitiesOfClass(AbstractTaintSeed.class, area, seed -> seed.isAlive());
    }

    private static boolean cleanChunks(ServerLevel level, BlockPos masterPos, AABB area, boolean simulate) {
        boolean found = false;
        for (int x = SectionPos.blockToSectionCoord(area.minX); x <= SectionPos.blockToSectionCoord(area.maxX); x++) {
            for (int z = SectionPos.blockToSectionCoord(area.minZ); z <= SectionPos.blockToSectionCoord(area.maxZ); z++) {
                BlockPos pos = new BlockPos(SectionPos.sectionToBlockCoord(x, CHUNK_CENTER), masterPos.getY(),
                    SectionPos.sectionToBlockCoord(z, CHUNK_CENTER));
                if (level.isLoaded(pos) && TaintApi.getEcologicalPressure(level, pos) > 0) {
                    found = true;
                    if (!simulate) {
                        TaintApi.cleanEcologicalPressure(level, pos, CLEAN_PER_CYCLE);
                    }
                }
            }
        }
        return found;
    }

    @Override
    public int getRefreshCost() {
        return 0;
    }

    @Override
    public void gatherComponents(Consumer<RitualComponent> components) {
        addParallelRunes(components, 1, 0, EnumRuneType.DEUS);
        addCornerRunes(components, 2, 0, EnumRuneType.WATER);
        addParallelRunes(components, 3, 0, EnumRuneType.FIRE);
        addCornerRunes(components, 3, 0, EnumRuneType.DEUS);
        addOffsetRunes(components, 1, 3, 0, EnumRuneType.EARTH);
        addCornerRunes(components, 3, 1, EnumRuneType.WATER);
        addCornerRunes(components, 3, 2, EnumRuneType.DEUS);
    }

    @Override
    public Ritual getNewCopy() {
        return new RitualCleansing();
    }
}
