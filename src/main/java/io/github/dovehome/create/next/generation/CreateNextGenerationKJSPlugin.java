package io.github.dovehome.create.next.generation;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import io.github.dovehome.create.next.generation.recipe.CNGRecipeTypes;

public class CreateNextGenerationKJSPlugin extends KubeJSPlugin {
    @Override
    public void init() {

    }

    @Override
    public void afterInit() {

    }

    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        try {
            Class<?> schemaHolder = Class.forName("dev.latvian.mods.kubejs.create.ProcessingRecipeSchema");
            RecipeSchema schema = (RecipeSchema) schemaHolder.getField("PROCESSING_DEFAULT").get(null);
            event.register(CNGRecipeTypes.DEPOT.getId(), schema);
            event.register(CNGRecipeTypes.FLUID_TANK.getId(), schema);
            event.register(CNGRecipeTypes.DRYING.getId(), schema);
            event.register(CNGRecipeTypes.FREEZING.getId(), schema);
            event.register(CNGRecipeTypes.BLAZING.getId(), schema);
            event.register(CNGRecipeTypes.LINGERING.getId(), schema);
            event.register(CNGRecipeTypes.POWER_MOLDING.getId(), schema);
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
