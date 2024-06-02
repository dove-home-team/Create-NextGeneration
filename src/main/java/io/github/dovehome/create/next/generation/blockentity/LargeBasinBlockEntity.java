package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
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
import com.simibubi.create.foundation.utility.Couple;
import com.simibubi.create.foundation.utility.VecHelper;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.block.LargeBasinBlock;
import io.github.dovehome.create.next.generation.blockentity.behaviour.LargeBasinFluidBehaviour;
import io.github.dovehome.create.next.generation.mixin.RecipeWrapperAccessor;
import io.github.dovehome.create.next.generation.mixin.TankSegmentAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.*;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import static java.lang.Math.abs;

public class LargeBasinBlockEntity extends BasinBlockEntity implements IHaveGoggleInformation, IMultiBlockEntityContainer {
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
    protected int width;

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

        CreateNextGeneration.logger.info("setController: {}", pos);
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

    private void refreshCapability() {

        LazyOptional<IItemHandlerModifiable> oldItem = itemCapability;
        LazyOptional<IFluidHandler> oldFluid = fluidCapability;
        itemCapability = LazyOptional.of(() -> getControllerProp(be -> new CombinedInvWrapper(be.inputInventory, be.outputInventory), () -> new ItemStackHandler(0)));
        fluidCapability = LazyOptional.of(() -> getControllerProp(be -> {
            LazyOptional<? extends IFluidHandler> inputCap = inputTank.getCapability();
            LazyOptional<? extends IFluidHandler> outputCap = outputTank.getCapability();
            return new CombinedTankWrapper(inputCap.orElse(null), outputCap.orElse(null));
        }, () -> new FluidTank(0)));
        if (oldItem != null) {
            oldItem.invalidate();
        }
        if (oldFluid != null) {
            oldFluid.invalidate();
        }
    }

    private void applyTankSize(SmartFluidTankBehaviour tank, int size) {
        ((LargeBasinFluidBehaviour) tank).resize(2 * size, 1000 * size);
        tank.forEach(s -> {
            FluidTank fluidTank = ((TankSegmentAccessor) s).getTank();
            int overflow = fluidTank.getFluidAmount() - fluidTank.getCapacity();
            if (overflow > 0)
                fluidTank.drain(overflow, IFluidHandler.FluidAction.EXECUTE);
        });
    }

    private void applyInvSize(SmartInventory inv, int size) {
        IItemHandlerModifiable itemHandler = ((RecipeWrapperAccessor) inv).getInv();
        ((ItemStackHandler) itemHandler).setSize(size * 9);
    }

    public void applyBasinSize(int blocks) {
        applyTankSize(inputTank, blocks);
        applyTankSize(outputTank, blocks);
        applyInvSize(inputInventory, blocks);
        applyInvSize(outputInventory, blocks);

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
        BlockState state = this.getBlockState();
        formLargeBasin();
//        onFluidStackChanged(tankInventory.getFluid());
        applyBasinSize(width);
        setChanged();


        if (width == 3 && !isController() && worldPosition.distManhattan(getController()) == 1) {
            this.filteringEnabled = true;
        } else {
            this.filteringEnabled = false;
        }
    }

    @Override
    public void lazyTick() {


        BlockEntity blockEntity = level.getBlockEntity(worldPosition.above(2));
        if (!(blockEntity instanceof MechanicalMixerBlockEntity)) {
            setAreFluidsMoving(false);
            return;
        }

        MechanicalMixerBlockEntity mixer = (MechanicalMixerBlockEntity) blockEntity;
        setAreFluidsMoving(mixer.running && mixer.runningTicks <= 20);
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, Direction side) {
        if (!itemCapability.isPresent() || !fluidCapability.isPresent()) {
            refreshCapability();
        }
        if (isItemHandlerCap(cap)) {
            return itemCapability.cast();
        }
        if (isFluidHandlerCap(cap)) {
            return fluidCapability.cast();
        }
        return super.getCapability(cap, side);
    }

    private void formLargeBasin() {
        if (!isController())
            return;
        for (int xOffset = 0; xOffset < width; xOffset++) {
            for (int zOffset = 0; zOffset < width; zOffset++) {

                BlockPos pos = this.worldPosition.offset(xOffset, 0, zOffset);
                BlockState blockState = level.getBlockState(pos);
                if (!(blockState.getBlock() instanceof LargeBasinBlock))
                    continue;

                LargeBasinBlock.Shape shape = LargeBasinBlock.Shape.SINGLE;
                Direction facing = Direction.DOWN;
                // SIZE 1
                if (width == 1) {
                    shape = LargeBasinBlock.Shape.SINGLE;
                }
                // SIZE 2
                if (width == 2) {
                    shape = LargeBasinBlock.Shape.CORNER_1;
                    if (xOffset == 0 && zOffset == 0)
                        facing = Direction.NORTH;
                    if (xOffset == 1 && zOffset == 0)
                        facing = Direction.EAST;
                    if (xOffset == 0 && zOffset == 1)
                        facing = Direction.WEST;
                    if (xOffset == 1 && zOffset == 1)
                        facing = Direction.SOUTH;
                }
                // SIZE 3
                if (width == 3) {
                    // corners
                    if (xOffset != 1 && zOffset != 1) {
                        shape = LargeBasinBlock.Shape.CORNER_2;
                        if (xOffset == 0 && zOffset == 0)
                            facing = Direction.NORTH;
                        if (xOffset == 2 && zOffset == 0)
                            facing = Direction.EAST;
                        if (xOffset == 0 && zOffset == 2)
                            facing = Direction.WEST;
                        if (xOffset == 2 && zOffset == 2)
                            facing = Direction.SOUTH;
                    } else if (xOffset == 1 && zOffset == 1) {
                        shape = LargeBasinBlock.Shape.BOTTOM;
                    } else {
                        shape = LargeBasinBlock.Shape.SIDE;
                        if (xOffset == 1 && zOffset == 0)
                            facing = Direction.NORTH;
                        if (xOffset == 2 && zOffset == 1)
                            facing = Direction.EAST;
                        if (xOffset == 1 && zOffset == 2)
                            facing = Direction.SOUTH;
                        if (xOffset == 0 && zOffset == 1)
                            facing = Direction.WEST;
                    }
                }
                level.setBlock(pos, blockState.setValue(LargeBasinBlock.SHAPE, shape).setValue(LargeBasinBlock.FACING, facing), 22);
//                    level.getChunkSource()
//                            .getLightEngine()
//                            .checkBlock(pos);
            }

        }
    }

    @Override
    public void tick() {
        super.tick();
//        if (syncCooldown > 0) {
//            syncCooldown--;
//            if (syncCooldown == 0 && queuedSync)
//                sendData();
//        }

        if (lastKnownPos == null)
            lastKnownPos = getBlockPos();

//        else if (!lastKnownPos.equals(worldPosition) && worldPosition != null) {
//            onPositionChanged();
//            return;
//        }

        if (updateConnectivity)
            updateConnectivity();
//        if (fluidLevel != null)
//            fluidLevel.tickChaser();
//        if (isController())
//            boiler.tick(this);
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
    public boolean acceptOutputs(List<ItemStack> outputItems, List<FluidStack> outputFluids, boolean simulate) {
        if(!isController()) {
            LargeBasinBlockEntity controllerBE = getControllerBE();
            if (controllerBE == null)
                return false;
            return controllerBE.acceptOutputs(outputItems, outputFluids, simulate);
        }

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

        // TODO: auto export
//        Direction direction = blockState.getValue(BasinBlock.FACING);
//        if (direction != Direction.DOWN) {
//
//            BlockEntity be = level.getBlockEntity(worldPosition.below()
//                    .relative(direction));
//
//            InvManipulationBehaviour inserter =
//                    be == null ? null : BlockEntityBehaviour.get(level, be.getBlockPos(), InvManipulationBehaviour.TYPE);
//            IItemHandler targetInv = be == null ? null
//                    : be.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, direction.getOpposite())
//                    .orElse(inserter == null ? null : inserter.getInventory());
//            IFluidHandler targetTank = be == null ? null
//                    : be.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, direction.getOpposite())
//                    .orElse(null);
//            boolean externalTankNotPresent = targetTank == null;
//
//            if (!outputItems.isEmpty() && targetInv == null)
//                return false;
//            if (!outputFluids.isEmpty() && externalTankNotPresent) {
//                // Special case - fluid outputs but output only accepts items
//                targetTank = outputTank.getCapability()
//                        .orElse(null);
//                if (targetTank == null)
//                    return false;
//                if (!acceptFluidOutputsIntoBasin(outputFluids, simulate, targetTank))
//                    return false;
//            }
//
//            if (simulate)
//                return true;
//            for (ItemStack itemStack : outputItems) {
//                spoutputBuffer.add(itemStack.copy());
//            }
//            if (!externalTankNotPresent)
//                for (FluidStack fluidStack : outputFluids)
//                    spoutputFluidBuffer.add(fluidStack.copy());
//            return true;
//        }

        IItemHandler targetInv = outputInventory;
        IFluidHandler targetTank = outputTank.getCapability()
                .orElse(null);

        if (targetInv == null && !outputItems.isEmpty())
            return false;
        if (!acceptItemOutputsIntoBasin(outputItems, simulate, targetInv))
            return false;
        if (outputFluids.isEmpty())
            return true;
        if (targetTank == null)
            return false;
        if (!acceptFluidOutputsIntoBasin(outputFluids, simulate, targetTank))
            return false;

        return true;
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

}
