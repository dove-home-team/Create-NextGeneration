package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryWrapper;
import com.simibubi.create.foundation.fluid.CombinedTankWrapper;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import io.github.dovehome.create.next.generation.CNGBlockEntityTypes;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.block.LargeBasinBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static java.lang.Math.abs;

public class LargeBasinBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, IMultiBlockEntityContainer {
    public LargeBasinBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);

        inputInventory = new ItemStackHandler(9) {
            @Override
            protected void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
            }

            @Override
            protected int getStackLimit(int slot, @NotNull ItemStack stack) {
                return 16;
            }
        };

        outputInventory = new ItemStackHandler(9) {
            @Override
            protected void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                onItemStackChanged();
            }
        };

        inputTanks = new FluidTank[2];
        outputTanks = new FluidTank[2];

        for (int i = 0; i < 2; i++) {
            inputTanks[i] = new SmartFluidTank(1000, this::onFluidStackChanged);
            outputTanks[i] = new SmartFluidTank(1000, this::onFluidStackChanged);
        }

    }

    private void onItemStackChanged() {

    }

    private void onFluidStackChanged(FluidStack fluidStack) {

    }

    protected BlockPos controller;
    protected BlockPos lastKnownPos;
    protected boolean updateConnectivity;
    protected int width;

    protected ItemStackHandler inputInventory;
    protected ItemStackHandler outputInventory;
    protected FluidTank[] inputTanks;
    protected FluidTank[] outputTanks;

    protected IItemHandlerModifiable inputInventoryWrapper;
    protected IItemHandlerModifiable outputInventoryWrapper;

    protected IFluidHandler inputFluidHandler;
    protected IFluidHandler outputFluidHandler;

    private LazyOptional<IItemHandlerModifiable> itemCapability = LazyOptional.empty();
    private LazyOptional<IFluidHandler> fluidCapability = LazyOptional.empty();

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
        fluidCapability.invalidate();
        itemCapability.invalidate();
        setChanged();
        sendData();
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level.isClientSide)
            return;
        updateConnectivity = true;
//        if (!keepFluids)
//            applyFluidTankSize(1);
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

        fluidCapability.invalidate();
        itemCapability.invalidate();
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
        setChanged();
    }


    private void initCapability() {
        if (!itemCapability.isPresent()) {
            if (!isController()) {
                LargeBasinBlockEntity controllerBE = getControllerBE();
                if (controllerBE == null)
                    return;
                controllerBE.initCapability();
                itemCapability = controllerBE.itemCapability;
            }

            IItemHandlerModifiable[] inputInvs = new IItemHandlerModifiable[width * width];
            IItemHandlerModifiable[] outputInvs = new IItemHandlerModifiable[width * width];

            for (int xOffset = 0; xOffset < width; xOffset++) {
                for (int zOffset = 0; zOffset < width; zOffset++) {
                    BlockPos vaultPos = worldPosition.offset(xOffset, 0, zOffset);
                    LargeBasinBlockEntity basinAt = ConnectivityHandler.partAt(CNGBlockEntityTypes.LARGE_BASIN.get(), level, vaultPos);
                    inputInvs[xOffset * width + zOffset] = basinAt != null ? basinAt.inputInventory : new ItemStackHandler();
                    outputInvs[xOffset * width + zOffset] = basinAt != null ? basinAt.outputInventory : new ItemStackHandler();
                }
            }

            inputInventoryWrapper = new CombinedInvWrapper(inputInvs);
            outputInventoryWrapper = new CombinedInvWrapper(outputInvs);

            IItemHandlerModifiable itemHandler = new CombinedInvWrapper(inputInventoryWrapper, outputInventoryWrapper);
            itemCapability = LazyOptional.of(() -> itemHandler);
        }

        if (!fluidCapability.isPresent()) {
            if (!isController()) {
                LargeBasinBlockEntity controllerBE = getControllerBE();
                if (controllerBE == null)
                    return;
                controllerBE.initCapability();
                fluidCapability = controllerBE.fluidCapability;
            }

            FluidTank[] inputTanks = new FluidTank[width * width];
            FluidTank[] outputTanks = new FluidTank[width * width];

            for (int xOffset = 0; xOffset < width; xOffset++) {
                for (int zOffset = 0; zOffset < width; zOffset++) {
                    BlockPos vaultPos = worldPosition.offset(xOffset, 0, zOffset);
                    LargeBasinBlockEntity basinAt = ConnectivityHandler.partAt(CNGBlockEntityTypes.LARGE_BASIN.get(), level, vaultPos);
                    inputTanks[xOffset * width + zOffset] = basinAt != null ? basinAt.inputTanks[0] : new FluidTank(0);
                    outputTanks[xOffset * width + zOffset] = basinAt != null ? basinAt.outputTanks[0] : new FluidTank(0);
                }
            }

            inputFluidHandler = new CombinedTankWrapper(inputTanks);
            outputFluidHandler = new CombinedTankWrapper(outputTanks);

            IFluidHandler fluidHandler = new CombinedTankWrapper(inputTanks);
            fluidCapability = LazyOptional.of(() -> fluidHandler);
        }
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, Direction side) {
        if (isItemHandlerCap(cap)) {
            initCapability();
            return itemCapability.cast();
        }
        if (isFluidHandlerCap(cap)) {
            initCapability();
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

    }


    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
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
    protected void write(CompoundTag compound, boolean clientPacket) {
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
}
