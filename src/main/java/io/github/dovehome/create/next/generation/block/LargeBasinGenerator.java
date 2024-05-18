package io.github.dovehome.create.next.generation.block;

import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.SpecialBlockStateGen;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import io.github.dovehome.create.next.generation.block.tile.LargeBasinBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.generators.ModelFile;

public class LargeBasinGenerator extends SpecialBlockStateGen {


    public LargeBasinGenerator() {
    }


    @Override
    protected int getXRotation(BlockState state) {
        return 0;
    }

    @Override
    protected int getYRotation(BlockState state) {
        Direction direction = state.getValue(LargeBasinBlock.FACING).getOpposite();
        return direction.get2DDataValue() * 90;
    }

    @Override
    public <T extends Block> ModelFile getModel(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov,
                                                BlockState state) {
        Boolean export = state.getValue(LargeBasinBlock.EXPORT);
        LargeBasinBlock.Shape shape = state.getValue(LargeBasinBlock.SHAPE);

        String modelName = "single";

        if (shape == LargeBasinBlock.Shape.CORNER_1) {
            modelName = "corner_1";
        } else if (shape == LargeBasinBlock.Shape.CORNER_2) {
            modelName = "corner_2";
        } else if (shape == LargeBasinBlock.Shape.SIDE) {
            modelName = "side";
        } else if (shape == LargeBasinBlock.Shape.BOTTOM) {
            modelName = "bottom";
        }

        return AssetLookup.partialBaseModel(ctx, prov, modelName);
    }

}
