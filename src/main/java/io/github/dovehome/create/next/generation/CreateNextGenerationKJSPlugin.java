package io.github.dovehome.create.next.generation;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.item.InputItem;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import io.github.dovehome.create.next.generation.recipe.CNGRecipeTypes;

public class CreateNextGenerationKJSPlugin extends KubeJSPlugin {
    private static final RecipeKey<InputItem> POWER_MOLDING_MOLD = ItemComponents.INPUT.key("mold");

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
            @SuppressWarnings("unchecked")
            RecipeKey<?> results = (RecipeKey<?>) schemaHolder.getField("RESULTS").get(null);
            @SuppressWarnings("unchecked")
            RecipeKey<?> ingredients = (RecipeKey<?>) schemaHolder.getField("INGREDIENTS").get(null);
            @SuppressWarnings("unchecked")
            RecipeKey<?> processingTime = (RecipeKey<?>) schemaHolder.getField("PROCESSING_TIME").get(null);
            @SuppressWarnings("unchecked")
            RecipeKey<?> heatRequirement = (RecipeKey<?>) schemaHolder.getField("HEAT_REQUIREMENT").get(null);

            RecipeSchema powerMoldingSchema = new RecipeSchema(schema.recipeType, schema.factory,
                results, ingredients, POWER_MOLDING_MOLD, processingTime, heatRequirement);

            event.register(CNGRecipeTypes.DEPOT.getId(), schema);
            event.register(CNGRecipeTypes.FLUID_TANK.getId(), schema);
            event.register(CNGRecipeTypes.DRYING.getId(), schema);
            event.register(CNGRecipeTypes.FREEZING.getId(), schema);
            event.register(CNGRecipeTypes.BLAZING.getId(), schema);
            event.register(CNGRecipeTypes.LINGERING.getId(), schema);
            event.register(CNGRecipeTypes.POWER_MOLDING.getId(), powerMoldingSchema);
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
