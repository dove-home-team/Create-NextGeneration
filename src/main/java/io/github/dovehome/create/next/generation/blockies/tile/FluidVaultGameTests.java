package io.github.dovehome.create.next.generation.blockies.tile;

import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.blockies.CNGBlocks;
import io.github.dovehome.create.next.generation.blockies.FluidVaultBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;
import java.util.Set;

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
            helper.assertTrue(!helper.getBlockState(DEFAULT_ORIGIN).getValue(FluidVaultBlock.LARGE),
                "Expected width-1 connected vault segments to keep using the medium CT state");
            helper.assertTrue(!helper.getBlockState(DEFAULT_ORIGIN.east()).getValue(FluidVaultBlock.LARGE),
                "Expected a 2-block fluid vault not to switch into the 3x3 large CT state");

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

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 80)
    public static void removingOneSegmentLeavesTheBrokenSpaceEmpty(GameTestHelper helper) {
        helper.setBlock(DEFAULT_ORIGIN,
            CNGBlocks.FLUID_VAULT.getDefaultState().setValue(FluidVaultBlock.HORIZONTAL_AXIS, Direction.Axis.X));
        helper.setBlock(DEFAULT_ORIGIN.east(),
            CNGBlocks.FLUID_VAULT.getDefaultState().setValue(FluidVaultBlock.HORIZONTAL_AXIS, Direction.Axis.X));

        helper.runAtTickTime(5, () -> {
            requireController(helper, DEFAULT_ORIGIN);
            helper.setBlock(DEFAULT_ORIGIN, Blocks.AIR.defaultBlockState());
        });

        helper.runAtTickTime(12, () -> {
            helper.assertTrue(helper.getBlockState(DEFAULT_ORIGIN).isAir(),
                "Expected the broken fluid vault segment to stay removed after one break");
            helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(DEFAULT_ORIGIN)) == null,
                "Expected no block entity to be recreated for the removed fluid vault segment");

            FluidVaultBlockEntity survivor = requireVault(helper, DEFAULT_ORIGIN.east());
            helper.assertTrue(survivor.isController(), "Expected the remaining fluid vault segment to become its own controller");
            helper.assertTrue(survivor.getTotalTankSize() == 1,
                "Expected the remaining fluid vault segment to split back to size 1");
            helper.assertTrue(!helper.getBlockState(DEFAULT_ORIGIN.east()).getValue(FluidVaultBlock.LARGE),
                "Expected the remaining fluid vault segment to revert to the standalone state");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 100)
    public static void threeWideVaultUsesLargeTextureState(GameTestHelper helper) {
        for (int yOffset = 0; yOffset < 3; yOffset++) {
            for (int zOffset = 0; zOffset < 3; zOffset++) {
                helper.setBlock(DEFAULT_ORIGIN.offset(0, yOffset, zOffset),
                    CNGBlocks.FLUID_VAULT.getDefaultState().setValue(FluidVaultBlock.HORIZONTAL_AXIS, Direction.Axis.X));
            }
        }

        helper.runAtTickTime(10, () -> {
            FluidVaultBlockEntity controller = requireController(helper, DEFAULT_ORIGIN);
            helper.assertTrue(controller.getWidth() == 3,
                "Expected a 3x3 fluid vault cross-section to have width 3");
            helper.assertTrue(controller.getTotalTankSize() == 9,
                "Expected a 3x3 fluid vault slice to contain 9 blocks");

            for (int yOffset = 0; yOffset < 3; yOffset++) {
                for (int zOffset = 0; zOffset < 3; zOffset++) {
                    helper.assertTrue(helper.getBlockState(DEFAULT_ORIGIN.offset(0, yOffset, zOffset)).getValue(FluidVaultBlock.LARGE),
                        "Expected every segment of a 3x3 fluid vault to switch to the large CT state");
                }
            }

            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty7x4x7", timeoutTicks = 100)
    public static void widthTwoVaultLengthCapsAtThreeTimesItsWidth(GameTestHelper helper) {
        BlockPos origin = new BlockPos(0, 1, 1);
        placeVaultPrism(helper, origin, Direction.Axis.X, 2, 7);

        helper.runAtTickTime(15, () -> {
            Set<BlockPos> controllerPositions = new HashSet<>();
            Set<Integer> controllerSizes = new HashSet<>();
            Set<Integer> controllerLengths = new HashSet<>();

            for (int xOffset = 0; xOffset < 7; xOffset++) {
                for (int yOffset = 0; yOffset < 2; yOffset++) {
                    for (int zOffset = 0; zOffset < 2; zOffset++) {
                        FluidVaultBlockEntity vault = requireVault(helper, origin.offset(xOffset, yOffset, zOffset));
                        FluidVaultBlockEntity controller = vault.getControllerBE();
                        helper.assertTrue(controller != null,
                            "Expected every 2x2x7 fluid vault segment to resolve to a controller");
                        if (controller == null) {
                            return;
                        }

                        controllerPositions.add(controller.getBlockPos());
                    }
                }
            }

            helper.assertTrue(controllerPositions.size() == 2,
                "Expected a 2x2x7 fluid vault to split into two controllers once it exceeds the 2x6 length cap");

            for (BlockPos controllerPos : controllerPositions) {
                BlockEntity blockEntity = helper.getLevel().getBlockEntity(controllerPos);
                helper.assertTrue(blockEntity instanceof FluidVaultBlockEntity,
                    "Expected a fluid vault controller block entity at " + controllerPos);
                if (!(blockEntity instanceof FluidVaultBlockEntity controller)) {
                    return;
                }

                helper.assertTrue(controller.getWidth() == 2,
                    "Expected both split structures to keep a 2x2 cross-section after hitting the length cap");
                controllerSizes.add(controller.getTotalTankSize());
                controllerLengths.add(controller.getHeight());
            }

            helper.assertTrue(controllerSizes.contains(24),
                "Expected one split controller to keep the maximum 2x2x6 volume (24 blocks)");
            helper.assertTrue(controllerSizes.contains(4),
                "Expected the overflow slice to remain as a separate 2x2x1 structure (4 blocks)");
            helper.assertTrue(controllerLengths.contains(FluidVaultBlockEntity.getMaxLengthForWidth(2)),
                "Expected one split controller to keep the maximum allowed length for width 2");
            helper.assertTrue(controllerLengths.contains(FluidVaultBlockEntity.getMinLengthForWidth(2)),
                "Expected the overflow structure to fall back to the minimum item-vault-style length");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 80)
    public static void usingFluidVaultItemExtendsEntireFace(GameTestHelper helper) {
        placeVaultPrism(helper, DEFAULT_ORIGIN, Direction.Axis.X, 2, 1);
        FakePlayer player = FakePlayerFactory.getMinecraft((ServerLevel) helper.getLevel());

        helper.runAtTickTime(5, () -> {
            FluidVaultBlockEntity controller = requireController(helper, DEFAULT_ORIGIN);
            helper.assertTrue(controller.getWidth() == 2 && controller.getHeight() == 1,
                "Expected the starter structure to be a 2x2x1 fluid vault before fast placement");

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(CNGBlocks.FLUID_VAULT.asItem(), 4));
            BlockPos clickedPos = helper.absolutePos(DEFAULT_ORIGIN);
            InteractionResult result = CNGBlocks.FLUID_VAULT.asItem().useOn(new net.minecraft.world.item.context.UseOnContext(player,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(clickedPos), Direction.EAST, clickedPos, false)));

            helper.assertTrue(result.consumesAction(),
                "Expected using the fluid vault item on a 2x2 end face to place a new matching slice");
        });

        helper.runAtTickTime(12, () -> {
            FluidVaultBlockEntity controller = requireController(helper, DEFAULT_ORIGIN);
            helper.assertTrue(controller.getWidth() == 2,
                "Expected fast placement to preserve the 2x2 fluid vault cross-section");
            helper.assertTrue(controller.getHeight() == 2,
                "Expected fast placement to extend the 2x2 fluid vault by exactly one full slice");
            helper.assertTrue(controller.getTotalTankSize() == 8,
                "Expected fast placement to produce an 8-block 2x2x2 fluid vault");

            for (int yOffset = 0; yOffset < 2; yOffset++) {
                for (int zOffset = 0; zOffset < 2; zOffset++) {
                    helper.assertTrue(FluidVaultBlock.isVault(helper.getBlockState(DEFAULT_ORIGIN.offset(1, yOffset, zOffset))),
                        "Expected fast placement to fill the entire new 2x2 face");
                }
            }

            helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(),
                "Expected fast placement of a 2x2 face to consume all four held fluid vault blocks");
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
        FluidVaultBlockEntity vault = requireVault(helper, relativePos);
        if (vault == null) {
            return null;
        }

        FluidVaultBlockEntity controller = vault.getControllerBE();
        helper.assertTrue(controller != null && controller.isController(), "Expected a formed fluid vault controller");
        return controller;
    }

    private static FluidVaultBlockEntity requireVault(GameTestHelper helper, BlockPos relativePos) {
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(relativePos));
        helper.assertTrue(blockEntity instanceof FluidVaultBlockEntity,
            "Expected a fluid vault block entity at " + relativePos);
        if (!(blockEntity instanceof FluidVaultBlockEntity vault)) {
            return null;
        }

        return vault;
    }

    private static void placeVaultPrism(GameTestHelper helper, BlockPos origin, Direction.Axis axis, int width, int length) {
        for (int lengthOffset = 0; lengthOffset < length; lengthOffset++) {
            for (int yOffset = 0; yOffset < width; yOffset++) {
                for (int zOffset = 0; zOffset < width; zOffset++) {
                    BlockPos pos = axis == Direction.Axis.X ? origin.offset(lengthOffset, yOffset, zOffset)
                        : origin.offset(yOffset, zOffset, lengthOffset);
                    helper.setBlock(pos,
                        CNGBlocks.FLUID_VAULT.getDefaultState().setValue(FluidVaultBlock.HORIZONTAL_AXIS, axis));
                }
            }
        }
    }
}