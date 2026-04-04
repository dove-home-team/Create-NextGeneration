package io.github.dovehome.create.next.generation.blockies.tile;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import io.github.dovehome.create.next.generation.blockies.FluidVaultBlock;
import io.github.dovehome.create.next.generation.config.CreateNextGenerationConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidTank;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import javax.annotation.Nullable;

import java.util.List;

public class FluidVaultBlockEntity extends SmartBlockEntity implements IMultiBlockEntityContainer.Fluid {
    public static final int CAPACITY_PER_BLOCK = 128000;

    protected LazyOptional<IFluidHandler> fluidCapability;
    protected SmartFluidTank tankInventory;
    protected BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int radius;
    protected int length;

    public FluidVaultBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tankInventory = createInventory();
        fluidCapability = LazyOptional.empty();
        radius = 1;
        length = 1;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> list) {

    }

    public SmartFluidTank createInventory() {
        return new SmartFluidTank(CAPACITY_PER_BLOCK, this::onFluidStackChanged);
    }

    public void updateConnectivity() {
        updateConnectivity = false;
        if (level.isClientSide()) {
            return;
        }
        if (!isController()) {
            return;
        }

        ConnectivityHandler.formMulti(this);
    }

    @Override
    public void tick() {
        super.tick();

        if (lastKnownPos == null) {
            lastKnownPos = getBlockPos();
        } else if (!lastKnownPos.equals(worldPosition) && worldPosition != null) {
            onPositionChanged();
            return;
        }

        if (updateConnectivity) {
            updateConnectivity();
        }

        if (!level.isClientSide()) {
            syncVisualState();
        }
    }

    private void onPositionChanged() {
        removeController(true);
        lastKnownPos = worldPosition;
    }

    protected void onFluidStackChanged(FluidStack fluidStack) {
        if (!hasLevel()) {
            return;
        }

        setChanged();
        if (!level.isClientSide()) {
            sendData();
        }
    }

    @Override
    public BlockPos getController() {
        return isController() ? worldPosition : controller;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends BlockEntity & IMultiBlockEntityContainer> T getControllerBE() {
        if (isController() || !hasLevel()) {
            return (T) this;
        }

        BlockEntity blockEntity = level.getBlockEntity(controller);
        if (blockEntity instanceof FluidVaultBlockEntity vault) {
            return (T) vault;
        }

        return null;
    }

    @Override
    public boolean isController() {
        return controller == null || worldPosition.getX() == controller.getX()
            && worldPosition.getY() == controller.getY() && worldPosition.getZ() == controller.getZ();
    }

    @Override
    public void setController(BlockPos blockPos) {
        if (level.isClientSide() && !isVirtual()) {
            return;
        }
        if (blockPos.equals(controller)) {
            return;
        }

        controller = blockPos;
        fluidCapability.invalidate();
        setChanged();
        sendData();
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level.isClientSide()) {
            return;
        }

        updateConnectivity = true;
        if (!keepContents) {
            applyFluidVaultSize(1);
        }
        controller = null;
        radius = 1;
        length = 1;

        BlockState state = getBlockState();
        if (FluidVaultBlock.isVault(state) && state.getValue(FluidVaultBlock.LARGE)) {
            level.setBlock(worldPosition, state.setValue(FluidVaultBlock.LARGE, false), 22);
        }

        fluidCapability.invalidate();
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
        syncVisualState();

        fluidCapability.invalidate();
        setChanged();
    }

    private void syncVisualState() {
        BlockState state = getBlockState();
        FluidVaultBlockEntity controllerBE = getControllerBE();
        boolean large = controllerBE != null && controllerBE.getWidth() > 2;
        if (FluidVaultBlock.isVault(state) && state.getValue(FluidVaultBlock.LARGE) != large) {
            level.setBlock(getBlockPos(), state.setValue(FluidVaultBlock.LARGE, large), 6);
        }
    }

    @Override
    public Direction.Axis getMainConnectionAxis() {
        return getMainAxisOf(this);
    }

    @Override
    public int getMaxLength(Direction.Axis axis, int i) {
        if (axis == Direction.Axis.Y) {
            return getMaxWidth();
        }

        return getMaxLengthForWidth(i);
    }

    @Override
    public int getMaxWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return length;
    }

    @Override
    public void setHeight(int i) {
        length = i;
    }

    @Override
    public int getWidth() {
        return radius;
    }

    @Override
    public void setWidth(int i) {
        radius = i;
    }

    @Override
    public boolean hasTank() {
        return true;
    }

    @Override
    public int getTankSize(int tank) {
        return CAPACITY_PER_BLOCK;
    }

    @Override
    public void setTankSize(int tank, int blocks) {
        applyFluidVaultSize(blocks);
    }

    @Nullable
    @Override
    public IFluidTank getTank(int tank) {
        FluidVaultBlockEntity controllerBE = getControllerBE();
        return tank == 0 && controllerBE != null ? controllerBE.tankInventory : null;
    }

    @Override
    public FluidStack getFluid(int tank) {
        IFluidTank fluidTank = getTank(tank);
        return fluidTank == null ? FluidStack.EMPTY : fluidTank.getFluid();
    }

    public void applyFluidVaultSize(int blocks) {
        tankInventory.setCapacity(blocks * CAPACITY_PER_BLOCK);
        int overflow = tankInventory.getFluidAmount() - tankInventory.getCapacity();
        if (overflow > 0) {
            tankInventory.drain(overflow, FluidAction.EXECUTE);
        }
    }

    public SmartFluidTank getTankInventory() {
        return tankInventory;
    }

    public int getTotalTankSize() {
        return radius * radius * length;
    }

    public boolean canProvideInfiniteFluid() {
        FluidStack storedFluid = tankInventory.getFluid();
        return !storedFluid.isEmpty()
            && storedFluid.getAmount() >= CreateNextGenerationConfig.fluidVaultInfiniteThreshold()
            && CreateNextGenerationConfig.isFluidVaultInfiniteFluid(storedFluid.getFluid());
    }

    public static int getMinLengthForWidth(int width) {
        return 1;
    }

    public static int getMaxLengthForWidth(int width) {
        return width * 3;
    }

    public static boolean isLengthValidForWidth(int width, int length) {
        return length >= getMinLengthForWidth(width) && length <= getMaxLengthForWidth(width);
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        super.read(compound, clientPacket);

        BlockPos controllerBefore = controller;
        int prevSize = radius;
        int prevLength = length;

        updateConnectivity = compound.contains("Uninitialized");
        controller = null;
        lastKnownPos = null;

        if (compound.contains("LastKnownPos")) {
            lastKnownPos = NbtUtils.readBlockPos(compound.getCompound("LastKnownPos"));
        }
        if (compound.contains("Controller")) {
            controller = NbtUtils.readBlockPos(compound.getCompound("Controller"));
        }

        if (isController()) {
            radius = compound.getInt("Size");
            length = compound.getInt("Length");
            applyFluidVaultSize(getTotalTankSize());
            tankInventory.readFromNBT(compound.getCompound("TankContent"));
            if (tankInventory.getSpace() < 0) {
                tankInventory.drain(-tankInventory.getSpace(), FluidAction.EXECUTE);
            }
        }

        if (clientPacket && hasLevel()) {
            boolean changeOfController = controllerBefore == null ? controller != null : !controllerBefore.equals(controller);
            if (changeOfController || prevSize != radius || prevLength != length) {
                level.setBlocksDirty(getBlockPos(), Blocks.AIR.defaultBlockState(), getBlockState());
            }
        }
    }

    @Override
    protected void write(CompoundTag compound, boolean clientPacket) {
        if (updateConnectivity) {
            compound.putBoolean("Uninitialized", true);
        }
        if (lastKnownPos != null) {
            compound.put("LastKnownPos", NbtUtils.writeBlockPos(lastKnownPos));
        }
        if (!isController()) {
            compound.put("Controller", NbtUtils.writeBlockPos(controller));
        }
        if (isController()) {
            compound.putInt("Size", radius);
            compound.putInt("Length", length);
            compound.put("TankContent", tankInventory.writeToNBT(new CompoundTag()));
        }

        super.write(compound, clientPacket);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            initCapability();
            return fluidCapability.cast();
        }

        return super.getCapability(capability, side);
    }

    private void initCapability() {
        if (fluidCapability.isPresent()) {
            return;
        }
        if (!isController()) {
            FluidVaultBlockEntity controllerBE = getControllerBE();
            if (controllerBE == null) {
                return;
            }

            controllerBE.initCapability();
            fluidCapability = controllerBE.fluidCapability;
            return;
        }

        fluidCapability = LazyOptional.of(() -> new VaultFluidHandler(this));
    }

    @Override
    public void invalidate() {
        super.invalidate();
        fluidCapability.invalidate();
    }

    private static class VaultFluidHandler implements IFluidHandler {
        private final FluidVaultBlockEntity controller;

        private VaultFluidHandler(FluidVaultBlockEntity controller) {
            this.controller = controller;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? controller.tankInventory.getFluid().copy() : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? controller.tankInventory.getCapacity() : 0;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return controller.tankInventory.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return FluidStack.EMPTY;
            }

            FluidStack storedFluid = controller.tankInventory.getFluid();
            if (storedFluid.isEmpty()) {
                return FluidStack.EMPTY;
            }

            if (controller.canProvideInfiniteFluid() && storedFluid.isFluidEqual(resource)) {
                FluidStack drained = resource.copy();
                drained.setAmount(resource.getAmount());
                return drained;
            }

            return controller.tankInventory.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0) {
                return FluidStack.EMPTY;
            }

            FluidStack storedFluid = controller.tankInventory.getFluid();
            if (storedFluid.isEmpty()) {
                return FluidStack.EMPTY;
            }

            if (controller.canProvideInfiniteFluid()) {
                FluidStack drained = storedFluid.copy();
                drained.setAmount(maxDrain);
                return drained;
            }

            return controller.tankInventory.drain(maxDrain, action);
        }
    }
}
