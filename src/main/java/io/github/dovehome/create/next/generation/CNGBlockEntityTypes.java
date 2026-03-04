package io.github.dovehome.create.next.generation;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import io.github.dovehome.create.next.generation.blockentity.LargeBasinBlockEntity;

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
