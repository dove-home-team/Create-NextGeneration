package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.foundation.advancement.CreateAdvancement;
import io.github.dovehome.create.next.generation.recipe.CNGRecipeTypes;
import io.github.dovehome.create.next.generation.recipe.PowerMoldingRecipe;
import io.github.dovehome.create.next.generation.recipe.PowerMoldingRecipeLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PowerMoldingMachineBlockEntity extends MechanicalPressBlockEntity {
    private static final Object POWER_MOLDING_RECIPES_KEY = new Object();

    private ItemStack mold = ItemStack.EMPTY;

    public PowerMoldingMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean hasMold() {
        return !mold.isEmpty();
    }

    public ItemStack getMoldStack() {
        return mold.copy();
    }

    public boolean canInsertMold(ItemStack stack) {
        return !isMoldingInProgress() && !stack.isEmpty() && mold.isEmpty();
    }

    public boolean isMoldingInProgress() {
        return pressingBehaviour != null && pressingBehaviour.running;
    }

    public void installMold(ItemStack stack, boolean consumeSource) {
        if (!canInsertMold(stack)) {
            return;
        }

        mold = stack.copy();
        mold.setCount(1);
        if (consumeSource) {
            stack.shrink(1);
        }

        onMoldChanged();
    }

    public void setMoldStack(ItemStack stack) {
        mold = stack.copy();
        if (!mold.isEmpty()) {
            mold.setCount(1);
        }
        onMoldChanged();
    }

    public ItemStack removeMold() {
        if (mold.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack extracted = mold.copy();
        mold = ItemStack.EMPTY;
        onMoldChanged();
        return extracted;
    }

    public boolean canProcessRecipe(PowerMoldingRecipe recipe) {
        return recipe != null && recipe.matchesMold(mold) && super.matchBasinRecipe(recipe);
    }

    public boolean processRecipe(PowerMoldingRecipe recipe) {
        if (!canProcessRecipe(recipe)) {
            return false;
        }

        currentRecipe = recipe;
        tryProcessInBasin(false);
        return true;
    }

    @Override
    protected List<Recipe<?>> getMatchingRecipes() {
        if (level == null) {
            return List.of();
        }

        List<Recipe<?>> matches = new ArrayList<>();
        matches.addAll(PowerMoldingRecipeLogic.findMatchingRecipes(this,
            level.getRecipeManager().getAllRecipesFor(CNGRecipeTypes.POWER_MOLDING.getType())));
        return matches;
    }

    @Override
    public boolean tryProcessInWorld(ItemEntity itemEntity, boolean simulate) {
        return false;
    }

    @Override
    public boolean tryProcessOnBelt(TransportedItemStack input, List<ItemStack> outputList, boolean simulate) {
        return false;
    }

    @Override
    public boolean canProcessInBulk() {
        return false;
    }

    @Override
    protected <C extends Container> boolean matchStaticFilters(Recipe<C> recipe) {
        return recipe.getType() == CNGRecipeTypes.POWER_MOLDING.getType();
    }

    @Override
    protected Object getRecipeCacheKey() {
        return POWER_MOLDING_RECIPES_KEY;
    }

    @Override
    protected Optional<CreateAdvancement> getProcessedRecipeTrigger() {
        return Optional.empty();
    }

    @Override
    protected void write(CompoundTag compound, boolean clientPacket) {
        super.write(compound, clientPacket);
        if (!mold.isEmpty()) {
            compound.put("Mold", mold.serializeNBT());
        }
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        super.read(compound, clientPacket);
        mold = compound.contains("Mold") ? ItemStack.of(compound.getCompound("Mold")) : ItemStack.EMPTY;
    }

    private void onMoldChanged() {
        setChanged();
        if (basinChecker != null) {
            basinChecker.scheduleUpdate();
        }
        if (level != null && !level.isClientSide) {
            sendData();
        }
    }
}