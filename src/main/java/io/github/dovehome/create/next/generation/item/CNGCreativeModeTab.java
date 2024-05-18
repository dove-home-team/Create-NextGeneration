package io.github.dovehome.create.next.generation.item;

import com.simibubi.create.AllItems;
import com.simibubi.create.infrastructure.item.CreateCreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class CNGCreativeModeTab extends CreateCreativeModeTab {
    public CNGCreativeModeTab() {
        super("next_generation");
    }

    @Override
    public ItemStack makeIcon() {
        return new ItemStack(AllItems.EMPTY_BLAZE_BURNER.get());
    }
}
