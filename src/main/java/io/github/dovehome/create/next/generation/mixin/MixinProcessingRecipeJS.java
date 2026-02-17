package io.github.dovehome.create.next.generation.mixin;


import dev.latvian.mods.kubejs.recipe.RecipeJS;
import io.github.dovehome.create.next.generation.data.ProcessingRecipeJSExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Mixin for RecipeJS to add extended heat condition support.
 * Note: In KubeJS Create 2001.3.0+, recipes use JSON schemas instead of ProcessingRecipeJS class.
 * This mixin adds custom heat requirement methods to the base RecipeJS.
 */
@Mixin(value = RecipeJS.class, remap = false)
public abstract class MixinProcessingRecipeJS implements ProcessingRecipeJSExt {

    @Shadow
    public abstract RecipeJS id(String id);

    /**
     * Set heat requirement to "collapsed" (custom heat level)
     */
    @Override
    public void cng$collapseHeated() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "collapsed");
    }

    /**
     * Set heat requirement to "overloaded" (custom heat level)
     */
    @Override
    public void cng$overloadHeated() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "overloaded");
    }

    /**
     * Set heat requirement to "hot_heated" (custom heat level)
     */
    @Override
    public void cng$hotHeated() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "hot_heated");
    }

    /**
     * Set heat requirement to "gently_heated" (custom heat level)
     */
    @Override
    public void cng$gentlyHeated() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "gently_heated");
    }

    /**
     * Set heat requirement to "ghost_heated" (custom heat level)
     */
    @Override
    public void cng$ghostHeated() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "ghost_heated");
    }

    /**
     * Set heat requirement to "dragon_breathing" (custom heat level)
     */
    @Override
    public void cng$dragonBreathing() {
        ((RecipeJS) (Object) this).json.addProperty("heatRequirement", "dragon_breathing");
    }

    /**
     * Mark recipe as heat incompatible (only heat, no processing)
     */
    @Override
    public void cng$heatIncompatible() {
        ((RecipeJS) (Object) this).json.addProperty("onlyHeat", true);
    }
}
