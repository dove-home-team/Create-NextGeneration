package io.github.dovehome.create.next.generation.blockies.tile;

import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.blockies.CNGBlocks;
import io.github.dovehome.create.next.generation.blockies.FluidVaultBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class FluidVaultGameTests {
    private static final BlockPos DEFAULT_ORIGIN = new BlockPos(1, 1, 1);

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 60)
    public static void formedVaultSharesCapacityAndStorage(GameTestHelper helper) {
        helper.setBlock(DEFAULT_ORIGIN,
            CNGBlocks.FLUID_VAULT.getDefaultState().setValue(FluidVaultBlock.HORIZONTAL_AXIS, Direction.Axis.X));
        helper.setBlock(DEFAULT_ORIGIN.east(),
            CNGBlocks.FLUID_VAULT.getDefaultState().setValue(FluidVaultBlock.HORIZONTAL_AXIS, Direction.Axis.X));

        helper.runAtTickTime(5, () -> {
            FluidVaultBlockEntity controller = requireController(helper, DEFAULT_ORIGIN);
            helper.assertTrue(controller.getTotalTankSize() == 2,
                "Expected two connected vault blocks to form a size-2 fluid vault");
            helper.assertTrue(controller.getTankInventory().getCapacity() == FluidVaultBlockEntity.CAPACITY_PER_BLOCK * 2,
                "Expected capacity to scale with the number of vault blocks");

            BlockEntity secondBlockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(DEFAULT_ORIGIN.east()));
            helper.assertTrue(secondBlockEntity instanceof FluidVaultBlockEntity,
                "Expected a fluid vault block entity at the second vault position");
            if (!(secondBlockEntity instanceof FluidVaultBlockEntity secondVault)) {
                return;
            }

            IFluidHandler handler = secondVault.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
            helper.assertTrue(handler != null, "Expected connected fluid vault blocks to expose a shared fluid handler");
            if (handler == null) {
                return;
            }

            int filled = handler.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
            helper.assertTrue(filled == 1000, "Expected the shared vault handler to accept 1000 mB water");
            helper.assertTrue(controller.getTankInventory().getFluidAmount() == 1000,
                "Expected filling any connected vault segment to update the controller tank");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 40)
    public static void allowedFluidsBecomeInfiniteAboveThreshold(GameTestHelper helper) {
        helper.setBlock(DEFAULT_ORIGIN,
            CNGBlocks.FLUID_VAULT.getDefaultState().setValue(FluidVaultBlock.HORIZONTAL_AXIS, Direction.Axis.X));

        helper.runAtTickTime(5, () -> {
            FluidVaultBlockEntity controller = requireController(helper, DEFAULT_ORIGIN);
            controller.applyFluidVaultSize(81);
            controller.getTankInventory().fill(new FluidStack(Fluids.WATER, 10000000), IFluidHandler.FluidAction.EXECUTE);

            IFluidHandler handler = controller.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
            helper.assertTrue(handler != null, "Expected the fluid vault controller to expose a fluid handler");
            if (handler == null) {
                return;
            }

            FluidStack firstDrain = handler.drain(1000, IFluidHandler.FluidAction.EXECUTE);
            FluidStack secondDrain = handler.drain(1000, IFluidHandler.FluidAction.EXECUTE);

            helper.assertTrue(firstDrain.getFluid().isSame(Fluids.WATER) && firstDrain.getAmount() == 1000,
                "Expected an infinite fluid vault to provide the requested water amount on first drain");
            helper.assertTrue(secondDrain.getFluid().isSame(Fluids.WATER) && secondDrain.getAmount() == 1000,
                "Expected an infinite fluid vault to keep providing water on repeated drains");
            helper.assertTrue(controller.getTankInventory().getFluidAmount() == 10000000,
                "Expected draining an infinite-configured fluid not to consume stored volume");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 40)
    public static void belowThresholdFluidsDrainNormally(GameTestHelper helper) {
        helper.setBlock(DEFAULT_ORIGIN,
            CNGBlocks.FLUID_VAULT.getDefaultState().setValue(FluidVaultBlock.HORIZONTAL_AXIS, Direction.Axis.X));

        helper.runAtTickTime(5, () -> {
            FluidVaultBlockEntity controller = requireController(helper, DEFAULT_ORIGIN);
            controller.applyFluidVaultSize(81);
            controller.getTankInventory().fill(new FluidStack(Fluids.WATER, 9999000), IFluidHandler.FluidAction.EXECUTE);

            IFluidHandler handler = controller.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
            helper.assertTrue(handler != null, "Expected the fluid vault controller to expose a fluid handler");
            if (handler == null) {
                return;
            }

            FluidStack drain = handler.drain(1000, IFluidHandler.FluidAction.EXECUTE);
            helper.assertTrue(drain.getFluid().isSame(Fluids.WATER) && drain.getAmount() == 1000,
                "Expected normal draining behavior below the infinite threshold");
            helper.assertTrue(controller.getTankInventory().getFluidAmount() == 9998000,
                "Expected below-threshold fluids to consume stored volume when drained");
            helper.succeed();
        });
    }

    private static FluidVaultBlockEntity requireController(GameTestHelper helper, BlockPos relativePos) {
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(relativePos));
        helper.assertTrue(blockEntity instanceof FluidVaultBlockEntity,
            "Expected a fluid vault block entity at " + relativePos);
        if (!(blockEntity instanceof FluidVaultBlockEntity vault)) {
            return null;
        }

        FluidVaultBlockEntity controller = vault.getControllerBE();
        helper.assertTrue(controller != null && controller.isController(), "Expected a formed fluid vault controller");
        return controller;
    }
}