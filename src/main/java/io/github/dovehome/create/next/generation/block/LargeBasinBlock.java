package io.github.dovehome.create.next.generation.block;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllShapes;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.utility.Lang;
import io.github.dovehome.create.next.generation.CNGBlockEntityTypes;
import io.github.dovehome.create.next.generation.CNGShapes;
import io.github.dovehome.create.next.generation.block.tile.LargeBasinBlockEntity;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;


public class LargeBasinBlock  extends Block implements IBE<LargeBasinBlockEntity>, IWrenchable {
    public LargeBasinBlock(Properties pProperties) {
        super(pProperties);

        registerDefaultState(defaultBlockState().setValue(FACING, Direction.DOWN).setValue(SHAPE, Shape.SINGLE).setValue(EXPORT, false));
    }

    public enum Shape implements StringRepresentable {
        CORNER_1,
        CORNER_2,
        SIDE,
        BOTTOM,
        SINGLE;

        @Override
        @NotNull
        public String getSerializedName() {
            return Lang.asId(name());
        }
    }


    public static final BooleanProperty EXPORT = BooleanProperty.create("export");
    public static final DirectionProperty FACING = BlockStateProperties.FACING_HOPPER;
    public static final EnumProperty<Shape> SHAPE = EnumProperty.create("shape", Shape.class);

    @Override
    public Class<LargeBasinBlockEntity> getBlockEntityClass() {
        return LargeBasinBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends LargeBasinBlockEntity> getBlockEntityType() {
        return CNGBlockEntityTypes.LARGE_BASIN.get();
    }



    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return IWrenchable.super.onWrenched(state, context);
    }


    @Override
    public VoxelShape getInteractionShape(BlockState state, BlockGetter worldIn, BlockPos pos) {
        Direction direction = state.getValue(FACING);
        switch (state.getValue(SHAPE)) {
            case BOTTOM:
                return CNGShapes.BASIN_RAYTRACE_SHAPE_BOTTOM;
            case SIDE:
                return CNGShapes.BASIN_RAYTRACE_SHAPE_SIDE.get(direction);
            case CORNER_1:
            case CORNER_2:
                return CNGShapes.BASIN_RAYTRACE_SHAPE_CORNER.get(direction);
            default:
                return AllShapes.BASIN_BLOCK_SHAPE;
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        switch (state.getValue(SHAPE)) {
            case BOTTOM:
                return CNGShapes.BASIN_BLOCK_SHAPE_BOTTOM;
            case SIDE:
                return CNGShapes.BASIN_BLOCK_SHAPE_SIDE.get(direction);
            case CORNER_1:
            case CORNER_2:
                return CNGShapes.BASIN_BLOCK_SHAPE_CORNER.get(direction);
            default:
                return AllShapes.BASIN_BLOCK_SHAPE;
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext ctx) {
        if (ctx instanceof EntityCollisionContext && ((EntityCollisionContext) ctx).getEntity() instanceof ItemEntity)
        {
            Direction direction = state.getValue(FACING);
            switch (state.getValue(SHAPE)) {
                case BOTTOM:
                    return CNGShapes.BASIN_COLLISION_SHAPE_BOTTOM;
                case SIDE:
                    return CNGShapes.BASIN_COLLISION_SHAPE_SIDE.get(direction);
                case CORNER_1:
                case CORNER_2:
                    return CNGShapes.BASIN_BLOCK_SHAPE_CORNER.get(direction);
                default:
                    return AllShapes.BASIN_COLLISION_SHAPE;
            }
        }
        return getShape(state, reader, pos, ctx);
    }


    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState blockState, Level worldIn, BlockPos pos) {
//        return getBlockEntityOptional(worldIn, pos).map(BasinBlockEntity::getInputInventory)
//                .map(ItemHelper::calcRedstoneFromInventory)
//                .orElse(0);
        return 0;
    }


    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
            BlockEntity be = world.getBlockEntity(pos);
            if (!(be instanceof LargeBasinBlockEntity tankBE))
                return;
            world.removeBlockEntity(pos);
            ConnectivityHandler.splitMulti(tankBE);
        }
    }


    @Override
    public boolean isPathfindable(BlockState state, BlockGetter reader, BlockPos pos, PathComputationType type) {
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING, SHAPE, EXPORT);
    }

    @Override
    public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean moved) {
        if (oldState.getBlock() == state.getBlock())
            return;
        if (moved)
            return;
        this.withBlockEntityDo(world, pos, LargeBasinBlockEntity::updateConnectivity);
    }

}
