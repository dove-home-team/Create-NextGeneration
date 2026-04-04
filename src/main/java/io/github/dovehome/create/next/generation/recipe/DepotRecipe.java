package io.github.dovehome.create.next.generation.recipe;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.sequencedAssembly.SequencedAssemblySubCategory;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder.ProcessingRecipeParams;
import com.simibubi.create.content.processing.sequenced.IAssemblyRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class DepotRecipe extends ProcessingRecipe<RecipeWrapper> implements IAssemblyRecipe {
    public DepotRecipe(ProcessingRecipeParams params) {
        super(CNGRecipeTypes.DEPOT, params);
    }

    @Override
    protected int getMaxInputCount() {
        return 2;
    }

    @Override
    protected int getMaxOutputCount() {
        return 16;
    }

    @Override
    public boolean matches(RecipeWrapper inv, Level level) {
        return !inv.isEmpty() && matchesInput(inv.getItem(0));
    }

    public Ingredient getInputIngredient() {
        return ingredients.isEmpty() ? Ingredient.EMPTY : ingredients.get(0);
    }

    public Ingredient getCatalystIngredient() {
        return ingredients.size() < 2 ? Ingredient.EMPTY : ingredients.get(1);
    }

    public boolean matchesInput(ItemStack stack) {
        return !stack.isEmpty() && getInputIngredient().test(stack);
    }

    public boolean matchesCatalyst(BlockState catalystState) {
        ItemStack catalystStack = catalystState.getBlock().asItem().getDefaultInstance();
        return !catalystStack.isEmpty() && getCatalystIngredient().test(catalystStack);
    }

    @Override
    public void addAssemblyIngredients(List<Ingredient> list) {
        Ingredient catalyst = getCatalystIngredient();
        if (!catalyst.isEmpty()) {
            list.add(catalyst);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public Component getDescriptionForAssembly() {
        return Component.literal("Process on Depot");
    }

    @Override
    public void addRequiredMachines(Set<ItemLike> list) {
        list.add(AllBlocks.DEPOT.get());
    }

    @Override
    public Supplier<Supplier<SequencedAssemblySubCategory>> getJEISubCategory() {
        return () -> CNGSequencedAssemblySubCategory.AssemblyDepot::new;
    }
}