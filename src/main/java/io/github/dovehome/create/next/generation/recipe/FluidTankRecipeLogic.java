package io.github.dovehome.create.next.generation.recipe;

import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

public final class FluidTankRecipeLogic {
    private FluidTankRecipeLogic() {
    }

    public static boolean tick(FluidTankBlockEntity tank, FluidTankRecipeProgress progress, int rate) {
        if (tank == null || tank.getLevel() == null) {
            return false;
        }

        List<FluidTankRecipe> recipes = tank.getLevel().getRecipeManager().getAllRecipesFor(CNGRecipeTypes.FLUID_TANK.getType());
        return tick(tank, recipes, progress, rate);
    }

    public static boolean tick(FluidTankBlockEntity tank, List<FluidTankRecipe> recipes, FluidTankRecipeProgress progress, int rate) {
        if (tank == null || progress == null || rate <= 0) {
            return false;
        }

        FluidStack storedFluid = tank.getTankInventory().getFluid().copy();
        FluidTankRecipe recipe = findMatchingRecipe(tank, recipes, storedFluid);
        if (recipe == null || storedFluid.isEmpty()) {
            boolean changed = progress.isTracking();
            progress.reset();
            return changed;
        }

        int totalAmount = storedFluid.getAmount();
        ResourceLocation recipeId = recipe.getId();
        if (!progress.matches(recipeId, totalAmount)) {
            progress.track(recipeId, totalAmount);
        }

        int previousProgress = progress.getProgress();
        progress.advance(rate);
        if (!progress.isComplete()) {
            return progress.getProgress() != previousProgress;
        }

        FluidStack convertedFluid = recipe.getConvertedFluid(storedFluid);
        if (convertedFluid.isEmpty() || convertedFluid.getAmount() > tank.getTankInventory().getCapacity()) {
            progress.reset();
            return true;
        }

        tank.getTankInventory().setFluid(convertedFluid);
        tank.setChanged();
        tank.sendData();
        progress.reset();
        return true;
    }

    private static FluidTankRecipe findMatchingRecipe(FluidTankBlockEntity tank, List<FluidTankRecipe> recipes, FluidStack storedFluid) {
        if (storedFluid.isEmpty()) {
            return null;
        }

        for (FluidTankRecipe recipe : recipes) {
            if (!recipe.matchesFluid(storedFluid)) {
                continue;
            }

            if (hasMatchingCatalyst(tank, recipe)) {
                return recipe;
            }
        }

        return null;
    }

    public static boolean hasMatchingCatalyst(FluidTankBlockEntity tank, FluidTankRecipe recipe) {
        Level level = tank.getLevel();
        if (level == null) {
            return false;
        }

        BlockPos controllerPos = tank.getBlockPos();
        for (int xOffset = 0; xOffset < tank.getWidth(); xOffset++) {
            for (int zOffset = 0; zOffset < tank.getWidth(); zOffset++) {
                BlockState catalystState = level.getBlockState(controllerPos.offset(xOffset, -1, zOffset));
                if (recipe.matchesCatalyst(catalystState)) {
                    return true;
                }
            }
        }

        return false;
    }
}