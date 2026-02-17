package io.github.dovehome.create.next.generation.blockies;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import io.github.dovehome.create.next.generation.blockies.tile.CNGBlockEntityTypes;
import io.github.dovehome.create.next.generation.blockies.tile.FluidVaultBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class FluidVaultBlock extends Block implements IWrenchable, IBE<FluidVaultBlockEntity> {

    public FluidVaultBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public Class<FluidVaultBlockEntity> getBlockEntityClass() {
        return FluidVaultBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FluidVaultBlockEntity> getBlockEntityType() {
        return CNGBlockEntityTypes.FLUID_VAULT.get();
    }
}
