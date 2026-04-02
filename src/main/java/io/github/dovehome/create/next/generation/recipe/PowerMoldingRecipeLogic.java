package io.github.dovehome.create.next.generation.recipe;

import io.github.dovehome.create.next.generation.blockentity.PowerMoldingMachineBlockEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PowerMoldingRecipeLogic {
    private PowerMoldingRecipeLogic() {
    }

    public static List<PowerMoldingRecipe> findMatchingRecipes(PowerMoldingMachineBlockEntity machine,
                                                               List<PowerMoldingRecipe> recipes) {
        if (machine == null || recipes.isEmpty()) {
            return List.of();
        }

        List<PowerMoldingRecipe> matches = new ArrayList<>();
        for (PowerMoldingRecipe recipe : recipes) {
            if (machine.canProcessRecipe(recipe)) {
                matches.add(recipe);
            }
        }

        matches.sort(Comparator.comparingInt(PowerMoldingRecipeLogic::specificity).reversed());
        return matches;
    }

    private static int specificity(PowerMoldingRecipe recipe) {
        return recipe.getIngredients().size() + recipe.getFluidIngredients().size();
    }
}