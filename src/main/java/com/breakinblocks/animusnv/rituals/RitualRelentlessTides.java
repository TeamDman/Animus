package com.breakinblocks.animusnv.rituals;

import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.AnimusStartupConfig;
import com.breakinblocks.animusnv.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import com.breakinblocks.animusnv.util.AnimusRitualHelper;
import com.breakinblocks.animusnv.util.ChebyshevSearcher;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.ritual.AreaDescriptor;
import com.breakinblocks.neovitae.ritual.*;

import java.util.*;
import java.util.function.Consumer;

/**
 * Ritual of Relentless Tides (Floodgate)
 * Extracts fluids from a tank above the ritual stone and places them in the world below
 * Uses an optimized perimeter-based search algorithm for finding valid placement spots
 * Activation Cost: 5000 EV
 * Refresh Cost: Configurable (default: 50 EV per placement)
 * Refresh Time: 10 ticks (0.5 seconds)
 * Horizontal Radius: Configurable (default: 32 blocks)
 * Vertical Depth: Configurable (default: 128 blocks)
 */
public class RitualRelentlessTides extends Ritual {
    public static final String EFFECT_RANGE = "effect";
    public static final String TANK_RANGE = "tank";

    private final ChebyshevSearcher searcher = new ChebyshevSearcher();
    private final Map<BlockPos, Set<BlockPos>> filledPositionsCache = new HashMap<>();
    private static final int BUCKET_AMOUNT = 1000;

    public RitualRelentlessTides() {
        super(
            Constants.Rituals.RELENTLESS_TIDES,
            0,
            5000,
            "ritual." + Constants.Mod.MODID + "." + Constants.Rituals.RELENTLESS_TIDES
        );

        int hRadius = AnimusStartupConfig.ritualRanges.relentlessTidesRange.get();
        int vDepth = AnimusStartupConfig.ritualRanges.relentlessTidesDepth.get();
        int hSize = hRadius * 2 + 1;

        addBlockRange(EFFECT_RANGE, new AreaDescriptor.Rectangle(new BlockPos(-hRadius, -vDepth, -hRadius), hSize, vDepth, hSize));
        addBlockRange(TANK_RANGE, new AreaDescriptor.Rectangle(new BlockPos(0, 1, 0), 1, 1, 1));
        setMaximumVolumeAndDistanceOfRange(EFFECT_RANGE, RitualAreaDescriptors.maximumVolume(hRadius + 32, vDepth + 64), hRadius + 32, vDepth + 64);
        setMaximumVolumeAndDistanceOfRange(TANK_RANGE, 1, 5, 5);
    }

    @Override
    public void readFromNBT(CompoundTag tag) {
        super.readFromNBT(tag);
        if (getBlockRange(TANK_RANGE) instanceof AreaDescriptor.Rectangle range) {
            BlockPos tank = range.getMinimumOffset();
            range.modifyAreaByBlockPositions(tank, tank);
        }
    }

    @Override
    public void performRitual(IMasterRitualStone mrs) {
        Level level = mrs.getWorldObj();
        BlockPos masterPos = mrs.getMasterBlockPos();

        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) {
            return;
        }

        IAnima network = AnimusRitualHelper.getOwnerNetwork(mrs);
        if (network == null) {
            return;
        }

        AreaDescriptor tankRange = getBlockRange(TANK_RANGE);
        BlockPos tankPos = tankRange.getContainedPositions(masterPos).iterator().next();
        BlockEntity tankEntity = level.getBlockEntity(tankPos);

        if (tankEntity == null) {
            emitSmokeParticles(serverLevel, masterPos);
            return;
        }

        ResourceHandler<FluidResource> fluidHandler;
        try {
            fluidHandler = level.getCapability(Capabilities.Fluid.BLOCK, tankPos, Direction.DOWN);
            if (fluidHandler == null) {
                emitSmokeParticles(serverLevel, masterPos);
                return;
            }
        } catch (Exception e) {
            emitSmokeParticles(serverLevel, masterPos);
            return;
        }

        FluidResource extractedFluid;
        try (var transaction = Transaction.openRoot()) {
            var candidate = ResourceHandlerUtil.extractFirst(fluidHandler, resource -> true, BUCKET_AMOUNT, transaction);
            if (candidate == null || candidate.amount() < BUCKET_AMOUNT) {
                emitSmokeParticles(serverLevel, masterPos);
                return;
            }
            extractedFluid = candidate.resource();
        } catch (Exception e) {
            emitSmokeParticles(serverLevel, masterPos);
            return;
        }

        AreaDescriptor effectRange = getBlockRange(EFFECT_RANGE);
        AABB effectAABB = effectRange.getAABB(masterPos);
        Fluid fluidToPlace = extractedFluid.getFluid();
        BlockPos placementPos = findValidPlacementPosition(serverLevel, masterPos, effectAABB, fluidToPlace);

        if (placementPos == null) {
            emitSmokeParticles(serverLevel, masterPos);
            return;
        }

        int evCost = AnimusConfig.rituals.relentlessTidesEVPerPlacement.get();
        int currentEV = network.getCurrentEV();
        if (currentEV < evCost) {
            return;
        }

        try (var transaction = Transaction.openRoot()) {
            if (fluidHandler.extract(extractedFluid, BUCKET_AMOUNT, transaction) < BUCKET_AMOUNT) {
                return;
            }
            transaction.commit();
        } catch (Exception e) {
            return;
        }

        Fluid fluid = extractedFluid.getFluid();
        Block fluidBlock = fluid.defaultFluidState().createLegacyBlock().getBlock();

        if (fluidBlock instanceof LiquidBlock) {
            BlockState fluidState = fluidBlock.defaultBlockState();
            level.setBlockAndUpdate(placementPos, fluidState);

            Set<BlockPos> filledPositions = filledPositionsCache.computeIfAbsent(
                masterPos.immutable(),
                k -> new HashSet<>()
            );
            filledPositions.add(placementPos.immutable());

            network.syphon(AnimaTicket.create(evCost));
        }
    }

    private BlockPos findValidPlacementPosition(ServerLevel level, BlockPos masterPos, AABB area, Fluid fluidToPlace) {
        return searcher.search(
            masterPos,
            area,
            64,
            checkPos -> isValidPlacementSpot(level, checkPos, fluidToPlace, masterPos)
        );
    }

    private boolean isValidPlacementSpot(ServerLevel level, BlockPos pos, Fluid fluidToPlace, BlockPos masterPos) {
        Set<BlockPos> filledPositions = filledPositionsCache.get(masterPos);
        if (filledPositions != null && filledPositions.contains(pos)) {
            return false;
        }

        BlockState state = level.getBlockState(pos);
        FluidState fluidState = state.getFluidState();

        if (!fluidState.isEmpty() && fluidState.isSource() && fluidState.getType() == fluidToPlace) {
            return false;
        }

        return state.isAir() || state.canBeReplaced() || (!fluidState.isEmpty() && !fluidState.isSource());
    }

    private void emitSmokeParticles(ServerLevel level, BlockPos pos) {
        AnimusRitualHelper.emitSmokeParticles(level, pos);
    }

    @Override
    public void stopRitual(IMasterRitualStone mrs, BreakType breakType) {
        resetState(mrs.getMasterBlockPos());
        super.stopRitual(mrs, breakType);
    }

    @Override
    public void onUnload(IMasterRitualStone mrs) {
        resetState(mrs.getMasterBlockPos());
        super.onUnload(mrs);
    }

    private void resetState(BlockPos masterPos) {
        searcher.reset(masterPos);
        filledPositionsCache.remove(masterPos);
    }

    @Override
    public int getRefreshCost() {
        return 0;
    }

    @Override
    public int getRefreshTime() {
        return AnimusConfig.rituals.relentlessTidesRefreshTime.get();
    }

    @Override
    public void gatherComponents(Consumer<RitualComponent> components) {
        addRune(components, 0, 0, -2, EnumRuneType.WATER);
        addRune(components, 0, 0, 2, EnumRuneType.WATER);
        addRune(components, -2, 0, 0, EnumRuneType.WATER);
        addRune(components, 2, 0, 0, EnumRuneType.WATER);

        addRune(components, -2, 0, -2, EnumRuneType.AIR);
        addRune(components, -2, 0, 2, EnumRuneType.AIR);
        addRune(components, 2, 0, -2, EnumRuneType.AIR);
        addRune(components, 2, 0, 2, EnumRuneType.AIR);

        addRune(components, 0, 0, -3, EnumRuneType.WATER);
        addRune(components, 0, 0, 3, EnumRuneType.WATER);
        addRune(components, -3, 0, 0, EnumRuneType.WATER);
        addRune(components, 3, 0, 0, EnumRuneType.WATER);
    }

    @Override
    public Ritual getNewCopy() {
        return new RitualRelentlessTides();
    }

}
