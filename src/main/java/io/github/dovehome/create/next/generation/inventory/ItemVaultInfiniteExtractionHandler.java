package io.github.dovehome.create.next.generation.inventory;

import io.github.dovehome.create.next.generation.config.CreateNextGenerationConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemHandlerHelper;

public class ItemVaultInfiniteExtractionHandler implements IItemHandlerModifiable {
    public static final int INFINITE_THRESHOLD_ITEMS = 1024 * 64;

    private final IItemHandlerModifiable delegate;

    public ItemVaultInfiniteExtractionHandler(IItemHandlerModifiable delegate) {
        this.delegate = delegate;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        delegate.setStackInSlot(slot, stack);
    }

    @Override
    public int getSlots() {
        return delegate.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return delegate.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return delegate.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack stackInSlot = delegate.getStackInSlot(slot);
        if (!CreateNextGenerationConfig.itemVaultInfiniteExtractionEnabled()
            || stackInSlot.isEmpty()
            || !hasInfiniteSupply(stackInSlot)) {
            return delegate.extractItem(slot, amount, simulate);
        }

        ItemStack extracted = stackInSlot.copy();
        extracted.setCount(Math.min(amount, stackInSlot.getCount()));
        return extracted;
    }

    @Override
    public int getSlotLimit(int slot) {
        return delegate.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return delegate.isItemValid(slot, stack);
    }

    private boolean hasInfiniteSupply(ItemStack referenceStack) {
        long totalCount = 0;
        for (int slot = 0; slot < delegate.getSlots(); slot++) {
            ItemStack candidate = delegate.getStackInSlot(slot);
            if (candidate.isEmpty() || !ItemHandlerHelper.canItemStacksStack(referenceStack, candidate)) {
                continue;
            }

            totalCount += candidate.getCount();
            if (totalCount >= INFINITE_THRESHOLD_ITEMS) {
                return true;
            }
        }

        return false;
    }
}