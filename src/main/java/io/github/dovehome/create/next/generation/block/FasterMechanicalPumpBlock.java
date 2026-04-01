package io.github.dovehome.create.next.generation.block;

import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import io.github.dovehome.create.next.generation.CNGBlockEntityTypes;
import io.github.dovehome.create.next.generation.blockentity.FasterMechanicalPumpBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class FasterMechanicalPumpBlock extends PumpBlock {
    public FasterMechanicalPumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<PumpBlockEntity> getBlockEntityClass() {
        return (Class<PumpBlockEntity>) (Class<?>) FasterMechanicalPumpBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FasterMechanicalPumpBlockEntity> getBlockEntityType() {
        return CNGBlockEntityTypes.FASTER_MECHANICAL_PUMP.get();
    }
}