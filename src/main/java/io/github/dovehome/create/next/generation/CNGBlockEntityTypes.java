package io.github.dovehome.create.next.generation;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRenderer;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import io.github.dovehome.create.next.generation.block.tile.LargeBasinBlockEntity;

import static com.simibubi.create.Create.REGISTRATE;

public class CNGBlockEntityTypes {


    public static final BlockEntityEntry<LargeBasinBlockEntity> LARGE_BASIN = REGISTRATE
            .blockEntity("large_basin", LargeBasinBlockEntity::new)
            .validBlocks(CNGBlocks.LARGE_BASIN_BLOCK)
//            .renderer(() -> BasinRenderer::new)
            .register();

    public static void init() {

    }
}
