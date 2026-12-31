package com.breakinblocks.animusnv.compat.witchery;

import dev.sterner.witchery.content.block.altar.AltarBlockEntity;
import dev.sterner.witchery.content.block.crucible.BloodCrucibleBlockEntity;
import dev.sterner.witchery.content.item.taglock.TaglockItem;
import dev.sterner.witchery.core.api.Curse;
import dev.sterner.witchery.feature.affliction.vampire.VampirePlayerAttachment;
import dev.sterner.witchery.feature.altar.ChunkedAltarPositionsAttachment;
import dev.sterner.witchery.feature.blood_pool.BloodPoolAttachment;
import dev.sterner.witchery.feature.blood_pool.BloodPoolHandler;
import dev.sterner.witchery.feature.curse.CurseHandler;
import dev.sterner.witchery.feature.curse.CursePlayerAttachment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.function.Predicate;

public final class WitcheryBridge {

    private static final int CRUCIBLE_CAPACITY = 4800;

    private WitcheryBridge() {}

    public static boolean isVampire(Player player) {
        return VampirePlayerAttachment.getData(player).isVampire();
    }

    public static int getBlood(Player player) {
        return BloodPoolAttachment.getData(player).getBloodPool();
    }

    public static int getMissingBlood(Player player) {
        BloodPoolAttachment.Data data = BloodPoolAttachment.getData(player);
        return Math.max(0, data.getMaxBlood() - data.getBloodPool());
    }

    public static void addBlood(Player player, int amount) {
        BloodPoolHandler.increaseBlood(player, amount);
    }

    public static void takeBlood(Player player, int amount) {
        BloodPoolHandler.decreaseBlood(player, amount);
    }

    @Nullable
    public static BloodCrucibleBlockEntity findAdjacentCrucible(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockEntity(pos.relative(direction)) instanceof BloodCrucibleBlockEntity crucible) {
                return crucible;
            }
        }
        return null;
    }

    public static int getCrucibleSpace(BloodCrucibleBlockEntity crucible) {
        return Math.max(0, CRUCIBLE_CAPACITY - crucible.getBloodAmount());
    }

    @Nullable
    public static AltarBlockEntity findAltar(ServerLevel level, BlockPos center, AABB area, Predicate<AltarBlockEntity> filter) {
        int radius = (int) Math.ceil(Math.sqrt(Math.max(
            center.distToCenterSqr(area.minX, area.minY, area.minZ),
            center.distToCenterSqr(area.maxX, area.maxY, area.maxZ)))) + 1;
        return ChunkedAltarPositionsAttachment.findNearbyAltars(level, center, radius).stream()
            .filter(pos -> area.contains(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) && level.isLoaded(pos))
            .sorted(Comparator.comparingDouble(pos -> pos.distSqr(center)))
            .map(level::getBlockEntity)
            .filter(AltarBlockEntity.class::isInstance)
            .map(AltarBlockEntity.class::cast)
            .filter(filter)
            .findFirst()
            .orElse(null);
    }

    public static void changeAltarPower(AltarBlockEntity altar, int change) {
        altar.setCurrentPower(Math.clamp((long) altar.getCurrentPower() + change, 0, Math.max(altar.getMaxPower(), altar.getCurrentPower())));
        altar.setChanged();
    }

    public static boolean isCursed(Player player) {
        return !CursePlayerAttachment.getData(player).getPlayerCurseList().isEmpty();
    }

    public static boolean hasCurse(Player player, Curse curse) {
        return CurseHandler.INSTANCE.hasCurse(player, curse);
    }

    public static int removeAllCurses(Player player) {
        return CurseHandler.INSTANCE.removeAllCurses(player);
    }

    @Nullable
    public static ItemStack findTaglock(Player player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof TaglockItem
                    && TaglockItem.Companion.isFilled(stack)
                    && !TaglockItem.Companion.isExpired(stack)) {
                return stack;
            }
        }
        return null;
    }

    @Nullable
    public static LivingEntity getTaglockTarget(ItemStack taglock, Level level) {
        LivingEntity target = TaglockItem.Companion.getPlayer(taglock, level);
        return target != null ? target : TaglockItem.Companion.getLiving(taglock, level);
    }
}
