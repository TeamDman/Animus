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
        ItemStack carried = entity.inventory.getStackInSlot(0);
        if (!carried.isEmpty()) {
            if (approach(forge.getBlockPos())) {
                ItemStack left = deposit(forge, carried);
                entity.inventory.setStackInSlot(0, ItemStack.EMPTY);
                if (!left.isEmpty()) {
                    entity.spawnAtLocation(left);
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
                    entity.inventory.setStackInSlot(0, drop.getItem().copy());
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
            if (!forge.inv.getStackInSlot(slot).isEmpty()
                && forge.inv.insertItem(slot, stack, true).getCount() < stack.getCount()) {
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
                stack = forge.inv.insertItem(slot, stack, false);
            }
        }
        return stack;
    }
}
