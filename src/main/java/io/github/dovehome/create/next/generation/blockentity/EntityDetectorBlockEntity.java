package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import io.github.dovehome.create.next.generation.block.EntityDetectorBlock;
import io.github.dovehome.create.next.generation.block.EntityDetectorFilterSlot;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class EntityDetectorBlockEntity extends SmartBlockEntity {
    private FilteringBehaviour filtering;
    private int onWhenAbove;
    private int offWhenBelow;
    private int currentMatchingCount;
    private boolean redstoneState;
    private boolean inverted;
    private List<ResourceLocation> matchingEntityTypes;
    private boolean matchingEntityTypesDirty;

    public EntityDetectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        onWhenAbove = 1;
        offWhenBelow = 0;
        currentMatchingCount = 0;
        redstoneState = false;
        matchingEntityTypes = Collections.emptyList();
        matchingEntityTypesDirty = true;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(filtering = new FilteringBehaviour(this, new EntityDetectorFilterSlot()).withCallback($ -> {
            matchingEntityTypesDirty = true;
            updateDetectionState();
        }));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }

        if (matchingEntityTypesDirty) {
            refreshMatchingEntityTypes();
            matchingEntityTypesDirty = false;
            sendData();
        }

        updateDetectionState();
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        if (compound.contains("OnWhenAbove")) {
            onWhenAbove = Math.max(1, compound.getInt("OnWhenAbove"));
            offWhenBelow = Mth.clamp(compound.getInt("OffWhenBelow"), 0, onWhenAbove - 1);
        } else {
            int requiredEntityCount = Math.max(1, compound.getInt("RequiredEntityCount"));
            onWhenAbove = requiredEntityCount;
            offWhenBelow = Math.max(0, requiredEntityCount - 1);
        }

        currentMatchingCount = Math.max(0, compound.getInt("CurrentMatchingCount"));
        redstoneState = compound.getBoolean("DetectionState");
        inverted = compound.getBoolean("Inverted");

        List<ResourceLocation> restoredTypes = new ArrayList<>();
        ListTag matchingTypesTag = compound.getList("MatchingEntityTypes", Tag.TAG_STRING);
        for (int index = 0; index < matchingTypesTag.size(); index++) {
            ResourceLocation typeId = ResourceLocation.tryParse(matchingTypesTag.getString(index));
            if (typeId != null) {
                restoredTypes.add(typeId);
            }
        }
        matchingEntityTypes = List.copyOf(restoredTypes);
        matchingEntityTypesDirty = false;

        super.read(compound, clientPacket);
    }

    @Override
    public void write(CompoundTag compound, boolean clientPacket) {
        compound.putInt("OnWhenAbove", onWhenAbove);
        compound.putInt("OffWhenBelow", offWhenBelow);
        compound.putInt("CurrentMatchingCount", currentMatchingCount);
        compound.putBoolean("DetectionState", redstoneState);
        compound.putBoolean("Inverted", inverted);

        ListTag matchingTypesTag = new ListTag();
        for (ResourceLocation typeId : matchingEntityTypes) {
            matchingTypesTag.add(StringTag.valueOf(typeId.toString()));
        }
        compound.put("MatchingEntityTypes", matchingTypesTag);

        super.write(compound, clientPacket);
    }

    @Override
    public void writeSafe(CompoundTag compound) {
        compound.putInt("OnWhenAbove", onWhenAbove);
        compound.putInt("OffWhenBelow", offWhenBelow);
        compound.putBoolean("Inverted", inverted);
        super.writeSafe(compound);
    }

    public void updateDetectionState() {
        if (level == null || level.isClientSide) {
            return;
        }

        BlockPos targetPos = worldPosition.relative(getBlockState().getValue(EntityDetectorBlock.FACING));
        AABB searchBox = new AABB(targetPos).inflate(0.01d);
        int matchingCount = 0;
        int previousMatchingCount = currentMatchingCount;
        boolean previousDetectionState = redstoneState;

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, searchBox,
            livingEntity -> livingEntity.isAlive() && !livingEntity.isSpectator())) {
            if (matchesEntity(entity)) {
                matchingCount++;
            }
        }

        currentMatchingCount = matchingCount;
        if (redstoneState && currentMatchingCount <= offWhenBelow) {
            redstoneState = false;
        } else if (!redstoneState && currentMatchingCount >= onWhenAbove) {
            redstoneState = true;
        }

        boolean shouldPower = shouldBePowered();

        if (getBlockState().getValue(EntityDetectorBlock.POWERED) != shouldPower) {
            level.setBlock(worldPosition, getBlockState().setValue(EntityDetectorBlock.POWERED, shouldPower), 3);
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            for (Direction direction : Direction.values()) {
                if (direction == getBlockState().getValue(EntityDetectorBlock.FACING)) {
                    continue;
                }
                level.updateNeighborsAt(worldPosition.relative(direction), getBlockState().getBlock());
            }
        }

        if (previousMatchingCount != currentMatchingCount || previousDetectionState != redstoneState) {
            sendData();
            setChanged();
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

    private void refreshMatchingEntityTypes() {
        if (level == null || level.isClientSide) {
            return;
        }

        ItemStack filterItem = filtering.getFilter();
        if (filterItem.isEmpty()) {
            matchingEntityTypes = Collections.emptyList();
            return;
        }

        matchingEntityTypes = EntityDetectorLootTableHelper.getMatchingEntityTypes(level, this::matchesFilterItem);
    }

    private boolean matchesFilterItem(ItemStack stack) {
        return filtering != null && filtering.test(stack);
    }

    public void configure(int offWhenBelow, int onWhenAbove, boolean inverted) {
        this.onWhenAbove = Math.max(1, onWhenAbove);
        this.offWhenBelow = Mth.clamp(offWhenBelow, 0, this.onWhenAbove - 1);
        this.inverted = inverted;
        updateDetectionState();
        setChanged();
        sendData();
    }

    public int getUpperThreshold() {
        return onWhenAbove;
    }

    public int getLowerThreshold() {
        return offWhenBelow;
    }

    public int getCurrentMatchingCount() {
        return currentMatchingCount;
    }

    public boolean isInverted() {
        return inverted;
    }

    public boolean isPowered() {
        return getBlockState().getValue(EntityDetectorBlock.POWERED);
    }

    public boolean shouldBePowered() {
        return inverted != redstoneState;
    }

    public ItemStack getFilterItem() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    public List<ResourceLocation> getMatchingEntityTypes() {
        return matchingEntityTypes;
    }

    public List<String> getMatchingEntityTypeNames() {
        if (level == null) {
            return Collections.emptyList();
        }

        List<String> names = new ArrayList<>();
        for (ResourceLocation typeId : matchingEntityTypes) {
            EntityType<?> entityType = ForgeRegistries.ENTITY_TYPES.getValue(typeId);
            if (entityType != null) {
                names.add(entityType.getDescription().getString());
            }
        }
        return names;
    }
}