package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.neovitae.common.blockentity.HellfireForgeBlockEntity;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.spiritus.ISpiritus;
import com.breakinblocks.neovitae.spiritus.ISpiritusGem;
import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import javax.annotation.Nullable;
import java.util.Comparator;

public class ForgeGathererJob extends BloodBoundJob<HellfireForgeBlockEntity> {

    public ForgeGathererJob(SpiritEntity entity) {
        super(entity, HellfireForgeBlockEntity.class);
    }

    @Override
    protected void work(ServerLevel level, @Nullable HellfireForgeBlockEntity forge) {
        if (forge == null) {
            entity.getNavigation().stop();
            return;
        }
        ItemStack carried = ItemUtil.getStack(entity.inventory, 0);
        if (!carried.isEmpty()) {
            if (approach(forge.getBlockPos())) {
                ItemStack left = deposit(forge, carried);
                entity.inventory.set(0, ItemResource.EMPTY, 0);
                if (!left.isEmpty()) {
                    entity.spawnAtLocation(level, left);
                }
            }
            return;
        }

        level.getEntitiesOfClass(ItemEntity.class, workArea(),
                drop -> drop.isAlive() && !drop.hasPickUpDelay() && accepts(forge, drop.getItem())).stream()
            .sorted(Comparator.comparingDouble(entity::distanceToSqr))
            .filter(this::canReach)
            .findFirst()
            .ifPresent(drop -> {
                if (approach(drop)) {
                    entity.inventory.set(0, ItemResource.of(drop.getItem()), drop.getItem().getCount());
                    drop.discard();
                    entity.playSound(SoundEvents.ITEM_PICKUP, 0.4F, 1.2F);
                }
            });
    }

    public static boolean accepts(HellfireForgeBlockEntity forge, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof ISpiritus essence) {
            SpiritusType type = essence.getType(stack);
            ItemStack gem = forge.inv.getStackInSlot(HellfireForgeBlockEntity.GEM_SLOT);
            return gem.getItem() instanceof ISpiritusGem holder
                && holder.fillSpiritus(type, gem, essence.getSpiritus(type, stack), false) > 0;
        }
        for (int slot = 0; slot < HellfireForgeBlockEntity.GEM_SLOT; slot++) {
            if (!forge.inv.getStackInSlot(slot).isEmpty() && insert(forge, slot, stack, true).getCount() < stack.getCount()) {
                return true;
            }
        }
        return false;
    }

    public static ItemStack deposit(HellfireForgeBlockEntity forge, ItemStack carried) {
        ItemStack stack = carried.copy();
        if (stack.getItem() instanceof ISpiritus essence) {
            ItemStack gem = forge.inv.getStackInSlot(HellfireForgeBlockEntity.GEM_SLOT).copy();
            if (!(gem.getItem() instanceof ISpiritusGem holder)) {
                return stack;
            }
            SpiritusType type = essence.getType(stack);
            double held = essence.getSpiritus(type, stack);
            double left = held - holder.fillSpiritus(type, gem, held, true);
            forge.inv.setStackInSlot(HellfireForgeBlockEntity.GEM_SLOT, gem);
            if (left <= 0) {
                return ItemStack.EMPTY;
            }
            essence.setSpiritus(type, stack, left);
            return stack;
        }
        for (int slot = 0; slot < HellfireForgeBlockEntity.GEM_SLOT && !stack.isEmpty(); slot++) {
            if (!forge.inv.getStackInSlot(slot).isEmpty()) {
                stack = insert(forge, slot, stack, false);
            }
        }
        return stack;
    }

    private static ItemStack insert(HellfireForgeBlockEntity forge, int slot, ItemStack stack, boolean simulate) {
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = forge.inv.insert(slot, ItemResource.of(stack), stack.getCount(), transaction);
            if (!simulate) {
                transaction.commit();
            }
            return stack.copyWithCount(stack.getCount() - inserted);
        }
    }
}
