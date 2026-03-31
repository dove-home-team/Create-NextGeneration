package io.github.dovehome.create.next.generation.mixin;


import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinOperatingBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import io.github.dovehome.create.next.generation.blockentity.LargeBasinBlockEntity;
import io.github.dovehome.create.next.generation.blockentity.LargeBasinRecipeSelection;
import io.github.dovehome.create.next.generation.data.HeatLevelEx;
import io.github.dovehome.create.next.generation.utility.IBasinBlockEntityExt;
import io.github.dovehome.create.next.generation.utility.IBlazeBurnerBlockEntityExt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

@Mixin(value = BasinOperatingBlockEntity.class, remap = false)
public abstract class MixinBasinOperatingBlockEntity extends KineticBlockEntity {

    private MixinBasinOperatingBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    @Shadow
    protected abstract Optional<BasinBlockEntity> getBasin();

    @Inject(method = "applyBasinRecipe", at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/processing/basin/BasinOperatingBlockEntity;getProcessedRecipeTrigger()Ljava/util/Optional;"))

    private void inject_applyBasinRecipe_apply(CallbackInfo ci) {
        BasinBlockEntity basin = getBasin().orElseThrow();
        BlazeBurnerBlock.HeatLevel heatLevel = BasinBlockEntity.getHeatLevelOf(basin.getLevel()
                .getBlockState(basin.getBlockPos()
                        .below(1)));

        if (heatLevel == HeatLevelEx.COLLAPSE) {
            if (basin instanceof IBasinBlockEntityExt basinExt) {
                basinExt.breakBasin();
            }
        } else if (heatLevel == HeatLevelEx.DRAGON_BREATH) {
            if (level == null)
                return;
            BlockEntity burnerBE = level.getBlockEntity(basin.getBlockPos().below(1));
            if (!(burnerBE instanceof IBlazeBurnerBlockEntityExt burnerExt))
                return;
            burnerExt.create$generation$consumeFuel();
        }

    }

    @Inject(method = "getMatchingRecipes", at = @At("RETURN"), cancellable = true)
    private void inject_getMatchingRecipes(CallbackInfoReturnable<List<Recipe<?>>> cir) {
        BasinBlockEntity basin = getBasin().orElse(null);
        if (!(basin instanceof LargeBasinBlockEntity)) {
            return;
        }

        List<Recipe<?>> prioritizedRecipes = LargeBasinRecipeSelection.prioritizePureFluidRecipes(cir.getReturnValue());
        if (!((Object) this instanceof MechanicalMixerBlockEntity mixer)) {
            cir.setReturnValue(prioritizedRecipes);
            return;
        }

        LargeBasinBlockEntity controller = ((LargeBasinBlockEntity) basin).getControllerBE();
        if (controller == null || controller.getWidth() <= 1 || prioritizedRecipes.size() <= 1
                || LargeBasinRecipeSelection.hasFilterSet(controller)) {
            cir.setReturnValue(prioritizedRecipes);
            return;
        }

        List<BlockPos> mixerPositions = LargeBasinRecipeSelection.findMixerPositions(mixer.getLevel(), controller);
        int mixerIndex = LargeBasinRecipeSelection.getMixerIndex(mixerPositions, mixer.getBlockPos());
        if (mixerPositions.size() <= 1 || mixerIndex < 0) {
            cir.setReturnValue(prioritizedRecipes);
            return;
        }

        cir.setReturnValue(LargeBasinRecipeSelection.distributeRecipesForMixer(prioritizedRecipes, mixerIndex));
    }

}
