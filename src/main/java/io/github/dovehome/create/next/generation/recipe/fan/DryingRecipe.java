package io.github.dovehome.create.next.generation.recipe.fan;

import io.github.dovehome.create.next.generation.recipe.CNGRecipeTypes;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder.ProcessingRecipeParams;

public class DryingRecipe extends AbstractFanProcessingRecipe<DryingRecipe.DryingWrapper> {
    public DryingRecipe(ProcessingRecipeParams params) {
        super(CNGRecipeTypes.DRYING, params, "recipe.fan.drying");
    }

    public static class DryingWrapper extends RecipeWrapper {
        public DryingWrapper() {
            super(new ItemStackHandler(1));
        }
    }
}
