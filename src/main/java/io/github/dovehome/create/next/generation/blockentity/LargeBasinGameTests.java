package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import io.github.dovehome.create.next.generation.CNGBlocks;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.block.LargeBasinBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class LargeBasinGameTests {
    private static final BlockPos DEFAULT_ORIGIN = new BlockPos(1, 1, 1);

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 80)
    public static void formsTwoByTwoAndExpandsStorage(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            assertBasinWidth(helper, controller, 2);
            assertInventorySlots(helper, controller, 16);
            assertSharedController(helper, DEFAULT_ORIGIN, 2, controller.getBlockPos());
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 80)
    public static void formsTwoByTwoWithExpectedCornerStates(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            assertBasinState(helper, DEFAULT_ORIGIN, LargeBasinBlock.Shape.CORNER_1, Direction.NORTH);
            assertBasinState(helper, DEFAULT_ORIGIN.offset(1, 0, 0), LargeBasinBlock.Shape.CORNER_1, Direction.EAST);
            assertBasinState(helper, DEFAULT_ORIGIN.offset(0, 0, 1), LargeBasinBlock.Shape.CORNER_1, Direction.WEST);
            assertBasinState(helper, DEFAULT_ORIGIN.offset(1, 0, 1), LargeBasinBlock.Shape.CORNER_1, Direction.SOUTH);
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty7x4x7", timeoutTicks = 80)
    public static void formsThreeByThreeAndExpandsStorage(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 3);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 3);
            assertBasinWidth(helper, controller, 3);
            assertInventorySlots(helper, controller, 24);
            assertSharedController(helper, DEFAULT_ORIGIN, 3, controller.getBlockPos());
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 120)
    public static void removingControllerPreservesContents(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            controller.getInputInventory().setStackInSlot(0, new ItemStack(Items.COPPER_INGOT, 7));
            fillWater(helper, controller, 500);

            helper.setBlock(DEFAULT_ORIGIN, Blocks.AIR.defaultBlockState());
        });

        helper.runAtTickTime(12, () -> {
            LargeBasinBlockEntity survivor = requireNonEmptyController(helper, DEFAULT_ORIGIN, 2);
            assertBasinWidth(helper, survivor, 1);
            helper.assertTrue(survivor.getInputInventory().getSlots() == 9,
                "Expected split basin inventory size 9, got " + survivor.getInputInventory().getSlots());

            ItemStack remainingItem = survivor.getInputInventory().getStackInSlot(0);
            helper.assertTrue(remainingItem.is(Items.COPPER_INGOT) && remainingItem.getCount() == 7,
                "Expected preserved copper stack of 7, got " + remainingItem);
            helper.assertTrue(getTotalFluidAmount(survivor) == 500,
                "Expected preserved water amount 500, got " + getTotalFluidAmount(survivor));
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 80)
    public static void outputsPreferInputInventory(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            boolean accepted = controller.acceptOutputs(java.util.List.of(new ItemStack(Items.CLAY_BALL, 3)), java.util.List.of(), false);

            helper.assertTrue(accepted, "Expected Large Basin to accept item outputs into its inventories");
            helper.assertTrue(countItems(controller.getInputInventory(), Items.CLAY_BALL) == 3,
                "Expected clay balls to land in input inventory");
            helper.assertTrue(countItems(controller.getOutputInventory(), Items.CLAY_BALL) == 0,
                "Expected output inventory to remain empty when input has space");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 80)
    public static void outputsFallbackToOutputInventoryWhenInputIsFull(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            fillInventory(controller.getInputInventory(), new ItemStack(Items.COBBLESTONE, 64));

            boolean accepted = controller.acceptOutputs(java.util.List.of(new ItemStack(Items.CLAY_BALL, 3)), java.util.List.of(), false);

            helper.assertTrue(accepted, "Expected Large Basin to fall back to output inventory when input is full");
            helper.assertTrue(countItems(controller.getInputInventory(), Items.CLAY_BALL) == 0,
                "Expected no clay balls to be inserted into a full input inventory");
            helper.assertTrue(countItems(controller.getOutputInventory(), Items.CLAY_BALL) == 3,
                "Expected clay balls to be buffered in output inventory when input is full");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 120)
    public static void chuteOutputStatePrioritizesChuteOverInputInventory(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            BlockPos chutePos = controller.getBlockPos().below().north();
            helper.getLevel().setBlockAndUpdate(chutePos, AllBlocks.CHUTE.getDefaultState());
            helper.getLevel().setBlockAndUpdate(chutePos.below(), Blocks.STONE.defaultBlockState());
        });

        helper.runAtTickTime(6, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            controller.onWrenched(Direction.NORTH);

            helper.assertTrue(controller.getBlockState().getValue(LargeBasinBlock.EXPORT),
                "Expected Large Basin to enter chute output state after wrenching toward a chute");

            boolean accepted = controller.acceptOutputs(List.of(new ItemStack(Items.CLAY_BALL, 3)), List.of(), false);

            helper.assertTrue(accepted, "Expected Large Basin to accept outputs while chute output state is active");
            helper.assertTrue(countItems(controller.getInputInventory(), Items.CLAY_BALL) == 0,
                "Expected chute output state to keep finished items out of the input inventory");
            helper.assertTrue(countItems(controller.getOutputInventory(), Items.CLAY_BALL) == 0,
                "Expected chute output state to avoid buffering items in the output inventory when a chute is present");
        });

        helper.runAtTickTime(20, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            BlockPos chutePos = controller.getBlockPos().below().north();
            BlockEntity blockEntity = helper.getLevel().getBlockEntity(chutePos);
            helper.assertTrue(blockEntity instanceof ChuteBlockEntity,
                "Expected a chute block entity at the Large Basin export position");
            if (!(blockEntity instanceof ChuteBlockEntity chute)) {
                return;
            }

            ItemStack chuteStack = chute.getItem();
            int visibleItems = countNearbyItemEntities(helper, chutePos, Items.CLAY_BALL);
            int exportedItems = (chuteStack.is(Items.CLAY_BALL) ? chuteStack.getCount() : 0) + visibleItems;
            helper.assertTrue(exportedItems == 3,
                "Expected clay balls to appear on the chute output path, got chute=" + chuteStack + ", nearbyEntities=" + visibleItems);
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 120)
    public static void itemAutomationRequiresHopperOrFunnel(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            helper.assertTrue(!controller.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.NORTH).isPresent(),
                "Expected north item handler access to stay closed without a hopper or funnel");

            BlockPos hopperPos = controller.getBlockPos().above();
            helper.getLevel().setBlockAndUpdate(hopperPos,
                Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));

            BlockEntity blockEntity = helper.getLevel().getBlockEntity(hopperPos);
            helper.assertTrue(blockEntity instanceof HopperBlockEntity,
                "Expected a hopper block entity above the Large Basin");
            if (blockEntity instanceof HopperBlockEntity hopper) {
                hopper.setItem(0, new ItemStack(Items.CLAY_BALL, 3));
                hopper.setChanged();
            }

            helper.assertTrue(controller.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).isPresent(),
                "Expected upward item handler access to open for a hopper above the Large Basin");
        });

        helper.runAtTickTime(50, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            helper.assertTrue(countItems(controller.getInputInventory(), Items.CLAY_BALL) == 3,
                "Expected hopper input to reach the Large Basin input inventory");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 80)
    public static void fluidAutomationRequiresPipe(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            helper.assertTrue(!controller.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.NORTH).isPresent(),
                "Expected north fluid handler access to stay closed without a fluid pipe");

            helper.getLevel().setBlockAndUpdate(controller.getBlockPos().north(), AllBlocks.FLUID_PIPE.getDefaultState());

            helper.assertTrue(controller.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.NORTH).isPresent(),
                "Expected north fluid handler access to open when a fluid pipe is attached");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 120)
    public static void spoutCanFillLargeBasin(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            BlockPos spoutPos = controller.getBlockPos().above(2);
            helper.getLevel().setBlockAndUpdate(spoutPos, AllBlocks.SPOUT.getDefaultState());

            BlockEntity blockEntity = helper.getLevel().getBlockEntity(spoutPos);
            helper.assertTrue(blockEntity instanceof SpoutBlockEntity,
                "Expected a spout block entity above the Large Basin");
            if (!(blockEntity instanceof SpoutBlockEntity spout)) {
                return;
            }

            IFluidHandler spoutTank = spout.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP).orElse(null);
            helper.assertTrue(spoutTank != null, "Expected the spout to expose a fluid handler");
            if (spoutTank == null) {
                return;
            }

            int filled = spoutTank.fill(new FluidStack(Fluids.WATER, 500), IFluidHandler.FluidAction.EXECUTE);
            helper.assertTrue(filled == 500, "Expected to load 500 mB water into the spout, got " + filled);
        });

        helper.runAtTickTime(40, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            helper.assertTrue(getTotalFluidAmount(controller) == 500,
                "Expected the spout to fill 500 mB water into the Large Basin, got " + getTotalFluidAmount(controller));
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void prioritizesPureFluidRecipesBeforeItemMixing(GameTestHelper helper) {
        BasinRecipe itemRecipe = basinRecipe("item_first",
            List.of(Ingredient.of(Items.IRON_INGOT)),
            List.of(),
            List.of(FluidIngredient.fromFluid(Fluids.WATER, 250)),
            List.of(new FluidStack(Fluids.LAVA, 250)));
        BasinRecipe pureFluidRecipe = basinRecipe("pure_fluid",
            List.of(),
            List.of(),
            List.of(FluidIngredient.fromFluid(Fluids.WATER, 250)),
            List.of(new FluidStack(Fluids.LAVA, 250)));

        List<Recipe<?>> sortedRecipes = LargeBasinRecipeSelection.prioritizePureFluidRecipes(
            new ArrayList<>(List.of(itemRecipe, pureFluidRecipe)));

        helper.assertTrue(LargeBasinRecipeSelection.isPureFluidRecipe(pureFluidRecipe),
            "Expected fluid-only basin recipe to be recognized as pure fluid");
        helper.assertTrue(!LargeBasinRecipeSelection.isPureFluidRecipe(itemRecipe),
            "Expected item-mixing basin recipe not to be recognized as pure fluid");
        helper.assertTrue(sortedRecipes.get(0) == pureFluidRecipe,
            "Expected pure fluid recipe to be prioritized ahead of item-mixing recipe");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void multipleMixersRotateRecipePriorityAcrossLargeBasin(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);
        helper.setBlock(DEFAULT_ORIGIN.above(2), AllBlocks.MECHANICAL_MIXER.getDefaultState());
        helper.setBlock(DEFAULT_ORIGIN.offset(1, 2, 0), AllBlocks.MECHANICAL_MIXER.getDefaultState());

        LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
        List<BlockPos> mixerPositions = LargeBasinRecipeSelection.findMixerPositions(helper.getLevel(), controller);

        helper.assertTrue(mixerPositions.size() == 2,
            "Expected to find 2 mechanical mixers above the Large Basin, got " + mixerPositions.size());

        BasinRecipe firstRecipe = basinRecipe("first_recipe",
            List.of(),
            List.of(),
            List.of(FluidIngredient.fromFluid(Fluids.WATER, 250)),
            List.of(new FluidStack(Fluids.LAVA, 250)));
        BasinRecipe secondRecipe = basinRecipe("second_recipe",
            List.of(Ingredient.of(Items.IRON_INGOT)),
            List.of(),
            List.of(FluidIngredient.fromFluid(Fluids.WATER, 250)),
            List.of(new FluidStack(Fluids.LAVA, 250)));
        List<Recipe<?>> prioritizedRecipes = LargeBasinRecipeSelection.prioritizePureFluidRecipes(
            new ArrayList<>(List.of(secondRecipe, firstRecipe)));

        List<Recipe<?>> firstMixerRecipes = LargeBasinRecipeSelection.distributeRecipesForMixer(prioritizedRecipes,
            LargeBasinRecipeSelection.getMixerIndex(mixerPositions, mixerPositions.get(0)));
        List<Recipe<?>> secondMixerRecipes = LargeBasinRecipeSelection.distributeRecipesForMixer(prioritizedRecipes,
            LargeBasinRecipeSelection.getMixerIndex(mixerPositions, mixerPositions.get(1)));

        helper.assertTrue(firstMixerRecipes.get(0) == firstRecipe,
            "Expected the first mixer to keep the first prioritized recipe");
        helper.assertTrue(secondMixerRecipes.get(0) == secondRecipe,
            "Expected the second mixer to rotate to the next recipe when multiple candidates exist");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 80)
    public static void singleMixerProcessesCreateDoughRecipe(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            helper.getLevel().setBlockAndUpdate(controller.getBlockPos().above(2), AllBlocks.MECHANICAL_MIXER.getDefaultState());
        });

        helper.runAtTickTime(6, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            controller.getInputInventory().setStackInSlot(0, new ItemStack(AllItems.WHEAT_FLOUR.get(), 1));
            fillWater(helper, controller, 1000);

            MechanicalMixerBlockEntity mixer = requireMixer(helper, controller.getBlockPos().above(2));
            activateMixer(mixer);
        });

        helper.runAtTickTime(40, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            int doughCount = countItems(controller.getInputInventory(), AllItems.DOUGH.get())
                + countItems(controller.getOutputInventory(), AllItems.DOUGH.get());

            helper.assertTrue(doughCount == 1,
                "Expected one mixer to finish one Create dough mixing recipe, got " + doughCount);
            helper.assertTrue(countItems(controller.getInputInventory(), AllItems.WHEAT_FLOUR.get()) == 0,
                "Expected the Create dough mixing recipe to consume the wheat flour input");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 120)
    public static void multipleMixersProcessMultipleCopiesInSingleCycle(GameTestHelper helper) {
        placeLargeBasin(helper, DEFAULT_ORIGIN, 2);

        helper.runAtTickTime(5, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            helper.getLevel().setBlockAndUpdate(controller.getBlockPos().above(2), AllBlocks.MECHANICAL_MIXER.getDefaultState());
            helper.getLevel().setBlockAndUpdate(controller.getBlockPos().offset(1, 2, 0), AllBlocks.MECHANICAL_MIXER.getDefaultState());
        });

        helper.runAtTickTime(6, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            controller.getInputInventory().setStackInSlot(0, new ItemStack(AllItems.WHEAT_FLOUR.get(), 1));
            controller.getInputInventory().setStackInSlot(1, new ItemStack(AllItems.WHEAT_FLOUR.get(), 1));
            fillWater(helper, controller, 2000);

            MechanicalMixerBlockEntity firstMixer = requireMixer(helper, controller.getBlockPos().above(2));
            MechanicalMixerBlockEntity secondMixer = requireMixer(helper, controller.getBlockPos().offset(1, 2, 0));

            activateMixer(firstMixer);
            activateMixer(secondMixer);
        });

        helper.runAtTickTime(40, () -> {
            LargeBasinBlockEntity controller = requireController(helper, DEFAULT_ORIGIN, 2);
            int doughCount = countItems(controller.getInputInventory(), AllItems.DOUGH.get())
                + countItems(controller.getOutputInventory(), AllItems.DOUGH.get());

            helper.assertTrue(doughCount == 2,
                "Expected two mixers to finish two dough recipes within a single cycle window, got " + doughCount);
            helper.succeed();
        });
    }

    private static void placeLargeBasin(GameTestHelper helper, BlockPos origin, int width) {
        for (int xOffset = 0; xOffset < width; xOffset++) {
            for (int zOffset = 0; zOffset < width; zOffset++) {
                helper.setBlock(origin.offset(xOffset, 0, zOffset), CNGBlocks.LARGE_BASIN_BLOCK.get().defaultBlockState());
            }
        }
    }

    private static LargeBasinBlockEntity requireController(GameTestHelper helper, BlockPos origin, int width) {
        LargeBasinBlockEntity controller = findController(helper, origin, width);
        helper.assertTrue(controller != null, "Large Basin controller was not formed");
        return controller;
    }

    private static LargeBasinBlockEntity requireNonEmptyController(GameTestHelper helper, BlockPos origin, int width) {
        LargeBasinBlockEntity controller = findNonEmptyController(helper, origin, width);
        helper.assertTrue(controller != null, "No non-empty Large Basin controller found after split");
        return controller;
    }

    private static LargeBasinBlockEntity findController(GameTestHelper helper, BlockPos origin, int width) {
        for (int xOffset = 0; xOffset < width; xOffset++) {
            for (int zOffset = 0; zOffset < width; zOffset++) {
                LargeBasinBlockEntity basin = getBasin(helper, origin.offset(xOffset, 0, zOffset));
                if (basin != null && basin.isController()) {
                    return basin;
                }
            }
        }

        return null;
    }

    private static LargeBasinBlockEntity findNonEmptyController(GameTestHelper helper, BlockPos origin, int width) {
        for (int xOffset = 0; xOffset < width; xOffset++) {
            for (int zOffset = 0; zOffset < width; zOffset++) {
                BlockPos relativePos = origin.offset(xOffset, 0, zOffset);
                LargeBasinBlockEntity basin = getBasin(helper, relativePos);
                if (basin != null && basin.isController() && !basin.isEmpty()) {
                    return basin;
                }
            }
        }

        return null;
    }

    private static LargeBasinBlockEntity getBasin(GameTestHelper helper, BlockPos relativePos) {
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(relativePos));
        return blockEntity instanceof LargeBasinBlockEntity basin ? basin : null;
    }

    private static MechanicalMixerBlockEntity requireMixer(GameTestHelper helper, BlockPos absolutePos) {
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(absolutePos);
        helper.assertTrue(blockEntity instanceof MechanicalMixerBlockEntity,
            "Expected a mechanical mixer block entity at " + absolutePos);
        return (MechanicalMixerBlockEntity) blockEntity;
    }

    private static void activateMixer(MechanicalMixerBlockEntity mixer) {
        mixer.setSpeed(512);
        mixer.onSpeedChanged(0);
        mixer.basinChecker.scheduleUpdate();
    }

    private static void assertBasinWidth(GameTestHelper helper, LargeBasinBlockEntity basin, int expectedWidth) {
        helper.assertTrue(basin.getWidth() == expectedWidth,
            "Expected Large Basin width " + expectedWidth + ", got " + basin.getWidth());
    }

    private static void assertInventorySlots(GameTestHelper helper, LargeBasinBlockEntity basin, int expectedSlots) {
        helper.assertTrue(basin.getInputInventory().getSlots() == expectedSlots,
            "Expected input slots " + expectedSlots + ", got " + basin.getInputInventory().getSlots());
        helper.assertTrue(basin.getOutputInventory().getSlots() == expectedSlots,
            "Expected output slots " + expectedSlots + ", got " + basin.getOutputInventory().getSlots());
    }

    private static void assertSharedController(GameTestHelper helper, BlockPos origin, int width, BlockPos controllerPos) {
        for (int xOffset = 0; xOffset < width; xOffset++) {
            for (int zOffset = 0; zOffset < width; zOffset++) {
                BlockPos relativePos = origin.offset(xOffset, 0, zOffset);
                LargeBasinBlockEntity basin = getBasin(helper, relativePos);
                helper.assertTrue(basin != null, "Missing Large Basin block entity at " + relativePos);
                if (basin == null) {
                    continue;
                }

                helper.assertTrue(controllerPos.equals(basin.getController()),
                    "Expected controller at " + controllerPos + ", got " + basin.getController() + " for part " + relativePos);
            }
        }
    }

    private static void assertBasinState(GameTestHelper helper, BlockPos pos, LargeBasinBlock.Shape expectedShape,
                                         Direction expectedFacing) {
        BlockPos absolutePos = helper.absolutePos(pos);
        BlockState state = helper.getLevel().getBlockState(absolutePos);
        LargeBasinBlockEntity basin = getBasin(helper, pos);
        helper.assertTrue(state.getBlock() instanceof LargeBasinBlock,
            "Expected Large Basin block at relative=" + pos + ", absolute=" + absolutePos + ", got " + state.getBlock());
        if (!(state.getBlock() instanceof LargeBasinBlock)) {
            return;
        }

        LargeBasinBlock.Shape actualShape = state.getValue(LargeBasinBlock.SHAPE);
        Direction actualFacing = state.getValue(LargeBasinBlock.FACING);
        BlockPos controllerPos = basin == null ? null : basin.getController();
        int width = basin == null ? -1 : basin.getWidth();
        helper.assertTrue(actualShape == expectedShape && actualFacing == expectedFacing,
            "Expected state at relative=" + pos + ", absolute=" + absolutePos + " to be shape=" + expectedShape + ", facing=" + expectedFacing
                + "; got shape=" + actualShape + ", facing=" + actualFacing
                + ", controller=" + controllerPos + ", width=" + width);
    }

    private static void fillWater(GameTestHelper helper, LargeBasinBlockEntity basin, int amount) {
        IFluidHandler fluidHandler = basin.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
        helper.assertTrue(fluidHandler != null, "Large Basin has no fluid handler capability");
        if (fluidHandler == null) {
            return;
        }

        int filled = fluidHandler.fill(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(filled == amount, "Expected to fill " + amount + " mB, got " + filled + " mB");
    }

    private static int getTotalFluidAmount(LargeBasinBlockEntity basin) {
        IFluidHandler fluidHandler = basin.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
        if (fluidHandler == null) {
            return -1;
        }

        int total = 0;
        for (int tank = 0; tank < fluidHandler.getTanks(); tank++) {
            total += fluidHandler.getFluidInTank(tank).getAmount();
        }
        return total;
    }

    private static void fillInventory(net.minecraftforge.items.IItemHandlerModifiable inventory, ItemStack stackTemplate) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            inventory.setStackInSlot(slot, stackTemplate.copy());
        }
    }

    private static int countItems(net.minecraftforge.items.IItemHandler inventory, net.minecraft.world.item.Item item) {
        int total = 0;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static int countNearbyItemEntities(GameTestHelper helper, BlockPos centerPos, net.minecraft.world.item.Item item) {
        int total = 0;
        for (ItemEntity entity : helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(centerPos).inflate(1.5D))) {
            if (entity.getItem().is(item)) {
                total += entity.getItem().getCount();
            }
        }
        return total;
    }

    private static BasinRecipe basinRecipe(String path,
                                           List<Ingredient> itemIngredients,
                                           List<ProcessingOutput> itemOutputs,
                                           List<FluidIngredient> fluidIngredients,
                                           List<FluidStack> fluidOutputs) {
        ProcessingRecipeBuilder<BasinRecipe> builder = new ProcessingRecipeBuilder<>(BasinRecipe::new,
            new ResourceLocation(CreateNextGeneration.MODID, path));

        NonNullList<Ingredient> builtItemIngredients = NonNullList.create();
        builtItemIngredients.addAll(itemIngredients);
        builder.withItemIngredients(builtItemIngredients);

        NonNullList<ProcessingOutput> builtItemOutputs = NonNullList.create();
        builtItemOutputs.addAll(itemOutputs);
        builder.withItemOutputs(builtItemOutputs);

        NonNullList<FluidIngredient> builtFluidIngredients = NonNullList.create();
        builtFluidIngredients.addAll(fluidIngredients);
        builder.withFluidIngredients(builtFluidIngredients);

        NonNullList<FluidStack> builtFluidOutputs = NonNullList.create();
        builtFluidOutputs.addAll(fluidOutputs);
        builder.withFluidOutputs(builtFluidOutputs);

        builder.requiresHeat(HeatCondition.NONE);
        return builder.build();
    }
}