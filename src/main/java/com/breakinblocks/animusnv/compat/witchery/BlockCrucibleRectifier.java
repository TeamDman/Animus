package com.breakinblocks.animusnv.compat.witchery;

import com.breakinblocks.animusnv.compat.WitcheryCompat;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.datacomponent.NVDataComponents;
import com.breakinblocks.neovitae.common.item.BloodOrbItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class BlockCrucibleRectifier extends Block implements EntityBlock {

    private static final String MESSAGE = "text.component.animusnv.rectifier.";

    public BlockCrucibleRectifier() {
        super(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_RED)
            .strength(3.0F, 6.0F)
            .sound(SoundType.METAL)
            .noOcclusion());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlockEntityCrucibleRectifier(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != WitcheryCompat.CRUCIBLE_RECTIFIER_BE.get()) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> ((BlockEntityCrucibleRectifier) blockEntity).tick();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BlockEntityCrucibleRectifier rectifier) {
            linkAltar(rectifier, placer instanceof Player player ? player : null);
        }
    }

    private static void linkAltar(BlockEntityCrucibleRectifier rectifier, @Nullable Player player) {
        BlockPos altar = rectifier.linkAltar();
        if (player == null) {
            return;
        }
        player.displayClientMessage(altar == null
            ? Component.translatable(MESSAGE + "no_altar").withStyle(ChatFormatting.YELLOW)
            : Component.translatable(MESSAGE + "linked", altar.getX(), altar.getY(), altar.getZ())
                .withStyle(ChatFormatting.GREEN), true);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(stack.getItem() instanceof BloodOrbItem)
                || !(level.getBlockEntity(pos) instanceof BlockEntityCrucibleRectifier rectifier)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (stack.getOrDefault(NVDataComponents.BINDING.get(), Binding.EMPTY).isEmpty()) {
            player.displayClientMessage(Component.translatable(MESSAGE + "orb_not_bound").withStyle(ChatFormatting.RED), true);
            return ItemInteractionResult.FAIL;
        }

        ItemStack previous = rectifier.getOrbStack();
        rectifier.setOrbStack(stack.split(1));
        giveOrb(player, previous);
        player.displayClientMessage(Component.translatable(MESSAGE + "orb_placed").withStyle(ChatFormatting.GREEN), true);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof BlockEntityCrucibleRectifier rectifier)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            linkAltar(rectifier, player);
            return InteractionResult.SUCCESS;
        }
        if (rectifier.getOrbStack().isEmpty()) {
            return InteractionResult.PASS;
        }

        ItemStack orb = rectifier.getOrbStack();
        rectifier.setOrbStack(ItemStack.EMPTY);
        giveOrb(player, orb);
        player.displayClientMessage(Component.translatable(MESSAGE + "orb_removed").withStyle(ChatFormatting.GOLD), true);
        return InteractionResult.SUCCESS;
    }

    private static void giveOrb(Player player, ItemStack orb) {
        if (!orb.isEmpty() && !player.getInventory().add(orb)) {
            player.drop(orb, false);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof BlockEntityCrucibleRectifier rectifier) {
            rectifier.dropOrb();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
