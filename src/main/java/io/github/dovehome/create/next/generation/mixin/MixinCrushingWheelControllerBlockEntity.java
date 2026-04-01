package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(value = CrushingWheelControllerBlockEntity.class, remap = false)
public abstract class MixinCrushingWheelControllerBlockEntity {
    @Shadow
    private RecipeWrapper wrapper;

    @Inject(method = "findRecipe", at = @At("HEAD"), cancellable = true)
    private void inject_findRecipe(CallbackInfoReturnable<Optional<ProcessingRecipe<RecipeWrapper>>> cir) {
        CrushingWheelControllerBlockEntity crusher = (CrushingWheelControllerBlockEntity) (Object) this;
        Optional<CrushingRecipe> assemblyRecipe = SequencedAssemblyRecipe.getRecipe(crusher.getLevel(), wrapper,
            AllRecipeTypes.CRUSHING.getType(), CrushingRecipe.class);
        if (assemblyRecipe.isPresent()) {
            cir.setReturnValue(Optional.of(assemblyRecipe.get()));
        }
    }
}