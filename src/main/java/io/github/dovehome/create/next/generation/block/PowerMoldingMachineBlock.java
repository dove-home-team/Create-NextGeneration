package io.github.dovehome.create.next.generation.block;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import io.github.dovehome.create.next.generation.CNGBlockEntityTypes;
import io.github.dovehome.create.next.generation.blockentity.PowerMoldingMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class PowerMoldingMachineBlock extends MechanicalPressBlock {
    public PowerMoldingMachineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (heldItem.is(AllItems.WRENCH.asItem())) {
            return InteractionResult.PASS;
        }

        PowerMoldingMachineBlockEntity blockEntity = getBlockEntity(level, pos);
        if (blockEntity == null || blockEntity.isMoldingInProgress()) {
            return InteractionResult.PASS;
        }

        if (heldItem.isEmpty()) {
            if (!blockEntity.hasMold()) {
                return InteractionResult.PASS;
            }

            if (!level.isClientSide) {
                ItemStack extracted = blockEntity.removeMold();
                if (!extracted.isEmpty()) {
                    player.setItemInHand(hand, extracted);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!blockEntity.canInsertMold(heldItem)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            blockEntity.installMold(heldItem, !player.getAbilities().instabuild);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && state.getBlock() != newState.getBlock()) {
            PowerMoldingMachineBlockEntity blockEntity = getBlockEntity(level, pos);
            if (blockEntity != null && blockEntity.hasMold()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    blockEntity.removeMold());
            }
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<MechanicalPressBlockEntity> getBlockEntityClass() {
        return (Class<MechanicalPressBlockEntity>) (Class<?>) PowerMoldingMachineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PowerMoldingMachineBlockEntity> getBlockEntityType() {
        return CNGBlockEntityTypes.POWER_MOLDING_MACHINE.get();
    }

    private PowerMoldingMachineBlockEntity getBlockEntity(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof PowerMoldingMachineBlockEntity machine ? machine : null;
    }
}