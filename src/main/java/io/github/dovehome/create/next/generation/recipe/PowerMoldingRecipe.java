package io.github.dovehome.create.next.generation.recipe;

import com.google.gson.JsonObject;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder.ProcessingRecipeParams;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class PowerMoldingRecipe extends BasinRecipe {
    private Ingredient mold = Ingredient.EMPTY;

    public PowerMoldingRecipe(ProcessingRecipeParams params) {
        super(CNGRecipeTypes.POWER_MOLDING, params);
    }

    public Ingredient getMold() {
        return mold;
    }

    public PowerMoldingRecipe setMold(Ingredient mold) {
        this.mold = mold == null ? Ingredient.EMPTY : mold;
        return this;
    }

    public boolean matchesMold(ItemStack stack) {
        return !mold.isEmpty() && !stack.isEmpty() && mold.test(stack);
    }

    @Override
    public void readAdditional(JsonObject json) {
        super.readAdditional(json);
        mold = json.has("mold") ? Ingredient.fromJson(json.get("mold")) : Ingredient.EMPTY;
    }

    @Override
    public void readAdditional(FriendlyByteBuf buffer) {
        super.readAdditional(buffer);
        mold = Ingredient.fromNetwork(buffer);
    }

    @Override
    public void writeAdditional(JsonObject json) {
        super.writeAdditional(json);
        if (!mold.isEmpty()) {
            json.add("mold", mold.toJson());
        }
    }

    @Override
    public void writeAdditional(FriendlyByteBuf buffer) {
        super.writeAdditional(buffer);
        mold.toNetwork(buffer);
    }
}