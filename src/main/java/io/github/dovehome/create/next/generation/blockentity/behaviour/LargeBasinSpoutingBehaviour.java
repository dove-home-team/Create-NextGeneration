package io.github.dovehome.create.next.generation.blockentity.behaviour;

import com.simibubi.create.api.behaviour.spouting.BlockSpoutingBehaviour;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import io.github.dovehome.create.next.generation.blockentity.LargeBasinBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fluids.FluidStack;

public enum LargeBasinSpoutingBehaviour implements BlockSpoutingBehaviour {
    INSTANCE;

    @Override
    public int fillBlock(Level level, BlockPos pos, SpoutBlockEntity spout, FluidStack availableFluid, boolean simulate) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof LargeBasinBlockEntity basin)) {
            return 0;
        }

        return basin.fillFromSpout(availableFluid, simulate);
    }
}