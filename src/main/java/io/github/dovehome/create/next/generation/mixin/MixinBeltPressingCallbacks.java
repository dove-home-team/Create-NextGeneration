package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.press.BeltPressingCallbacks;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import com.simibubi.create.content.kinetics.press.PressingBehaviour.Mode;
import io.github.dovehome.create.next.generation.recipe.DepotRecipe;
import io.github.dovehome.create.next.generation.recipe.DepotRecipeLogic;
import io.github.dovehome.create.next.generation.recipe.DepotRecipeLogic.DepotProcessOutput;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BeltPressingCallbacks.class, remap = false)
public abstract class MixinBeltPressingCallbacks {
    @Inject(method = "onItemReceived", at = @At("HEAD"), cancellable = true)
    private static void inject_onItemReceived(TransportedItemStack transported,
                                              TransportedItemStackHandlerBehaviour handler,
                                              PressingBehaviour behaviour,
                                              CallbackInfoReturnable<ProcessingResult> cir) {
        if (behaviour.specifics.getKineticSpeed() == 0 || behaviour.running) {
            return;
        }

        DepotRecipe recipe = DepotRecipeLogic.findMatchingRecipe(handler.blockEntity, transported.stack);
        if (recipe == null) {
            return;
        }

        behaviour.start(Mode.BELT);
        cir.setReturnValue(ProcessingResult.HOLD);
    }

    @Inject(method = "whenItemHeld", at = @At("HEAD"), cancellable = true)
    private static void inject_whenItemHeld(TransportedItemStack transported,
                                            TransportedItemStackHandlerBehaviour handler,
                                            PressingBehaviour behaviour,
                                            CallbackInfoReturnable<ProcessingResult> cir) {
        if (behaviour.specifics.getKineticSpeed() == 0 || !behaviour.running
            || behaviour.runningTicks != PressingBehaviour.CYCLE / 2) {
            return;
        }

        DepotRecipe recipe = DepotRecipeLogic.findMatchingRecipe(handler.blockEntity, transported.stack);
        if (recipe == null || handler.blockEntity == null || handler.blockEntity.getLevel() == null) {
            return;
        }

        behaviour.particleItems.clear();
        behaviour.particleItems.add(transported.stack);

        DepotProcessOutput processOutput = DepotRecipeLogic.processTransportedItem(handler.blockEntity.getLevel(),
            transported, recipe, behaviour.specifics.canProcessInBulk());
        if (!processOutput.transportedResult().doesNothing()) {
            awardFirstCreatedItem(behaviour, processOutput.createdOutputs());
            handler.handleProcessingOnItem(transported, processOutput.transportedResult());
        }

        behaviour.blockEntity.sendData();
        cir.setReturnValue(ProcessingResult.HOLD);
    }

    private static void awardFirstCreatedItem(PressingBehaviour behaviour, java.util.List<ItemStack> createdOutputs) {
        if (!(behaviour.specifics instanceof MechanicalPressBlockEntity press)) {
            return;
        }

        for (ItemStack created : createdOutputs) {
            if (!created.isEmpty()) {
                press.onItemPressed(created);
                return;
            }
        }
    }
}