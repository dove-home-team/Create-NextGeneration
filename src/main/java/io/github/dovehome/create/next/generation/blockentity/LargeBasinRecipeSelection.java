package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Recipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class LargeBasinRecipeSelection {
    private LargeBasinRecipeSelection() {
    }

    public static List<Recipe<?>> prioritizePureFluidRecipes(List<Recipe<?>> recipes) {
        List<Recipe<?>> sortedRecipes = new ArrayList<>(recipes);
        sortedRecipes.sort((first, second) -> Boolean.compare(!isPureFluidRecipe(first), !isPureFluidRecipe(second)));
        return sortedRecipes;
    }

    public static List<Recipe<?>> distributeRecipesForMixer(List<Recipe<?>> recipes, int mixerIndex) {
        List<Recipe<?>> distributedRecipes = new ArrayList<>(recipes);
        if (distributedRecipes.isEmpty()) {
            return distributedRecipes;
        }

        int offset = Math.floorMod(mixerIndex, distributedRecipes.size());
        if (offset == 0) {
            return distributedRecipes;
        }

        List<Recipe<?>> rotatedRecipes = new ArrayList<>(distributedRecipes.size());
        rotatedRecipes.addAll(distributedRecipes.subList(offset, distributedRecipes.size()));
        rotatedRecipes.addAll(distributedRecipes.subList(0, offset));
        return rotatedRecipes;
    }

    public static List<BlockPos> findMixerPositions(Level level, LargeBasinBlockEntity controller) {
        List<BlockPos> mixerPositions = new ArrayList<>();
        if (level == null || controller == null) {
            return mixerPositions;
        }

        BlockPos controllerPos = controller.getBlockPos();
        for (int xOffset = 0; xOffset < controller.getWidth(); xOffset++) {
            for (int zOffset = 0; zOffset < controller.getWidth(); zOffset++) {
                BlockPos mixerPos = controllerPos.offset(xOffset, 2, zOffset);
                if (level.getBlockEntity(mixerPos) instanceof MechanicalMixerBlockEntity) {
                    mixerPositions.add(mixerPos);
                }
            }
        }

        mixerPositions.sort(Comparator.comparingInt((BlockPos pos) -> pos.getX())
            .thenComparingInt(pos -> pos.getZ())
            .thenComparingInt(pos -> pos.getY()));
        return mixerPositions;
    }

    public static int getMixerIndex(List<BlockPos> mixerPositions, BlockPos mixerPos) {
        return mixerPositions.indexOf(mixerPos);
    }

    public static boolean hasFilterSet(LargeBasinBlockEntity controller) {
        FilteringBehaviour filter = controller.getFilter();
        return filter != null && !filter.getFilter().isEmpty();
    }

    public static boolean isPureFluidRecipe(Recipe<?> recipe) {
        if (!(recipe instanceof BasinRecipe basinRecipe)) {
            return false;
        }

        return recipe.getIngredients().isEmpty()
                && basinRecipe.getRollableResults().isEmpty()
                && !basinRecipe.getFluidIngredients().isEmpty()
                && !basinRecipe.getFluidResults().isEmpty();
    }
}