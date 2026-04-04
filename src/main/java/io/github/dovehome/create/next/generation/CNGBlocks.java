package io.github.dovehome.create.next.generation;

import com.simibubi.create.AllTags;
import com.simibubi.create.foundation.data.AssetLookup;
import com.tterrag.registrate.util.entry.BlockEntry;
import io.github.dovehome.create.next.generation.block.EntityDetectorBlock;
import io.github.dovehome.create.next.generation.block.EntityDetectorGenerator;
import io.github.dovehome.create.next.generation.block.FasterMechanicalPumpBlock;
import io.github.dovehome.create.next.generation.block.FasterMechanicalPumpGenerator;
import io.github.dovehome.create.next.generation.block.LargeBasinBlock;
import io.github.dovehome.create.next.generation.block.LargeBasinGenerator;
import io.github.dovehome.create.next.generation.block.PowerMoldingMachineBlock;
import io.github.dovehome.create.next.generation.block.PowerMoldingMachineGenerator;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.Rarity;

import static com.simibubi.create.foundation.data.TagGen.pickaxeOnly;

public class CNGBlocks {

    public static final BlockEntry<LargeBasinBlock> LARGE_BASIN_BLOCK =
            CreateNextGeneration.registrate().block("large_basin", LargeBasinBlock::new)
                    .transform(pickaxeOnly())
                    .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
                    .blockstate(new LargeBasinGenerator()::generate)
                    .addLayer(() -> RenderType::cutoutMipped)
                    .item()
                    .properties(p -> p.rarity(Rarity.EPIC))
                    .model(AssetLookup.customBlockItemModel("large_basin", "block_single"))
                    .build()
                    .register();

    public static final BlockEntry<EntityDetectorBlock> ENTITY_DETECTOR_BLOCK =
            CreateNextGeneration.registrate().block("entity_detector", EntityDetectorBlock::new)
                    .transform(pickaxeOnly())
                    .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
                    .properties(p -> p.strength(3.0f))
                    .blockstate(new EntityDetectorGenerator()::generate)
                    .item()
                    .model(AssetLookup.customBlockItemModel("_"))
                    .build()
                    .register();

    public static final BlockEntry<FasterMechanicalPumpBlock> FASTER_MECHANICAL_PUMP =
            CreateNextGeneration.registrate().block("faster_mechanical_pump", FasterMechanicalPumpBlock::new)
                    .transform(pickaxeOnly())
                    .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
                    .properties(p -> p.strength(3.0f))
                    .blockstate(new FasterMechanicalPumpGenerator()::generate)
                    .item()
                    .model(AssetLookup.customBlockItemModel("_"))
                    .build()
                    .register();

    public static final BlockEntry<PowerMoldingMachineBlock> POWER_MOLDING_MACHINE =
            CreateNextGeneration.registrate().block("power_molding_machine", PowerMoldingMachineBlock::new)
                    .transform(pickaxeOnly())
                    .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
                    .properties(p -> p.strength(3.5f))
                    .blockstate(new PowerMoldingMachineGenerator()::generate)
                    .item()
                    .model(AssetLookup.customBlockItemModel("_"))
                    .build()
                    .register();


    public static void init() {
    }
}
