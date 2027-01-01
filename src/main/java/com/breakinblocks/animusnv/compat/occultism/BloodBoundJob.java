package com.breakinblocks.animusnv.compat.occultism;

import com.klikli_dev.occultism.common.entity.job.SpiritJob;
import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Comparator;

public abstract class BloodBoundJob<T extends BlockEntity> extends SpiritJob {

    private static final int WORK_INTERVAL = 10;
    private static final int SEARCH_INTERVAL = 100;
    private static final double REACH = 2.5;
    private static final double SPEED = 1.1;

    private final Class<T> workplaceType;
    @Nullable
    private BlockPos foundWorkplace;
    private long nextSearch;

    protected BloodBoundJob(SpiritEntity entity, Class<T> workplaceType) {
        super(entity);
        this.workplaceType = workplaceType;
    }

    protected abstract void work(ServerLevel level, @Nullable T workplace);

    @Override
    protected void onInit() {
    }

    @Override
    public void cleanup() {
        entity.getNavigation().stop();
    }

    @Override
    public void onChangeWorkArea() {
        foundWorkplace = null;
        nextSearch = 0;
    }

    @Override
    public void update() {
        if (entity.level() instanceof ServerLevel level && entity.isAlive() && entity.tickCount % WORK_INTERVAL == 0) {
            work(level, findWorkplace(level));
        }
    }

    protected AABB workArea() {
        double radius = entity.getWorkAreaSize().getValue() / 2.0;
        return new AABB(entity.getWorkAreaCenter()).inflate(radius, radius / 2, radius);
    }

    @Nullable
    public T findWorkplace(ServerLevel level) {
        T chosen = entity.getDepositPosition().map(pos -> workplaceAt(level, pos)).orElse(null);
        if (chosen != null) {
            return chosen;
        }
        T known = foundWorkplace == null ? null : workplaceAt(level, foundWorkplace);
        if (known != null) {
            return known;
        }
        foundWorkplace = null;
        if (level.getGameTime() < nextSearch) {
            return null;
        }
        nextSearch = level.getGameTime() + SEARCH_INTERVAL;
        T nearest = PentacleHelper.findBlockEntities(level, workArea(), workplaceType).stream()
            .min(Comparator.comparingDouble(found -> found.getBlockPos().distSqr(entity.blockPosition()))).orElse(null);
        if (nearest != null) {
            foundWorkplace = nearest.getBlockPos();
        }
        return nearest;
    }

    @Nullable
    private T workplaceAt(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return null;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return workplaceType.isInstance(blockEntity) ? workplaceType.cast(blockEntity) : null;
    }

    protected boolean approach(Entity target) {
        return approach(target.position(), REACH + target.getBbWidth() / 2);
    }

    protected boolean approach(BlockPos target) {
        return approach(target.getCenter(), REACH);
    }

    private boolean approach(Vec3 target, double reach) {
        if (entity.distanceToSqr(target) <= reach * reach) {
            entity.getNavigation().stop();
            return true;
        }
        entity.getNavigation().moveTo(target.x, target.y, target.z, SPEED);
        return false;
    }

    protected boolean canReach(Entity target) {
        return entity.distanceTo(target) <= REACH || entity.getNavigation().createPath(target, 1) != null;
    }
}
