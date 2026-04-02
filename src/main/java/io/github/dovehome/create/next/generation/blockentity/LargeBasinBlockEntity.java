package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.logistics.funnel.FunnelBlock;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.InvManipulationBehaviour;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.item.SmartInventory;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.VecHelper;
import io.github.dovehome.create.next.generation.block.LargeBasinBlock;
import io.github.dovehome.create.next.generation.blockentity.behaviour.LargeBasinFluidBehaviour;
import io.github.dovehome.create.next.generation.mixin.RecipeWrapperAccessor;
import io.github.dovehome.create.next.generation.mixin.TankSegmentAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.*;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class LargeBasinBlockEntity extends BasinBlockEntity implements IHaveGoggleInformation, IMultiBlockEntityContainer {
    private static final int DEFAULT_BASIN_SLOTS = 9;

    public LargeBasinBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        refreshCapability();
    }

    private void onItemStackChanged() {

    }

    private void onFluidStackChanged(FluidStack fluidStack) {

    }

    protected BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int width = 1;
    private int recipeCheckCooldown = 20;

    private FilteringBehaviour filtering;
    private boolean filteringEnabled = false;

    @Override
    public BlockPos getController() {
        return isController() ? worldPosition : controller;
    }

    @SuppressWarnings("unchecked")
    public LargeBasinBlockEntity getControllerBE() {

        if (isController())
            return this;
        BlockEntity blockEntity = level.getBlockEntity(controller);
        if (blockEntity instanceof LargeBasinBlockEntity)
            return (LargeBasinBlockEntity) blockEntity;
        return null;
    }

    @Override
    public boolean isController() {
        return controller == null || worldPosition.getX() == controller.getX()
                && worldPosition.getY() == controller.getY() && worldPosition.getZ() == controller.getZ();
    }

    @Override
    public void setController(BlockPos pos) {

        if (level.isClientSide && !isVirtual())
            return;
        if (pos.equals(this.controller))
            return;
        this.controller = pos;

        refreshCapability();
        setChanged();
        sendData();
    }

    private <T> T getControllerProp(Function<LargeBasinBlockEntity, T> getter, Supplier<T> defaultSupplier) {
        if (isController())
            return getter.apply(this);
        LargeBasinBlockEntity controllerBE = getControllerBE();
        if (controllerBE == null)
            return defaultSupplier.get();
        return getter.apply(controllerBE);
    }

    private IFluidHandler createCombinedTankHandler(LargeBasinBlockEntity basin) {
        LazyOptional<? extends IFluidHandler> inputCap = basin.inputTank.getCapability();
        LazyOptional<? extends IFluidHandler> outputCap = basin.outputTank.getCapability();
        return new CombinedTankWrapper(outputCap.orElse(null), inputCap.orElse(null));
    }

    private void refreshCapability() {

        LazyOptional<IItemHandlerModifiable> oldItem = itemCapability;
        LazyOptional<IFluidHandler> oldFluid = fluidCapability;
        itemCapability = LazyOptional.of(() -> getControllerProp(be -> new CombinedInvWrapper(be.inputInventory, be.outputInventory), () -> new ItemStackHandler(0)));
        fluidCapability = LazyOptional.of(() -> getControllerProp(this::createCombinedTankHandler, () -> new FluidTank(0)));
        if (oldItem != null) {
            oldItem.invalidate();
        }
        if (oldFluid != null) {
            oldFluid.invalidate();
        }
    }

    private boolean canAccessItemCapability(Direction side) {
        if (side == null || level == null) {
            return true;
        }

        BlockState adjacentState = level.getBlockState(worldPosition.relative(side));
        Block adjacentBlock = adjacentState.getBlock();
        return adjacentBlock instanceof FunnelBlock || adjacentBlock instanceof HopperBlock;
    }

    private boolean canAccessFluidCapability(Direction side) {
        if (side == null || level == null) {
            return true;
        }

        return level.getBlockState(worldPosition.relative(side)).getBlock() instanceof FluidPipeBlock;
    }

    public int fillFromSpout(FluidStack fluidStack, boolean simulate) {
        LargeBasinBlockEntity controllerBE = getControllerBE();
        if (controllerBE == null || controllerBE.inputTank == null || fluidStack.isEmpty()) {
            return 0;
        }

        IFluidHandler handler = controllerBE.inputTank.getCapability().orElse(null);
        if (handler == null) {
            return 0;
        }

        FluidAction action = simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE;
        return handler.fill(fluidStack.copy(), action);
    }

    private int getInventorySizeForWidth(int width) {
        return switch (Math.max(1, width)) {
            case 1 -> DEFAULT_BASIN_SLOTS;
            case 2 -> 16;
            default -> 24;
        };
    }

    private List<ItemStack> copyInventoryContents(ItemStackHandler handler) {
        List<ItemStack> items = new ArrayList<>(handler.getSlots());
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            items.add(handler.getStackInSlot(slot).copy());
        }
        return items;
    }

    private void restoreInventoryContents(ItemStackHandler handler, List<ItemStack> stacks) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            handler.setStackInSlot(slot, ItemStack.EMPTY);
        }

        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }

            ItemStack remainder = ItemHandlerHelper.insertItemStacked(handler, stack.copy(), false);
            if (!remainder.isEmpty() && level != null && !level.isClientSide) {
                Block.popResource(level, worldPosition, remainder);
            }
        }
    }

    private void applyTankSize(SmartFluidTankBehaviour tank, int width) {
        ((LargeBasinFluidBehaviour) tank).resize(2 * Math.max(1, width), 1000 * Math.max(1, width));
    }

    private void applyInvSize(SmartInventory inv, int width) {
        IItemHandlerModifiable itemHandler = ((RecipeWrapperAccessor) inv).getInv();
        if (!(itemHandler instanceof ItemStackHandler stackHandler)) {
            return;
        }

        List<ItemStack> contents = copyInventoryContents(stackHandler);
        stackHandler.setSize(getInventorySizeForWidth(width));
        restoreInventoryContents(stackHandler, contents);
    }

    public void applyBasinSize(int width) {
        int effectiveWidth = Math.max(1, width);
        applyTankSize(inputTank, effectiveWidth);
        applyTankSize(outputTank, effectiveWidth);
        applyInvSize(inputInventory, effectiveWidth);
        applyInvSize(outputInventory, effectiveWidth);

    }

    private List<FluidStack> copyFluidContents(SmartFluidTankBehaviour tank) {
        List<FluidStack> fluids = new ArrayList<>();
        tank.forEach(segment -> {
            FluidStack fluid = ((TankSegmentAccessor) segment).getTank().getFluid().copy();
            if (!fluid.isEmpty()) {
                fluids.add(fluid);
            }
        });
        return fluids;
    }

    private void clearFluidContents(SmartFluidTankBehaviour tank) {
        tank.forEach(segment -> {
            FluidTank fluidTank = ((TankSegmentAccessor) segment).getTank();
            fluidTank.setFluid(FluidStack.EMPTY);
        });
    }

    private void restoreFluidContents(SmartFluidTankBehaviour tank, List<FluidStack> fluids, boolean allowInsertion) {
        if (allowInsertion) {
            tank.allowInsertion();
        }

        clearFluidContents(tank);
        IFluidHandler handler = tank.getCapability().orElse(null);
        if (handler != null) {
            for (FluidStack fluid : fluids) {
                if (fluid.isEmpty()) {
                    continue;
                }

                int filled = handler instanceof SmartFluidTankBehaviour.InternalFluidHandler internalHandler
                        ? internalHandler.forceFill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE)
                        : handler.fill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE);
                if (filled != fluid.getAmount()) {
                    break;
                }
            }
        }

        if (allowInsertion) {
            tank.forbidInsertion();
        }
    }

    private BasinSnapshot createSnapshot() {
        return new BasinSnapshot(
                copyInventoryContents((ItemStackHandler) ((RecipeWrapperAccessor) inputInventory).getInv()),
                copyInventoryContents((ItemStackHandler) ((RecipeWrapperAccessor) outputInventory).getInv()),
                copyFluidContents(inputTank),
                copyFluidContents(outputTank)
        );
    }

    private void restoreSnapshot(BasinSnapshot snapshot) {
        restoreInventoryContents((ItemStackHandler) ((RecipeWrapperAccessor) inputInventory).getInv(), snapshot.inputItems());

        outputInventory.allowInsertion();
        restoreInventoryContents((ItemStackHandler) ((RecipeWrapperAccessor) outputInventory).getInv(), snapshot.outputItems());
        outputInventory.forbidInsertion();

        restoreFluidContents(inputTank, snapshot.inputFluids(), false);
        restoreFluidContents(outputTank, snapshot.outputFluids(), true);

        notifyChangeOfContents();
    }

    private static int comparePositions(BlockPos first, BlockPos second) {
        if (first.getX() != second.getX()) {
            return Integer.compare(first.getX(), second.getX());
        }
        if (first.getZ() != second.getZ()) {
            return Integer.compare(first.getZ(), second.getZ());
        }
        return Integer.compare(first.getY(), second.getY());
    }

    private BlockPos getMultiOrigin() {
        LargeBasinBlockEntity controllerBE = getControllerBE();
        if (controllerBE == null || controllerBE.level == null || controllerBE.width <= 1) {
            return worldPosition;
        }

        if (!controllerBE.isController()) {
            return controllerBE.getMultiOrigin();
        }

        BlockPos origin = controllerBE.worldPosition;
        int radius = controllerBE.width - 1;
        for (int xOffset = -radius; xOffset <= radius; xOffset++) {
            for (int zOffset = -radius; zOffset <= radius; zOffset++) {
                BlockPos candidate = controllerBE.worldPosition.offset(xOffset, 0, zOffset);
                BlockEntity blockEntity = controllerBE.level.getBlockEntity(candidate);
                if (!(blockEntity instanceof LargeBasinBlockEntity basin)) {
                    continue;
                }
                if (!controllerBE.worldPosition.equals(basin.getController())) {
                    continue;
                }
                if (comparePositions(candidate, origin) < 0) {
                    origin = candidate;
                }
            }
        }

        return origin;
    }

    private LargeBasinBlock.Shape getShapeForOffsets(int xOffset, int zOffset) {
        if (width == 1) {
            return LargeBasinBlock.Shape.SINGLE;
        }

        if (width == 2) {
            return LargeBasinBlock.Shape.CORNER_1;
        }

        if (xOffset != 1 && zOffset != 1) {
            return LargeBasinBlock.Shape.CORNER_2;
        }

        if (xOffset == 1 && zOffset == 1) {
            return LargeBasinBlock.Shape.BOTTOM;
        }

        return LargeBasinBlock.Shape.SIDE;
    }

    private Direction getStructuralFacingForOffsets(int xOffset, int zOffset) {
        if (width == 2) {
            if (xOffset == 0 && zOffset == 0)
                return Direction.NORTH;
            if (xOffset == 1 && zOffset == 0)
                return Direction.EAST;
            if (xOffset == 0 && zOffset == 1)
                return Direction.WEST;
            if (xOffset == 1 && zOffset == 1)
                return Direction.SOUTH;
        }

        if (width == 3) {
            if (xOffset != 1 && zOffset != 1) {
                if (xOffset == 0 && zOffset == 0)
                    return Direction.NORTH;
                if (xOffset == 2 && zOffset == 0)
                    return Direction.EAST;
                if (xOffset == 0 && zOffset == 2)
                    return Direction.WEST;
                if (xOffset == 2 && zOffset == 2)
                    return Direction.SOUTH;
            } else if (xOffset == 1 && zOffset == 0) {
                return Direction.NORTH;
            } else if (xOffset == 2 && zOffset == 1) {
                return Direction.EAST;
            } else if (xOffset == 1 && zOffset == 2) {
                return Direction.SOUTH;
            } else if (xOffset == 0 && zOffset == 1) {
                return Direction.WEST;
            }
        }

        return Direction.DOWN;
    }

    private Direction getStructuralFacing(BlockPos pos) {
        if (!isController()) {
            LargeBasinBlockEntity controllerBE = getControllerBE();
            if (controllerBE == null) {
                return Direction.DOWN;
            }

            return controllerBE.getStructuralFacing(pos);
        }

        BlockPos origin = getMultiOrigin();
        int xOffset = pos.getX() - origin.getX();
        int zOffset = pos.getZ() - origin.getZ();
        return getStructuralFacingForOffsets(xOffset, zOffset);
    }

    private void updateControllerOutputState(boolean exporting, Direction facing) {
        if (!isController() || level == null) {
            return;
        }

        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof LargeBasinBlock)) {
            return;
        }

        if (!facing.getAxis().isHorizontal()) {
            facing = getStructuralFacing(worldPosition);
        }

        if (state.getValue(LargeBasinBlock.EXPORT) == exporting && state.getValue(LargeBasinBlock.FACING) == facing) {
            return;
        }

        level.setBlock(worldPosition, state.setValue(LargeBasinBlock.EXPORT, exporting)
            .setValue(LargeBasinBlock.FACING, facing), 22);
        setChanged();
        sendData();
    }

    private void validateControllerOutputState() {
        if (!isController() || level == null) {
            return;
        }

        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof LargeBasinBlock) || !state.getValue(LargeBasinBlock.EXPORT)) {
            return;
        }

        Direction facing = state.getValue(LargeBasinBlock.FACING);
        if (facing.getAxis().isHorizontal() && BasinBlock.canOutputTo(level, worldPosition, facing)) {
            return;
        }

        updateControllerOutputState(false, getStructuralFacing(worldPosition));
    }

    @Override
    public void onWrenched(Direction face) {
        LargeBasinBlockEntity controllerBE = getControllerBE();
        if (controllerBE == null) {
            return;
        }

        if (!controllerBE.isController()) {
            controllerBE.onWrenched(face);
            return;
        }

        if (!face.getAxis().isHorizontal()) {
            return;
        }

        BlockState state = controllerBE.getBlockState();
        if (!(state.getBlock() instanceof LargeBasinBlock)) {
            return;
        }

        Direction currentFacing = state.getValue(LargeBasinBlock.FACING);
        boolean exporting = state.getValue(LargeBasinBlock.EXPORT);
        if (exporting && currentFacing == face) {
            controllerBE.updateControllerOutputState(false, controllerBE.getStructuralFacing(controllerBE.worldPosition));
            return;
        }

        if (!BasinBlock.canOutputTo(controllerBE.level, controllerBE.worldPosition, face)) {
            return;
        }

        controllerBE.updateControllerOutputState(true, face);
    }

    public RemovedControllerData prepareControllerRemoval() {
        LargeBasinBlockEntity controllerBE = getControllerBE();
        if (controllerBE == null || !controllerBE.isController() || controllerBE.width <= 1 || controllerBE.level == null) {
            return null;
        }

        BlockPos origin = controllerBE.getMultiOrigin();
        BlockPos successor = null;
        for (int xOffset = 0; xOffset < controllerBE.width; xOffset++) {
            for (int zOffset = 0; zOffset < controllerBE.width; zOffset++) {
                BlockPos candidate = origin.offset(xOffset, 0, zOffset);
                if (candidate.equals(worldPosition)) {
                    continue;
                }
                if (!(controllerBE.level.getBlockEntity(candidate) instanceof LargeBasinBlockEntity basin)) {
                    continue;
                }
                if (!controllerBE.worldPosition.equals(basin.getController())) {
                    continue;
                }
                if (successor == null || comparePositions(candidate, successor) < 0) {
                    successor = candidate;
                }
            }
        }

        if (successor == null) {
            return null;
        }

        return new RemovedControllerData(successor, controllerBE.createSnapshot());
    }

    public static void restoreAfterControllerRemoval(Level level, RemovedControllerData data) {
        if (data == null || level.isClientSide) {
            return;
        }

        BlockEntity successorBE = level.getBlockEntity(data.successor());
        if (!(successorBE instanceof LargeBasinBlockEntity successor)) {
            return;
        }

        successor.updateConnectivity();
        LargeBasinBlockEntity newController = successor.getControllerBE();
        if (newController == null) {
            return;
        }

        newController.restoreSnapshot(data.snapshot());
        newController.setChanged();
        newController.sendData();

    }

    @Override
    public void removeController(boolean keepContents) {
        if (level.isClientSide)
            return;
        updateConnectivity = true;

        applyBasinSize(1);
        controller = null;
        width = 1;
//        boiler.clear();
//        onFluidStackChanged(tankInventory.getFluid());

        BlockState state = getBlockState();
        if (state.getBlock() instanceof LargeBasinBlock) {
            state = state.setValue(LargeBasinBlock.EXPORT, false);
            state = state.setValue(LargeBasinBlock.SHAPE, LargeBasinBlock.Shape.SINGLE);
            state = state.setValue(LargeBasinBlock.FACING, Direction.DOWN);
            getLevel().setBlock(worldPosition, state, 22);
        }

        refreshCapability();
        setChanged();
        sendData();
    }

    @Override
    public BlockPos getLastKnownPos() {
        return lastKnownPos;
    }

    @Override
    public void preventConnectivityUpdate() {
        updateConnectivity = false;
    }

    @Override
    public void notifyMultiUpdated() {
        formLargeBasin();
        applyBasinSize(width);
        refreshCapability();
        setChanged();


        if (width == 3 && !isController() && worldPosition.distManhattan(getController()) == 1) {
            this.filteringEnabled = true;
        } else {
            this.filteringEnabled = false;
        }
    }

    @Override
    public void lazyTick() {
        if (level == null) {
            return;
        }

        if (!level.isClientSide) {
            if (recipeCheckCooldown-- > 0) {
                return;
            }

            recipeCheckCooldown = 20;
            if (isEmpty()) {
                return;
            }

            notifyChangeOfContents();
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(worldPosition.above(2));
        if (!(blockEntity instanceof MechanicalMixerBlockEntity mixer)) {
            setAreFluidsMoving(false);
            return;
        }

        setAreFluidsMoving(mixer.running && mixer.runningTicks <= 20);
    }

    @Override
    public <T> LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap, Direction side) {
        if (!itemCapability.isPresent() || !fluidCapability.isPresent()) {
            refreshCapability();
        }
        if (isItemHandlerCap(cap)) {
            if (!canAccessItemCapability(side)) {
                return LazyOptional.empty();
            }
            return itemCapability.cast();
        }
        if (isFluidHandlerCap(cap)) {
            if (!canAccessFluidCapability(side)) {
                return LazyOptional.empty();
            }
            return fluidCapability.cast();
        }
        return super.getCapability(cap, side);
    }

    private void formLargeBasin() {
        if (!isController())
            return;

        BlockPos origin = getMultiOrigin();
        for (int xOffset = 0; xOffset < width; xOffset++) {
            for (int zOffset = 0; zOffset < width; zOffset++) {

                BlockPos pos = origin.offset(xOffset, 0, zOffset);
                BlockState blockState = level.getBlockState(pos);
                if (!(blockState.getBlock() instanceof LargeBasinBlock))
                    continue;

                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (!(blockEntity instanceof LargeBasinBlockEntity basin))
                    continue;
                if (!worldPosition.equals(basin.getController()))
                    continue;

                LargeBasinBlock.Shape shape = getShapeForOffsets(xOffset, zOffset);
                Direction structuralFacing = getStructuralFacingForOffsets(xOffset, zOffset);
                boolean exporting = pos.equals(worldPosition) && blockState.getValue(LargeBasinBlock.EXPORT);
                Direction facing = exporting ? blockState.getValue(LargeBasinBlock.FACING) : structuralFacing;
                BlockState updatedState = blockState.setValue(LargeBasinBlock.SHAPE, shape)
                    .setValue(LargeBasinBlock.FACING, facing)
                    .setValue(LargeBasinBlock.EXPORT, exporting);
                level.setBlock(pos, updatedState, 22);
//                    level.getChunkSource()
//                            .getLightEngine()
//                            .checkBlock(pos);
            }

        }
    }

    private void tryClearingLargeBasinSpoutputOverflow() {
        BlockState blockState = getBlockState();
        if (!(blockState.getBlock() instanceof LargeBasinBlock))
            return;

        Direction direction = blockState.getValue(LargeBasinBlock.FACING);
        BlockEntity be = level.getBlockEntity(worldPosition.below().relative(direction));

        FilteringBehaviour filter = null;
        InvManipulationBehaviour inserter = null;
        if (be != null) {
            filter = BlockEntityBehaviour.get(level, be.getBlockPos(), FilteringBehaviour.TYPE);
            inserter = BlockEntityBehaviour.get(level, be.getBlockPos(), InvManipulationBehaviour.TYPE);
        }

        if (filter != null && filter.isRecipeFilter())
            filter = null;

        IItemHandler targetInv = be == null ? null
            : be.getCapability(ForgeCapabilities.ITEM_HANDLER, direction.getOpposite())
                .orElse(inserter == null ? null : inserter.getInventory());

        IFluidHandler targetTank = be == null ? null
            : be.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite())
                .orElse(null);

        boolean update = false;

        for (Iterator<ItemStack> iterator = spoutputBuffer.iterator(); iterator.hasNext(); ) {
            ItemStack itemStack = iterator.next();

            if (direction == Direction.DOWN) {
                Block.popResource(level, worldPosition, itemStack);
                iterator.remove();
                update = true;
                continue;
            }

            if (targetInv == null)
                break;

            ItemStack remainder = ItemHandlerHelper.insertItemStacked(targetInv, itemStack, true);
            if (remainder.getCount() == itemStack.getCount())
                continue;
            if (filter != null && !filter.test(itemStack))
                continue;

            update = true;

            remainder = ItemHandlerHelper.insertItemStacked(targetInv, itemStack.copy(), false);
            if (remainder.isEmpty())
                iterator.remove();
            else
                itemStack.setCount(remainder.getCount());
        }

        for (Iterator<FluidStack> iterator = spoutputFluidBuffer.iterator(); iterator.hasNext(); ) {
            FluidStack fluidStack = iterator.next();

            if (direction == Direction.DOWN) {
                iterator.remove();
                update = true;
                continue;
            }

            if (targetTank == null)
                break;

            for (boolean simulate : Iterate.trueAndFalse) {
                FluidAction action = simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE;
                int fill = targetTank instanceof SmartFluidTankBehaviour.InternalFluidHandler internalHandler
                    ? internalHandler.forceFill(fluidStack.copy(), action)
                    : targetTank.fill(fluidStack.copy(), action);
                if (fill != fluidStack.getAmount())
                    break;
                if (simulate)
                    continue;

                update = true;
                iterator.remove();
            }
        }

        if (update) {
            notifyChangeOfContents();
            sendData();
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (isController())
            validateControllerOutputState();

        if ((!spoutputBuffer.isEmpty() || !spoutputFluidBuffer.isEmpty()) && !level.isClientSide)
            tryClearingLargeBasinSpoutputOverflow();

        if (lastKnownPos == null)
            lastKnownPos = getBlockPos();
        else if (!lastKnownPos.equals(worldPosition) && worldPosition != null) {
            removeController(true);
            lastKnownPos = worldPosition;
            return;
        }

        if (updateConnectivity)
            updateConnectivity();
    }

    public void updateConnectivity() {
        updateConnectivity = false;
        if (level.isClientSide)
            return;
        if (!isController())
            return;
        ConnectivityHandler.formMulti(this);
    }

    @Override
    public Direction.Axis getMainConnectionAxis() {
        return Direction.Axis.Y;
    }

    @Override
    public int getMaxLength(Direction.Axis longAxis, int width) {
        if (longAxis == Direction.Axis.Y)
            return 1;
        return 3;
    }

    @Override
    public int getMaxWidth() {
        return 3;
    }


    @Override
    public int getHeight() {
        return 1;
    }

    @Override
    public void setHeight(int height) {
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public void setWidth(int width) {
        this.width = width;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this));
        filtering = new FilteringBehaviour(this, new LargeBasinValueBox()).withCallback(newFilter -> this.notifyChangeOfContents())
                .onlyActiveWhen(() -> this.filteringEnabled)
                .forRecipes();
        behaviours.add(filtering);

        inputTank = new LargeBasinFluidBehaviour(SmartFluidTankBehaviour.INPUT, this, 2, 1000, true)
                .whenFluidUpdates(this::notifyChangeOfContents);
        outputTank = new LargeBasinFluidBehaviour(SmartFluidTankBehaviour.OUTPUT, this, 2, 1000, true)
                .whenFluidUpdates(this::notifyChangeOfContents)
                .forbidInsertion();
        behaviours.add(inputTank);
        behaviours.add(outputTank);

        fluidCapability = LazyOptional.of(() -> {
            LazyOptional<? extends IFluidHandler> inputCap = inputTank.getCapability();
            LazyOptional<? extends IFluidHandler> outputCap = outputTank.getCapability();
            return new CombinedTankWrapper(outputCap.orElse(null), inputCap.orElse(null));
        });
    }

    @Override
    public FilteringBehaviour getFilter() {
        return getControllerProp(be -> be.filtering, () -> null);
    }

    static class LargeBasinValueBox extends ValueBoxTransform.Sided {

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 12, 16.05);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return direction.getAxis()
                    .isHorizontal();
        }

    }

    @Override
    public void read(CompoundTag compound, boolean clientPacket) {
        super.read(compound, clientPacket);


        BlockPos controllerBefore = controller;
        int prevSize = width;


        updateConnectivity = compound.contains("Uninitialized");
        controller = null;
        lastKnownPos = null;
        width = 1;


        if (compound.contains("LastKnownPos"))
            lastKnownPos = NbtUtils.readBlockPos(compound.getCompound("LastKnownPos"));
        if (compound.contains("Controller"))
            controller = NbtUtils.readBlockPos(compound.getCompound("Controller"));


        if (isController()) {
            width = compound.getInt("Size");
        }


        if (!clientPacket)
            return;


        boolean changeOfController =
                controllerBefore == null ? controller != null : !controllerBefore.equals(controller);
        if (changeOfController || prevSize != width) {
            if (hasLevel())
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 16);
//            if (isController())
//                tankInventory.setCapacity(getCapacityMultiplier() * getTotalTankSize());
            invalidateRenderBoundingBox();
        }

    }

    @Override
    public void write(CompoundTag compound, boolean clientPacket) {
        if (updateConnectivity)
            compound.putBoolean("Uninitialized", true);
//        compound.put("Boiler", boiler.write());
        if (lastKnownPos != null)
            compound.put("LastKnownPos", NbtUtils.writeBlockPos(lastKnownPos));
        if (!isController())
            compound.put("Controller", NbtUtils.writeBlockPos(controller));
        if (isController()) {
//            compound.putBoolean("Window", window);
//            compound.put("TankContent", tankInventory.writeToNBT(new CompoundTag()));
            compound.putInt("Size", width);
//            compound.putInt("Height", height);
        }
//        compound.putInt("Luminosity", luminosity);
        super.write(compound, clientPacket);

        if (!clientPacket)
            return;
//        if (forceFluidLevelUpdate)
//            compound.putBoolean("ForceFluidLevel", true);
//        if (queuedSync)
//            compound.putBoolean("LazySync", true);
//        forceFluidLevelUpdate = false;
    }
    // override basins


    @Override
    public boolean isEmpty() {
        return getControllerProp(be -> {
            return be.inputInventory.isEmpty() && be.outputInventory.isEmpty() && be.inputTank.isEmpty() && be.outputTank.isEmpty();
        }, () -> true);
    }


    @Override
    public SmartInventory getInputInventory() {
        return getControllerProp(be -> be.inputInventory, () -> this.inputInventory);
    }

    @Override
    public SmartInventory getOutputInventory() {
        return getControllerProp(be -> be.outputInventory, () -> this.outputInventory);
    }

    private boolean canContinueProcessingController() {
        return super.canContinueProcessing();
    }

    @Override
    public boolean canContinueProcessing() {
        return getControllerProp(LargeBasinBlockEntity::canContinueProcessingController, () -> true);
    }

    @Override
    public boolean acceptOutputs(List<ItemStack> outputItems, List<FluidStack> outputFluids, boolean simulate) {
        if(!isController()) {
            LargeBasinBlockEntity controllerBE = getControllerBE();
            if (controllerBE == null)
                return false;
            return controllerBE.acceptOutputs(outputItems, outputFluids, simulate);
        }

        validateControllerOutputState();

        outputInventory.allowInsertion();
        outputTank.allowInsertion();
        boolean acceptOutputsInner = acceptOutputsInner(outputItems, outputFluids, simulate);
        outputInventory.forbidInsertion();
        outputTank.forbidInsertion();
        return acceptOutputsInner;
    }


    private boolean acceptOutputsInner(List<ItemStack> outputItems, List<FluidStack> outputFluids, boolean simulate) {
        BlockState blockState = getBlockState();
        if (!(blockState.getBlock() instanceof LargeBasinBlock))
            return false;

        Direction direction = blockState.getValue(LargeBasinBlock.FACING);
        boolean exporting = blockState.getValue(LargeBasinBlock.EXPORT) && direction.getAxis().isHorizontal();
        if (exporting) {

            BlockEntity be = level.getBlockEntity(worldPosition.below()
                    .relative(direction));

            InvManipulationBehaviour inserter =
                    be == null ? null : BlockEntityBehaviour.get(level, be.getBlockPos(), InvManipulationBehaviour.TYPE);
            IItemHandler targetInv = be == null ? null
                    : be.getCapability(ForgeCapabilities.ITEM_HANDLER, direction.getOpposite())
                    .orElse(inserter == null ? null : inserter.getInventory());
            IFluidHandler targetTank = be == null ? null
                    : be.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite())
                    .orElse(null);
            boolean externalTankNotPresent = targetTank == null;

            if (!outputItems.isEmpty() && targetInv == null)
                return false;
            if (!outputFluids.isEmpty() && externalTankNotPresent) {
                targetTank = outputTank.getCapability()
                        .orElse(null);
                if (targetTank == null)
                    return false;
                if (!acceptFluidOutputsIntoBasin(outputFluids, simulate, targetTank))
                    return false;
            }

            if (simulate)
                return true;
            for (ItemStack itemStack : outputItems)
                if (!itemStack.isEmpty())
                    spoutputBuffer.add(itemStack.copy());
            if (!externalTankNotPresent)
                for (FluidStack fluidStack : outputFluids)
                    spoutputFluidBuffer.add(fluidStack.copy());
            return true;
        }

        IItemHandler targetInv = outputInventory;
        IFluidHandler targetTank = outputTank.getCapability()
                .orElse(null);

        if (!acceptInternalItemOutputs(outputItems, simulate))
            return false;
        if (outputFluids.isEmpty())
            return true;
        if (targetTank == null)
            return false;
        if (!acceptFluidOutputsIntoBasin(outputFluids, simulate, targetTank))
            return false;

        return true;
    }


    private boolean acceptInternalItemOutputs(List<ItemStack> outputItems, boolean simulate) {
        if (outputItems.isEmpty()) {
            return true;
        }

        List<ItemStack> remainingItems = getItemInsertionRemainders(outputItems, inputInventory);
        if (remainingItems.isEmpty()) {
            return acceptItemOutputsIntoBasin(outputItems, simulate, inputInventory);
        }

        if (!acceptItemOutputsIntoBasin(remainingItems, true, outputInventory)) {
            return false;
        }

        if (simulate) {
            return true;
        }

        insertItemOutputsWithFallback(outputItems, inputInventory, outputInventory);
        return true;
    }

    private List<ItemStack> getItemInsertionRemainders(List<ItemStack> outputItems, IItemHandler targetInv) {
        List<ItemStack> remainders = new ArrayList<>();
        for (ItemStack itemStack : outputItems) {
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(targetInv, itemStack.copy(), true);
            if (!remainder.isEmpty()) {
                remainders.add(remainder);
            }
        }
        return remainders;
    }

    private void insertItemOutputsWithFallback(List<ItemStack> outputItems, IItemHandler primaryTarget,
                                               IItemHandler fallbackTarget) {
        for (ItemStack itemStack : outputItems) {
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(primaryTarget, itemStack.copy(), false);
            if (!remainder.isEmpty()) {
                ItemHandlerHelper.insertItemStacked(fallbackTarget, remainder, false);
            }
        }
    }



    private boolean acceptFluidOutputsIntoBasin(List<FluidStack> outputFluids, boolean simulate,
                                                IFluidHandler targetTank) {
        for (FluidStack fluidStack : outputFluids) {
            IFluidHandler.FluidAction action = simulate ? IFluidHandler.FluidAction.SIMULATE : IFluidHandler.FluidAction.EXECUTE;
            int fill = targetTank instanceof SmartFluidTankBehaviour.InternalFluidHandler
                    ? ((SmartFluidTankBehaviour.InternalFluidHandler) targetTank).forceFill(fluidStack.copy(), action)
                    : targetTank.fill(fluidStack.copy(), action);
            if (fill != fluidStack.getAmount())
                return false;
        }
        return true;
    }

    private boolean acceptItemOutputsIntoBasin(List<ItemStack> outputItems, boolean simulate, IItemHandler targetInv) {
        for (ItemStack itemStack : outputItems) {
            if (!ItemHandlerHelper.insertItemStacked(targetInv, itemStack.copy(), simulate)
                    .isEmpty())
                return false;
        }
        return true;
    }

    public record BasinSnapshot(List<ItemStack> inputItems, List<ItemStack> outputItems,
                                List<FluidStack> inputFluids, List<FluidStack> outputFluids) {
    }

    public record RemovedControllerData(BlockPos successor, BasinSnapshot snapshot) {
    }

}
