package io.github.dovehome.create.next.generation;

import com.simibubi.create.AllCreativeModeTabs;
import com.simibubi.create.AllTags;
import com.simibubi.create.Create;
import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import com.simibubi.create.content.fluids.tank.FluidTankGenerator;
import com.simibubi.create.content.fluids.tank.FluidTankItem;
import com.simibubi.create.content.fluids.tank.FluidTankModel;
import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;
import io.github.dovehome.create.next.generation.block.LargeBasinBlock;
import io.github.dovehome.create.next.generation.block.LargeBasinGenerator;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.material.MaterialColor;

import static com.simibubi.create.foundation.data.TagGen.pickaxeOnly;
import static io.github.dovehome.create.next.generation.CreateNextGeneration.REGISTRATE;

public class CNGBlocks {

    static {
        REGISTRATE.creativeModeTab(() -> CreateNextGeneration.CREATIVE_MODE_TAB);
    }


    public static final BlockEntry<LargeBasinBlock> LARGE_BASIN_BLOCK =
            REGISTRATE.block("large_basin", LargeBasinBlock::new)
//                    .initialProperties(SharedProperties::copperMetal)
//                    .properties(p -> p.noOcclusion().color(MaterialColor.COLOR_PURPLE))
                    .transform(pickaxeOnly())
                    .tag(AllTags.AllBlockTags.SAFE_NBT.tag)
                    .blockstate(new LargeBasinGenerator()::generate)
//                    .onRegister(CreateRegistrate.blockModel(() -> FluidTankModel::creative))
                    .addLayer(() -> RenderType::cutoutMipped)
                    .item()
                    .properties(p -> p.rarity(Rarity.EPIC))
                    .model(AssetLookup.customBlockItemModel( "large_basin", "block_single"))
                    .build()
                    .register();


    public static void init() {
    }
}
