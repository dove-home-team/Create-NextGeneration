package io.github.dovehome.create.next.generation.block;

import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.SpecialBlockStateGen;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.generators.ModelFile;

import static com.simibubi.create.content.kinetics.base.DirectionalKineticBlock.FACING;

public class FasterMechanicalPumpGenerator extends SpecialBlockStateGen {
    @Override
    protected int getXRotation(BlockState state) {
        Direction facing = state.getValue(FACING);
        if (facing == Direction.DOWN) {
            return 180;
        }
        return facing.getAxis().isVertical() ? 0 : 90;
    }

    @Override
    protected int getYRotation(BlockState state) {
        Direction facing = state.getValue(FACING);
        return facing.getAxis().isVertical() ? 0 : horizontalAngle(facing.getOpposite());
    }

    @Override
    public <T extends Block> ModelFile getModel(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov,
                                                BlockState state) {
        return AssetLookup.standardModel(ctx, prov);
    }
}