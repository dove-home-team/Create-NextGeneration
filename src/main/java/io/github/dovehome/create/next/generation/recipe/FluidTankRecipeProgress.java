package io.github.dovehome.create.next.generation.recipe;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public class FluidTankRecipeProgress {
    private ResourceLocation recipeId;
    private int targetAmount;
    private int progress;

    public boolean matches(ResourceLocation id, int amount) {
        return recipeId != null && recipeId.equals(id) && targetAmount == amount;
    }

    public void track(ResourceLocation id, int amount) {
        recipeId = id;
        targetAmount = amount;
        progress = 0;
    }

    public void advance(int amount) {
        if (recipeId == null || amount <= 0) {
            return;
        }

        progress = Math.min(targetAmount, progress + amount);
    }

    public boolean isComplete() {
        return recipeId != null && targetAmount > 0 && progress >= targetAmount;
    }

    public boolean isTracking() {
        return recipeId != null && targetAmount > 0;
    }

    public boolean isIdle() {
        return !isTracking();
    }

    public int getProgress() {
        return progress;
    }

    public void reset() {
        recipeId = null;
        targetAmount = 0;
        progress = 0;
    }

    public CompoundTag write() {
        CompoundTag compound = new CompoundTag();
        if (recipeId != null) {
            compound.putString("Recipe", recipeId.toString());
        }
        compound.putInt("TargetAmount", targetAmount);
        compound.putInt("Progress", progress);
        return compound;
    }

    public void read(CompoundTag compound) {
        reset();
        if (compound == null || !compound.contains("Recipe")) {
            return;
        }

        recipeId = new ResourceLocation(compound.getString("Recipe"));
        targetAmount = compound.getInt("TargetAmount");
        progress = compound.getInt("Progress");
        if (targetAmount <= 0) {
            reset();
        }
    }
}