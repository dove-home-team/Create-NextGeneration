package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.content.processing.basin.BasinRecipe;
import net.minecraft.world.item.crafting.Recipe;

import java.util.ArrayList;
import java.util.List;

public final class LargeBasinRecipeSelection {
    private LargeBasinRecipeSelection() {
    }

    public static List<Recipe<?>> prioritizePureFluidRecipes(List<Recipe<?>> recipes) {
        List<Recipe<?>> sortedRecipes = new ArrayList<>(recipes);
        sortedRecipes.sort((first, second) -> Boolean.compare(!isPureFluidRecipe(first), !isPureFluidRecipe(second)));
        return sortedRecipes;
    }

    public static boolean isPureFluidRecipe(Recipe<?> recipe) {
        if (!(recipe instanceof BasinRecipe basinRecipe)) {
            return false;
        }

        return recipe.getIngredients().isEmpty()
                && basinRecipe.getRollableResults().isEmpty()
                && !basinRecipe.getFluidIngredients().isEmpty()
                && !basinRecipe.getFluidResults().isEmpty();
    }
}