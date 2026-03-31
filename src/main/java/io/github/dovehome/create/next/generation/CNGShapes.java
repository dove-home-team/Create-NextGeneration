package io.github.dovehome.create.next.generation;

import com.simibubi.create.AllShapes;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CNGShapes {
    private static AllShapes.Builder shape(double x1, double y1, double z1, double x2, double y2, double z2) {
        return new AllShapes.Builder(Block.box(x1, y1, z1, x2, y2, z2));
    }

    public static final net.createmod.catnip.math.VoxelShaper
            BASIN_BLOCK_SHAPE_CORNER = shape(0, 2, 0, 16, 16, 16).erase(2, 2, 2, 16, 16, 16)
            .add(2, 0, 2, 16, 2, 16)
            .forDirectional(Direction.NORTH);
    public static final VoxelShaper
            BASIN_RAYTRACE_SHAPE_CORNER = shape(0, 2, 0, 16, 16, 16).add(2, 0, 2, 16, 2, 16)
            .forDirectional(Direction.NORTH);
    public static final VoxelShaper
            BASIN_COLLISION_SHAPE_CORNER = shape(0, 2, 0, 16, 13, 16).erase(2, 5, 2, 16, 16, 16)
            .add(2, 0, 2, 16, 2, 16)
            .forDirectional(Direction.NORTH);

    public static final VoxelShaper
            BASIN_BLOCK_SHAPE_SIDE = shape(0, 2, 0, 16, 16, 16).erase(2, 2, 0, 16, 16, 16)
            .add(2, 0, 0, 16, 2, 16)
            .forDirectional(Direction.WEST);
    public static final VoxelShaper
            BASIN_RAYTRACE_SHAPE_SIDE = shape(0, 2, 0, 16, 16, 16).add(2, 0, 2, 16, 2, 16)
            .forDirectional(Direction.WEST);
    public static final VoxelShaper
            BASIN_COLLISION_SHAPE_SIDE = shape(0, 2, 0, 16, 13, 16).erase(2, 5, 0, 16, 16, 16)
            .add(2, 0, 0, 16, 2, 16)
            .forDirectional(Direction.WEST);

    public static final VoxelShape
            BASIN_BLOCK_SHAPE_BOTTOM = shape(0, 0, 0, 16, 2, 16)
            .build();
    public static final VoxelShape
            BASIN_RAYTRACE_SHAPE_BOTTOM = shape(0, 0, 0, 16, 16, 16)
            .build();
    public static final VoxelShape
            BASIN_COLLISION_SHAPE_BOTTOM = shape(0, 0, 0, 16, 13, 16)
            .build();


}
