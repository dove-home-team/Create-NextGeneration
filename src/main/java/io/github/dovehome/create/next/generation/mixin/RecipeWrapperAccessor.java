package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.foundation.item.SmartInventory;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(value = RecipeWrapper.class, remap = false)
public interface RecipeWrapperAccessor {

    @Accessor
    IItemHandlerModifiable getInv();
}
