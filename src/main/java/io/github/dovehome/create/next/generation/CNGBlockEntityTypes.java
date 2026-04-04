package io.github.dovehome.create.next.generation;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.fluids.pump.PumpRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.press.MechanicalPressRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import io.github.dovehome.create.next.generation.client.EntityDetectorRenderer;
import io.github.dovehome.create.next.generation.blockentity.EntityDetectorBlockEntity;
import io.github.dovehome.create.next.generation.blockentity.FasterMechanicalPumpBlockEntity;
import io.github.dovehome.create.next.generation.blockentity.LargeBasinBlockEntity;
import io.github.dovehome.create.next.generation.blockentity.PowerMoldingMachineBlockEntity;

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
            .renderer(() -> EntityDetectorRenderer::new)
            .register();

            public static final BlockEntityEntry<FasterMechanicalPumpBlockEntity> FASTER_MECHANICAL_PUMP = registrate()
                .blockEntity("faster_mechanical_pump", FasterMechanicalPumpBlockEntity::new)
                .visual(() -> SingleAxisRotatingVisual.ofZ(AllPartialModels.MECHANICAL_PUMP_COG))
                .validBlocks(CNGBlocks.FASTER_MECHANICAL_PUMP)
                .renderer(() -> PumpRenderer::new)
                .register();

            public static final BlockEntityEntry<PowerMoldingMachineBlockEntity> POWER_MOLDING_MACHINE = registrate()
                .blockEntity("power_molding_machine", PowerMoldingMachineBlockEntity::new)
                .validBlocks(CNGBlocks.POWER_MOLDING_MACHINE)
                .renderer(() -> MechanicalPressRenderer::new)
                .register();

    public static void init() {

    }
}
