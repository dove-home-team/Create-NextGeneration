package io.github.dovehome.create.next.generation.blockies;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.AssetLookup;
import com.tterrag.registrate.util.entry.BlockEntry;
import io.github.dovehome.create.next.generation.CreateNextGeneration;

public class CNGBlocks {
    private static final CreateRegistrate REGISTRATE = CreateNextGeneration.registrate();

    public static final BlockEntry<FluidVaultBlock> FLUID_VAULT = REGISTRATE
        .block("fluid_vault", FluidVaultBlock::new)
        .blockstate(new FluidVaultGenerator()::generate)
        .onRegister(CreateRegistrate.connectedTextures(FluidVaultCTBehaviour::new))
        .item(FluidVaultItem::new)
        .model(AssetLookup.customBlockItemModel("_"))
        .build()
        .register();

    public static void register() {}
}
