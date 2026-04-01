package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import io.github.dovehome.create.next.generation.config.CreateNextGenerationConfig;
import io.github.dovehome.create.next.generation.inventory.ItemVaultInfiniteExtractionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemVaultBlockEntity.class, remap = false)
public class MixinItemVaultBlockEntity {
    @Unique
    private LazyOptional<IItemHandler> creative$generation$infiniteItemCapability = LazyOptional.empty();

    @Inject(method = "getCapability", at = @At("RETURN"), cancellable = true)
    private <T> void inject_getCapability(Capability<T> capability, Direction side,
                                          CallbackInfoReturnable<LazyOptional<T>> cir) {
        if (capability != ForgeCapabilities.ITEM_HANDLER || !CreateNextGenerationConfig.itemVaultInfiniteExtractionEnabled()) {
            return;
        }

        ItemVaultBlockEntity vault = (ItemVaultBlockEntity) (Object) this;
        ItemVaultBlockEntity controller = vault.getControllerBE();
        if (controller == null) {
            return;
        }

        if (controller != vault) {
            cir.setReturnValue(controller.getCapability(capability, side));
            return;
        }

        if (!creative$generation$infiniteItemCapability.isPresent()) {
            LazyOptional<IItemHandler> originalCapability = cir.getReturnValue().cast();
            creative$generation$infiniteItemCapability = originalCapability.lazyMap(handler -> {
                if (handler instanceof IItemHandlerModifiable modifiable) {
                    return (IItemHandler) new ItemVaultInfiniteExtractionHandler(modifiable);
                }
                return handler;
            });
        }

        cir.setReturnValue(creative$generation$infiniteItemCapability.cast());
    }

    @Inject(method = "setController", at = @At("HEAD"))
    private void inject_setController(BlockPos controller, CallbackInfo ci) {
        creative$generation$invalidateInfiniteItemCapability();
    }

    @Inject(method = "removeController", at = @At("HEAD"))
    private void inject_removeController(boolean keepContents, CallbackInfo ci) {
        creative$generation$invalidateInfiniteItemCapability();
    }

    @Inject(method = "notifyMultiUpdated", at = @At("HEAD"))
    private void inject_notifyMultiUpdated(CallbackInfo ci) {
        creative$generation$invalidateInfiniteItemCapability();
    }

    @Unique
    private void creative$generation$invalidateInfiniteItemCapability() {
        if (creative$generation$infiniteItemCapability.isPresent()) {
            creative$generation$infiniteItemCapability.invalidate();
        }
        creative$generation$infiniteItemCapability = LazyOptional.empty();
    }
}