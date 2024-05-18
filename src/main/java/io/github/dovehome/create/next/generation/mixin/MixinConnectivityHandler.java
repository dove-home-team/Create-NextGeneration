package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(value = ConnectivityHandler.class, remap = false)
public class MixinConnectivityHandler {
    @Redirect(method = "tryToFormNewMultiOfWidth", at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/foundation/blockEntity/IMultiBlockEntityContainer;getMaxLength(Lnet/minecraft/core/Direction$Axis;I)I", ordinal = 1))
    private static int redirect_tryToFormNewMultiOfWidth_getMaxLength(IMultiBlockEntityContainer instance, Direction.Axis axis, int i) {
        return instance.getMaxLength(axis, i) + 1;
    }
}
