package io.github.dovehome.create.next.generation;

import com.simibubi.create.foundation.data.CreateRegistrate;
import io.github.dovehome.create.next.generation.blockies.CNGBlocks;
import io.github.dovehome.create.next.generation.blockies.tile.CNGBlockEntityTypes;
import io.github.dovehome.create.next.generation.config.CreateNextGenerationConfig;
import io.github.dovehome.create.next.generation.item.CNGCreativeModeTab;
import io.github.dovehome.create.next.generation.particles.CNGParticleTypes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CreateNextGeneration.MODID)
public class CreateNextGeneration {
    public static final String MODID = "createnextgeneration";
    public static final Logger logger = LoggerFactory.getLogger(MODID);
    public static final CreativeModeTab CREATIVE_MODE_TAB = new CNGCreativeModeTab();

    private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID);

    public static CreateRegistrate registrate() {
        return REGISTRATE;
    }

    public CreateNextGeneration() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);


        REGISTRATE.registerEventListeners(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CreateNextGenerationConfig.GENERAL_SPEC, "create-next-generation.toml");

        // 注册方块和 BlockEntity（使用 Registrate）
        CNGBlocks.register();
        CNGBlockEntityTypes.register();

        // 粒子效果仍然使用 DeferredRegister
        CNGParticleTypes.init();

        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> CreateNextGenerationClient::onCtorClient);
    }

    private void setup(final FMLCommonSetupEvent event) {
        logger.info("Initialization Create Next Generation Mod");
    }
}
