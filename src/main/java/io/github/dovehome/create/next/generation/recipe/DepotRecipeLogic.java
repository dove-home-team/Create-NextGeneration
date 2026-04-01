package io.github.dovehome.create.next.generation.recipe;

import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.belt.BeltHelper;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.recipe.RecipeApplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.List;

public final class DepotRecipeLogic {
    private DepotRecipeLogic() {
    }

    public static DepotRecipe findMatchingRecipe(BlockEntity source, ItemStack stack) {
        if (source == null || source.getLevel() == null) {
            return null;
        }

        List<DepotRecipe> recipes = source.getLevel().getRecipeManager().getAllRecipesFor(CNGRecipeTypes.DEPOT.getType());
        return findMatchingRecipe(source, stack, recipes);
    }

    public static DepotRecipe findMatchingRecipe(BlockEntity source, ItemStack stack, List<DepotRecipe> recipes) {
        if (!(source instanceof DepotBlockEntity depot) || stack.isEmpty()) {
            return null;
        }

        for (DepotRecipe recipe : recipes) {
            if (recipe.matchesInput(stack) && hasMatchingCatalyst(depot, recipe)) {
                return recipe;
            }
        }

        return null;
    }

    public static boolean hasMatchingCatalyst(DepotBlockEntity depot, DepotRecipe recipe) {
        Level level = depot.getLevel();
        return level != null && recipe.matchesCatalyst(level.getBlockState(depot.getBlockPos().below()));
    }

    public static DepotProcessOutput processTransportedItem(Level level, TransportedItemStack transported,
                                                            DepotRecipe recipe, boolean bulk) {
        if (level == null || transported == null || recipe == null) {
            return new DepotProcessOutput(TransportedResult.doNothing(), List.of());
        }

        List<ItemStack> createdOutputs = RecipeApplier.applyRecipeOn(level,
            bulk ? transported.stack : ItemHandlerHelper.copyStackWithSize(transported.stack, 1), recipe, true);
        List<TransportedItemStack> transportedOutputs = createdOutputs.stream()
            .map(stack -> {
                TransportedItemStack copy = transported.copy();
                copy.stack = stack;
                copy.locked = true;
                copy.angle = BeltHelper.isItemUpright(stack) ? 180 : Create.RANDOM.nextInt(360);
                return copy;
            })
            .toList();

        TransportedResult transportedResult;
        if (bulk || transported.stack.getCount() == 1) {
            transportedResult = transportedOutputs.isEmpty()
                ? TransportedResult.removeItem()
                : TransportedResult.convertTo(transportedOutputs);
        } else {
            TransportedItemStack left = transported.copy();
            left.stack.shrink(1);
            transportedResult = transportedOutputs.isEmpty()
                ? TransportedResult.convertTo(left)
                : TransportedResult.convertToAndLeaveHeld(transportedOutputs, left);
        }

        return new DepotProcessOutput(transportedResult, createdOutputs);
    }

    public record DepotProcessOutput(TransportedResult transportedResult, List<ItemStack> createdOutputs) {
    }
}