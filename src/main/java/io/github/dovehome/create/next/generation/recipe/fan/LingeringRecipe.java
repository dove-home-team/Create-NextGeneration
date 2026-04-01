package io.github.dovehome.create.next.generation.recipe.fan;

import io.github.dovehome.create.next.generation.recipe.CNGRecipeTypes;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder.ProcessingRecipeParams;

public class LingeringRecipe extends AbstractFanProcessingRecipe<LingeringRecipe.LingeringWrapper> {
    public LingeringRecipe(ProcessingRecipeParams params) {
        super(CNGRecipeTypes.LINGERING, params, "recipe.fan.lingering");
    }

    public static class LingeringWrapper extends RecipeWrapper {
        public LingeringWrapper() {
            super(new ItemStackHandler(1));
        }
    }
}
