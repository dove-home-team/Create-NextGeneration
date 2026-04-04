package io.github.dovehome.create.next.generation.mixin;


import dev.latvian.mods.kubejs.recipe.RecipeJS;
import io.github.dovehome.create.next.generation.data.ProcessingRecipeJSExt;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Mixin for RecipeJS to add extended heat condition support.
 * Note: In KubeJS Create 2001.3.0+, recipes use JSON schemas instead of ProcessingRecipeJS class.
 * This mixin adds custom heat requirement methods to the base RecipeJS.
 */
@Mixin(value = RecipeJS.class, remap = false)
public abstract class MixinProcessingRecipeJS implements ProcessingRecipeJSExt {

    /**
     * Set heat requirement to "collapsed" (custom heat level)
     */
    @Override
    public void collapsed() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "collapsed");
    }

    /**
     * Set heat requirement to "overloaded" (custom heat level)
     */
    @Override
    public void overloaded() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "overloaded");
    }

    /**
     * Set heat requirement to "hot_heated" (custom heat level)
     */
    @Override
    public void hotHeated() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "hot_heated");
    }

    /**
     * Set heat requirement to "gently_heated" (custom heat level)
     */
    @Override
    public void gentlyHeated() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "gently_heated");
    }

    /**
     * Set heat requirement to "ghost_heated" (custom heat level)
     */
    @Override
    public void ghostHeated() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "ghost_heated");
    }

    /**
     * Set heat requirement to "dragon_breathing" (custom heat level)
     */
    @Override
    public void dragonBreathing() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "dragon_breathing");
    }

    /**
     * Require an exact heat band instead of the default at-least range match.
     */
    @Override
    public void heatOnly() {
        ((RecipeJS) (Object) this).json.addProperty("onlyHeat", true);
    }
}
