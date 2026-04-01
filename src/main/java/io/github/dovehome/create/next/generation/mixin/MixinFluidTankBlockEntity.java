package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import io.github.dovehome.create.next.generation.config.CreateNextGenerationConfig;
import io.github.dovehome.create.next.generation.recipe.FluidTankRecipeLogic;
import io.github.dovehome.create.next.generation.recipe.FluidTankRecipeProgress;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FluidTankBlockEntity.class, remap = false)
public class MixinFluidTankBlockEntity {
    @Unique
    private final FluidTankRecipeProgress creative$generation$fluidTankRecipeProgress = new FluidTankRecipeProgress();

    @Inject(method = "tick", at = @At("TAIL"))
    private void inject_tick(CallbackInfo ci) {
        FluidTankBlockEntity tank = (FluidTankBlockEntity) (Object) this;
        if (tank.getLevel() == null || tank.getLevel().isClientSide) {
            return;
        }

        FluidTankBlockEntity controller = tank.getControllerBE();
        if (controller == null || controller != tank) {
            return;
        }

        boolean changed = FluidTankRecipeLogic.tick(controller, creative$generation$fluidTankRecipeProgress,
            CreateNextGenerationConfig.fluidTankRecipeRate());
        if (changed) {
            controller.setChanged();
        }
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void inject_read(CompoundTag compound, boolean clientPacket, CallbackInfo ci) {
        if (compound.contains("CNGFluidTankRecipe")) {
            creative$generation$fluidTankRecipeProgress.read(compound.getCompound("CNGFluidTankRecipe"));
        } else {
            creative$generation$fluidTankRecipeProgress.reset();
        }
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void inject_write(CompoundTag compound, boolean clientPacket, CallbackInfo ci) {
        if (creative$generation$fluidTankRecipeProgress.isTracking()) {
            compound.put("CNGFluidTankRecipe", creative$generation$fluidTankRecipeProgress.write());
        }
    }
}