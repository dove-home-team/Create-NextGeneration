package io.github.dovehome.create.next.generation.recipe.fan;

import io.github.dovehome.create.next.generation.recipe.CNGRecipeTypes;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder.ProcessingRecipeParams;

public class FreezingRecipe extends AbstractFanProcessingRecipe<FreezingRecipe.FreezingWrapper> {
    public FreezingRecipe(ProcessingRecipeParams params) {
        super(CNGRecipeTypes.FREEZING, params, "recipe.fan.freezing");
    }

    public static class FreezingWrapper extends RecipeWrapper {
        public FreezingWrapper() {
            super(new ItemStackHandler(1));
        }
    }
}
