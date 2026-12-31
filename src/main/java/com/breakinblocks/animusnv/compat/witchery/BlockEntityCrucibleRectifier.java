package com.breakinblocks.animusnv.compat.witchery;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.compat.WitcheryCompat;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.api.stream.StreamPresets;
import com.breakinblocks.neovitae.common.blockentity.AraVitaeTile;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.datacomponent.NVDataComponents;
import com.breakinblocks.neovitae.common.fluid.NVFluids;
import dev.sterner.witchery.content.block.crucible.BloodCrucibleBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

public class BlockEntityCrucibleRectifier extends BlockEntity {

    private static final int INTERVAL = 10;

    @Nullable
    private BlockPos altarPos;
    private ItemStack orbStack = ItemStack.EMPTY;

    public BlockEntityCrucibleRectifier(BlockPos pos, BlockState state) {
        super(WitcheryCompat.CRUCIBLE_RECTIFIER_BE.get(), pos, state);
    }

    public ItemStack getOrbStack() {
        return orbStack;
    }

    public void setOrbStack(ItemStack stack) {
        orbStack = stack;
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Nullable
    public BlockPos linkAltar() {
        int range = AnimusConfig.witchery.rectifierSearchRange.get();
        altarPos = BlockPos.findClosestMatch(worldPosition, range, range,
            pos -> level.getBlockEntity(pos) instanceof AraVitaeTile).map(BlockPos::immutable).orElse(null);
        setChanged();
        return altarPos;
    }

    @Nullable
    private AraVitaeTile getLinkedAltar() {
        if (altarPos == null || !level.isLoaded(altarPos)) {
            return null;
        }
        if (level.getBlockEntity(altarPos) instanceof AraVitaeTile altar) {
            return altar;
        }
        altarPos = null;
        setChanged();
        return null;
    }

    public void tick() {
        if (level != null && !level.isClientSide() && level.getGameTime() % INTERVAL == 0) {
            transfer();
        }
    }

    public void transfer() {
        BloodCrucibleBlockEntity crucible = WitcheryBridge.findAdjacentCrucible(level, worldPosition);
        if (crucible == null) {
            return;
        }

        AraVitaeTile altar = getLinkedAltar();
        float speed = altar == null ? 0 : altar.getSpeedBonus();
        int rate = Math.max(1, (int) (AnimusConfig.witchery.rectifierTransferRate.get() * (1 + speed)));

        if (!orbStack.isEmpty()) {
            fillCrucible(crucible, rate);
        } else if (altar != null) {
            fillAltar(crucible, altar, rate);
        }
    }

    private void fillCrucible(BloodCrucibleBlockEntity crucible, int rate) {
        int evPerBlood = AnimusConfig.witchery.rectifierEvPerBlood.get();
        Binding binding = orbStack.getOrDefault(NVDataComponents.BINDING.get(), Binding.EMPTY);
        if (evPerBlood <= 0 || binding.isEmpty()) {
            return;
        }

        IAnima anima = NeoVitaeAPI.getInstance().getAnima(binding.uuid());
        if (anima == null) {
            return;
        }

        int blood = Math.min(anima.getCurrentEV() / evPerBlood, Math.min(rate, WitcheryBridge.getCrucibleSpace(crucible)));
        if (blood > 0) {
            anima.syphon(AnimaTicket.create(blood * evPerBlood));
            crucible.addBlood(blood);
        }
    }

    private void fillAltar(BloodCrucibleBlockEntity crucible, AraVitaeTile altar, int rate) {
        double evPerBlood = AnimusConfig.witchery.rectifierBloodToEv.get();
        int blood = Math.min(rate, crucible.getBloodAmount());
        int offered = (int) Math.floor(blood * evPerBlood);
        if (offered <= 0) {
            return;
        }

        int ev;
        try (Transaction transaction = Transaction.openRoot()) {
            ev = altar.getFluidHandler().insert(FluidResource.of(NVFluids.ESSENTIA_VITAE_SOURCE.get()), offered, transaction);
            transaction.commit();
        }
        if (ev <= 0) {
            return;
        }
        crucible.removeBlood(Math.min(blood, (int) Math.ceil(ev / evPerBlood)));

        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 40 == 0) {
            StreamPresets.bloodTendril(worldPosition, altarPos)
                .build()
                .sendToNearby(serverLevel, worldPosition, 64);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !orbStack.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), orbStack);
            orbStack = ItemStack.EMPTY;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("Altar", BlockPos.CODEC, altarPos);
        output.store("Orb", ItemStack.OPTIONAL_CODEC, orbStack);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        altarPos = input.read("Altar", BlockPos.CODEC).orElse(null);
        orbStack = input.read("Orb", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
