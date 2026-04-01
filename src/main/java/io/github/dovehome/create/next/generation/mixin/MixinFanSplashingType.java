package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.SplashingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.recipe.RecipeApplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(value = AllFanProcessingTypes.SplashingType.class, remap = false)
public abstract class MixinFanSplashingType {
    @Inject(method = "canProcess", at = @At("HEAD"), cancellable = true)
    private void inject_canProcess(ItemStack stack, Level level, CallbackInfoReturnable<Boolean> cir) {
        SplashingRecipe.SplashingWrapper wrapper = new SplashingRecipe.SplashingWrapper();
        wrapper.setItem(0, stack);
        if (SequencedAssemblyRecipe.getRecipe(level, wrapper, AllRecipeTypes.SPLASHING.getType(), SplashingRecipe.class).isPresent()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "process", at = @At("HEAD"), cancellable = true)
    private void inject_process(ItemStack stack, Level level, CallbackInfoReturnable<List<ItemStack>> cir) {
        SplashingRecipe.SplashingWrapper wrapper = new SplashingRecipe.SplashingWrapper();
        wrapper.setItem(0, stack);
        Optional<SplashingRecipe> recipe = SequencedAssemblyRecipe.getRecipe(level, wrapper,
            AllRecipeTypes.SPLASHING.getType(), SplashingRecipe.class);
        if (recipe.isPresent()) {
            cir.setReturnValue(RecipeApplier.applyRecipeOn(level, stack, recipe.get(), true));
        }
    }
}