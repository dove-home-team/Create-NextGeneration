package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import io.github.dovehome.create.next.generation.block.EntityDetectorBlock;
import io.github.dovehome.create.next.generation.block.EntityDetectorFilterSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Set;

public class EntityDetectorBlockEntity extends SmartBlockEntity {
    private FilteringBehaviour filtering;

    public EntityDetectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(filtering = new FilteringBehaviour(this, new EntityDetectorFilterSlot()).withCallback($ -> updateDetectionState()));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        updateDetectionState();
    }

    public void updateDetectionState() {
        if (level == null || level.isClientSide) {
            return;
        }

        BlockPos targetPos = worldPosition.relative(getBlockState().getValue(EntityDetectorBlock.FACING));
        AABB searchBox = new AABB(targetPos).inflate(0.01d);
        boolean shouldPower = false;

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, searchBox,
            livingEntity -> livingEntity.isAlive() && !livingEntity.isSpectator())) {
            if (matchesEntity(entity)) {
                shouldPower = true;
                break;
            }
        }

        if (getBlockState().getValue(EntityDetectorBlock.POWERED) != shouldPower) {
            level.setBlock(worldPosition, getBlockState().setValue(EntityDetectorBlock.POWERED, shouldPower), 3);
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }
    }

    private boolean matchesEntity(LivingEntity entity) {
        ItemStack filterItem = filtering.getFilter();
        if (filterItem.isEmpty()) {
            return true;
        }

        Set<net.minecraft.world.item.Item> potentialDrops = EntityDetectorLootTableHelper.getPotentialDrops(level, entity);
        for (net.minecraft.world.item.Item item : potentialDrops) {
            if (filtering.test(new ItemStack(item))) {
                return true;
            }
        }
        return false;
    }
}