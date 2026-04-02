package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.content.redstone.link.RedstoneLinkBlock;
import io.github.dovehome.create.next.generation.item.CNGItems;
import io.github.dovehome.create.next.generation.redstone.IWirelessSignalFilterLink;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RedstoneLinkBlock.class, remap = false)
public class MixinRedstoneLinkBlock {
    @Inject(method = "onRemove", at = @At("HEAD"))
    private void createnextgeneration$dropWirelessSignalFilter(BlockState state, Level level, BlockPos pos,
                                                               BlockState newState, boolean movedByPiston,
                                                               CallbackInfo ci) {
        if (level.isClientSide || state.getBlock() == newState.getBlock()) {
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof IWirelessSignalFilterLink target) || !target.cng$hasWirelessSignalFilter()) {
            return;
        }

        Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
            CNGItems.WIRELESS_SIGNAL_FILTER.asStack());
    }
}