package io.github.dovehome.create.next.generation.blockies.tile;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.blockies.CNGBlocks;

public class CNGBlockEntityTypes {
    private static final CreateRegistrate REGISTRATE = CreateNextGeneration.registrate();

    public static final BlockEntityEntry<FluidVaultBlockEntity> FLUID_VAULT = REGISTRATE
        .blockEntity("fluid_vault", FluidVaultBlockEntity::new)
        .validBlocks(CNGBlocks.FLUID_VAULT)
        .register();

    public static void register() {}
}
