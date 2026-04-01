package io.github.dovehome.create.next.generation;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import io.github.dovehome.create.next.generation.blockentity.EntityDetectorBlockEntity;
import io.github.dovehome.create.next.generation.blockentity.LargeBasinBlockEntity;

import static io.github.dovehome.create.next.generation.CreateNextGeneration.registrate;

public class CNGBlockEntityTypes {


    public static final BlockEntityEntry<LargeBasinBlockEntity> LARGE_BASIN = registrate()
            .blockEntity("large_basin", LargeBasinBlockEntity::new)
            .validBlocks(CNGBlocks.LARGE_BASIN_BLOCK)
//            .renderer(() -> BasinRenderer::new)
            .register();

        public static final BlockEntityEntry<EntityDetectorBlockEntity> ENTITY_DETECTOR = registrate()
            .blockEntity("entity_detector", EntityDetectorBlockEntity::new)
            .validBlocks(CNGBlocks.ENTITY_DETECTOR_BLOCK)
            .register();

    public static void init() {

    }
}
