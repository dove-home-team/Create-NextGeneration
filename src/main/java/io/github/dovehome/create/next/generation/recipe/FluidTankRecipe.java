package io.github.dovehome.create.next.generation.recipe;

import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder.ProcessingRecipeParams;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;

public class FluidTankRecipe extends ProcessingRecipe<Container> {
    public FluidTankRecipe(ProcessingRecipeParams params) {
        super(CNGRecipeTypes.FLUID_TANK, params);
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 0;
    }

    @Override
    protected int getMaxFluidInputCount() {
        return 1;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return false;
    }

    public Ingredient getCatalystIngredient() {
        return ingredients.isEmpty() ? Ingredient.EMPTY : ingredients.get(0);
    }

    public FluidIngredient getRequiredFluid() {
        return fluidIngredients.isEmpty() ? FluidIngredient.EMPTY : fluidIngredients.get(0);
    }

    public FluidStack getResultFluid() {
        return fluidResults.isEmpty() ? FluidStack.EMPTY : fluidResults.get(0).copy();
    }

    public boolean matchesCatalyst(BlockState catalystState) {
        ItemStack catalystStack = catalystState.getBlock().asItem().getDefaultInstance();
        return !catalystStack.isEmpty() && getCatalystIngredient().test(catalystStack);
    }

    public boolean matchesFluid(FluidStack tankFluid) {
        if (tankFluid.isEmpty()) {
            return false;
        }

        FluidIngredient requiredFluid = getRequiredFluid();
        return requiredFluid != FluidIngredient.EMPTY
            && requiredFluid.test(tankFluid)
            && tankFluid.getAmount() >= requiredFluid.getRequiredAmount()
            && getOutputAmount(tankFluid.getAmount()) > 0;
    }

    public int getOutputAmount(int inputAmount) {
        FluidIngredient requiredFluid = getRequiredFluid();
        FluidStack resultFluid = getResultFluid();
        int requiredAmount = requiredFluid.getRequiredAmount();
        int resultAmount = resultFluid.getAmount();
        if (requiredAmount <= 0 || resultAmount <= 0 || inputAmount < requiredAmount || inputAmount % requiredAmount != 0) {
            return 0;
        }

        long multiplier = inputAmount / (long) requiredAmount;
        long convertedAmount = multiplier * resultAmount;
        if (convertedAmount > Integer.MAX_VALUE) {
            return 0;
        }

        return (int) convertedAmount;
    }

    public FluidStack getConvertedFluid(FluidStack tankFluid) {
        int convertedAmount = getOutputAmount(tankFluid.getAmount());
        if (convertedAmount <= 0) {
            return FluidStack.EMPTY;
        }

        FluidStack resultFluid = getResultFluid();
        resultFluid.setAmount(convertedAmount);
        return resultFluid;
    }
}