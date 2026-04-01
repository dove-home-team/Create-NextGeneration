package io.github.dovehome.create.next.generation.recipe;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class FluidTankRecipeGameTests {
    private static final BlockPos DEFAULT_ORIGIN = new BlockPos(1, 1, 1);

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 80)
    public static void transformsWholeTankAfterAccumulatingProgress(GameTestHelper helper) {
        placeFluidTank(helper, DEFAULT_ORIGIN, 2);
        helper.setBlock(DEFAULT_ORIGIN.below(), Blocks.MAGMA_BLOCK.defaultBlockState());

        helper.runAtTickTime(5, () -> {
            FluidTankBlockEntity controller = requireController(helper, DEFAULT_ORIGIN);
            controller.getTankInventory().fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);

            FluidTankRecipe recipe = fluidTankRecipe("water_to_lava", Blocks.MAGMA_BLOCK, Fluids.WATER, 250,
                new FluidStack(Fluids.LAVA, 250));
            FluidTankRecipeProgress progress = new FluidTankRecipeProgress();

            for (int tick = 0; tick < 19; tick++) {
                FluidTankRecipeLogic.tick(controller, List.of(recipe), progress, 50);
            }

            assertFluid(helper, controller, Fluids.WATER, 1000,
                "Expected the tank to remain water until the full progress completes");
            helper.assertTrue(progress.getProgress() == 950,
                "Expected 19 ticks of progress at 50 mB/t to reach 950 mB, got " + progress.getProgress());

            FluidTankRecipeLogic.tick(controller, List.of(recipe), progress, 50);

            assertFluid(helper, controller, Fluids.LAVA, 1000,
                "Expected the entire tank contents to convert to lava at completion");
            helper.assertTrue(progress.isIdle(), "Expected recipe progress to reset after completion");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 80)
    public static void requiresMatchingBottomCatalyst(GameTestHelper helper) {
        placeFluidTank(helper, DEFAULT_ORIGIN, 2);
        helper.setBlock(DEFAULT_ORIGIN.below(), Blocks.STONE.defaultBlockState());

        helper.runAtTickTime(5, () -> {
            FluidTankBlockEntity controller = requireController(helper, DEFAULT_ORIGIN);
            controller.getTankInventory().fill(new FluidStack(Fluids.WATER, 500), IFluidHandler.FluidAction.EXECUTE);

            FluidTankRecipe recipe = fluidTankRecipe("water_to_lava_requires_magma", Blocks.MAGMA_BLOCK, Fluids.WATER, 250,
                new FluidStack(Fluids.LAVA, 250));
            FluidTankRecipeProgress progress = new FluidTankRecipeProgress();

            for (int tick = 0; tick < 20; tick++) {
                FluidTankRecipeLogic.tick(controller, List.of(recipe), progress, 50);
            }

            assertFluid(helper, controller, Fluids.WATER, 500,
                "Expected the tank contents to stay unchanged when the catalyst block does not match");
            helper.assertTrue(progress.isIdle(), "Expected no conversion progress without a matching catalyst block");
            helper.succeed();
        });
    }

    private static void placeFluidTank(GameTestHelper helper, BlockPos origin, int height) {
        for (int yOffset = 0; yOffset < height; yOffset++) {
            helper.setBlock(origin.above(yOffset), AllBlocks.FLUID_TANK.getDefaultState());
        }
    }

    private static FluidTankBlockEntity requireController(GameTestHelper helper, BlockPos relativePos) {
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(relativePos));
        helper.assertTrue(blockEntity instanceof FluidTankBlockEntity,
            "Expected a fluid tank block entity at " + relativePos);
        if (!(blockEntity instanceof FluidTankBlockEntity tank)) {
            return null;
        }

        FluidTankBlockEntity controller = tank.getControllerBE();
        helper.assertTrue(controller != null && controller.isController(), "Expected a formed fluid tank controller");
        return controller;
    }

    private static void assertFluid(GameTestHelper helper, FluidTankBlockEntity tank, Fluid expectedFluid,
                                    int expectedAmount, String message) {
        FluidStack storedFluid = tank.getTankInventory().getFluid();
        helper.assertTrue(storedFluid.getFluid().isSame(expectedFluid) && storedFluid.getAmount() == expectedAmount,
            message + "; got " + storedFluid);
    }

    private static FluidTankRecipe fluidTankRecipe(String path, Block catalyst, Fluid inputFluid, int inputAmount,
                                                   FluidStack outputFluid) {
        return new ProcessingRecipeBuilder<>(FluidTankRecipe::new, new ResourceLocation(CreateNextGeneration.MODID, path))
            .require(catalyst)
            .require(FluidIngredient.fromFluid(inputFluid, inputAmount))
            .output(outputFluid)
            .build();
    }
}