package io.github.dovehome.create.next.generation.recipe.fan;

import io.github.dovehome.create.next.generation.recipe.CNGRecipeTypes;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder.ProcessingRecipeParams;

public class BlazingRecipe extends AbstractFanProcessingRecipe<BlazingRecipe.BlazingWrapper> {
    public BlazingRecipe(ProcessingRecipeParams params) {
        super(CNGRecipeTypes.BLAZING, params, "recipe.fan.blazing");
    }

    public static class BlazingWrapper extends RecipeWrapper {
        public BlazingWrapper() {
            super(new ItemStackHandler(1));
        }
    }
}
