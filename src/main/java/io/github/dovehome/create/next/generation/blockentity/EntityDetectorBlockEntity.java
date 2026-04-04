package io.github.dovehome.create.next.generation.blockentity;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import io.github.dovehome.create.next.generation.block.EntityDetectorBlock;
import io.github.dovehome.create.next.generation.block.EntityDetectorFilterSlot;
import io.github.dovehome.create.next.generation.client.EntityDetectorRangeDisplay;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class EntityDetectorBlockEntity extends SmartBlockEntity {
    private static final int DEFAULT_RANGE = 1;
    private static final int MAX_RANGE = 16;
    private static final int DETECTION_HEIGHT = 2;

    private FilteringBehaviour filtering;
    private EntityDetectorRangeValueBehaviour range;
    private int onWhenAbove;
    private int offWhenBelow;
    private int currentMatchingCount;
    private int currentlySelectedRange;
    private boolean redstoneState;
    private boolean inverted;
    private List<ResourceLocation> matchingEntityTypes;
    private Set<ResourceLocation> matchingEntityTypeSet;
    private boolean matchingEntityTypesDirty;

    public EntityDetectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        onWhenAbove = 1;
        offWhenBelow = 0;
        currentMatchingCount = 0;
        currentlySelectedRange = DEFAULT_RANGE;
        redstoneState = false;
        matchingEntityTypes = Collections.emptyList();
        matchingEntityTypeSet = Collections.emptySet();
        matchingEntityTypesDirty = true;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(filtering = new FilteringBehaviour(this, new EntityDetectorFilterSlot()).withCallback($ -> {
            matchingEntityTypesDirty = true;
            if (level != null && !level.isClientSide) {
                refreshMatchingEntityTypes();
                matchingEntityTypesDirty = false;
                updateDetectionState();
                sendData();
            }
        }));

        range = new EntityDetectorRangeValueBehaviour(Component.translatable("gui.createnextgeneration.entity_detector.range_title"),
            this, new CenteredSideValueBoxTransform((blockState, direction) -> direction.getAxis().isHorizontal()
                && direction.getAxis() != blockState.getValue(EntityDetectorBlock.FACING).getAxis()));
        range.requiresWrench();
        range.between(DEFAULT_RANGE, MAX_RANGE);
        range.withCallback(this::onRangeChanged);
        range.withFormatter(value -> Integer.toString(value));
        range.initializeValue(DEFAULT_RANGE);
        currentlySelectedRange = DEFAULT_RANGE;
        behaviours.add(range);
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

        super.read(compound, clientPacket);

        if (range != null && range.getValue() < DEFAULT_RANGE) {
            range.initializeValue(DEFAULT_RANGE);
        }

        setMatchingEntityTypes(restoredTypes);
        matchingEntityTypesDirty = !clientPacket;
        currentlySelectedRange = getRange();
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

        AABB searchBox = getDetectionArea(false);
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

        ResourceLocation entityTypeId = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return entityTypeId != null && matchingEntityTypeSet.contains(entityTypeId);
    }

    private void refreshMatchingEntityTypes() {
        if (level == null || level.isClientSide) {
            return;
        }

        ItemStack filterItem = filtering.getFilter();
        if (filterItem.isEmpty()) {
            setMatchingEntityTypes(Collections.emptyList());
            return;
        }

        setMatchingEntityTypes(EntityDetectorLootTableHelper.getMatchingEntityTypes(level, this::matchesFilterItem));
    }

    private boolean matchesFilterItem(ItemStack stack) {
        return filtering != null && filtering.test(stack);
    }

    private void setMatchingEntityTypes(List<ResourceLocation> matchingEntityTypes) {
        this.matchingEntityTypes = List.copyOf(matchingEntityTypes);
        this.matchingEntityTypeSet = Set.copyOf(this.matchingEntityTypes);
    }

    private void onRangeChanged(int range) {
        currentlySelectedRange = range;
        if (level != null && !level.isClientSide) {
            updateDetectionState();
        }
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

    public int getRange() {
        return range == null ? DEFAULT_RANGE : range.getValue();
    }

    public void setRange(int range) {
        int clampedRange = Mth.clamp(range, DEFAULT_RANGE, MAX_RANGE);
        currentlySelectedRange = clampedRange;
        if (this.range != null) {
            this.range.setValue(clampedRange);
        }
    }

    public AABB getDetectionArea(boolean visualize) {
        int range = Mth.clamp(visualize ? currentlySelectedRange : getRange(), DEFAULT_RANGE, MAX_RANGE);
        Direction facing = getBlockState().getValue(EntityDetectorBlock.FACING);
        double centerX = worldPosition.getX() + 0.5d;
        double centerZ = worldPosition.getZ() + 0.5d;
        double forwardDepth = range;
        double lateralWidth = range % 2 == 0 ? range - 1.0d : range;
        double sideHalf = lateralWidth / 2.0d;
        double minX = worldPosition.getX();
        double minY = worldPosition.getY();
        double minZ = worldPosition.getZ();
        double maxX = minX + 1;
        double maxY = minY + DETECTION_HEIGHT;
        double maxZ = minZ + 1;

        switch (facing) {
            case NORTH -> {
                minX = centerX - sideHalf;
                maxX = centerX + sideHalf;
                minZ = worldPosition.getZ() - forwardDepth;
                maxZ = worldPosition.getZ();
            }
            case SOUTH -> {
                minX = centerX - sideHalf;
                maxX = centerX + sideHalf;
                minZ = worldPosition.getZ() + 1;
                maxZ = worldPosition.getZ() + 1 + forwardDepth;
            }
            case WEST -> {
                minX = worldPosition.getX() - forwardDepth;
                maxX = worldPosition.getX();
                minZ = centerZ - sideHalf;
                maxZ = centerZ + sideHalf;
            }
            case EAST -> {
                minX = worldPosition.getX() + 1;
                maxX = worldPosition.getX() + 1 + forwardDepth;
                minZ = centerZ - sideHalf;
                maxZ = centerZ + sideHalf;
            }
            default -> {
            }
        }

        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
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

    private class EntityDetectorRangeValueBehaviour extends ScrollValueBehaviour {
        private EntityDetectorRangeValueBehaviour(Component label, SmartBlockEntity blockEntity,
            CenteredSideValueBoxTransform slot) {
            super(label, blockEntity, slot);
        }

        @Override
        public ValueSettingsBoard createBoard(net.minecraft.world.entity.player.Player player,
            net.minecraft.world.phys.BlockHitResult hitResult) {
            return new ValueSettingsBoard(label, max - 1, 1,
                ImmutableList.of(Component.translatable("gui.createnextgeneration.entity_detector.range_size")),
                new ValueSettingsFormatter(valueSettings -> new ValueSettings(valueSettings.row(), valueSettings.value() + 1).format()));
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void newSettingHovered(ValueSettings valueSetting) {
            if (level == null || !level.isClientSide) {
                return;
            }

            currentlySelectedRange = valueSetting.value() + 1;
            EntityDetectorRangeDisplay.display(EntityDetectorBlockEntity.this);
        }

        @Override
        public void setValueSettings(net.minecraft.world.entity.player.Player player, ValueSettings valueSetting,
            boolean ctrlDown) {
            if (valueSetting.equals(getValueSettings())) {
                return;
            }

            setValue(valueSetting.value() + 1);
            playFeedbackSound(this);
        }

        @Override
        public ValueSettings getValueSettings() {
            ValueSettings valueSettings = super.getValueSettings();
            return new ValueSettings(valueSettings.row(), valueSettings.value() - 1);
        }

        private void initializeValue(int value) {
            this.value = Mth.clamp(value, DEFAULT_RANGE, max);
        }
    }
}