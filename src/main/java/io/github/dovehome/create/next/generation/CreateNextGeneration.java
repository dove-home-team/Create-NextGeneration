package io.github.dovehome.create.next.generation;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.api.behaviour.spouting.BlockSpoutingBehaviour;
import io.github.dovehome.create.next.generation.config.CreateNextGenerationConfig;
import io.github.dovehome.create.next.generation.fan.CNGFanProcessingTypes;
import io.github.dovehome.create.next.generation.item.CNGCreativeModeTabs;
import io.github.dovehome.create.next.generation.item.CNGItems;
import io.github.dovehome.create.next.generation.item.filter.SmartFilterGameTests;
import io.github.dovehome.create.next.generation.item.redstone.WirelessSignalFilterGameTests;
import io.github.dovehome.create.next.generation.item.filter.attribute.CNGItemAttributeTypes;
import io.github.dovehome.create.next.generation.network.CNGPackets;
import io.github.dovehome.create.next.generation.particles.CNGParticleTypes;
import io.github.dovehome.create.next.generation.recipe.FanProcessingGameTests;
import io.github.dovehome.create.next.generation.blockentity.FasterMechanicalPumpGameTests;
import io.github.dovehome.create.next.generation.blockentity.LargeBasinGameTests;
import io.github.dovehome.create.next.generation.blockentity.ItemVaultGameTests;
import io.github.dovehome.create.next.generation.blockentity.EntityDetectorGameTests;
import io.github.dovehome.create.next.generation.blockentity.PowerMoldingMachineGameTests;
import io.github.dovehome.create.next.generation.blockentity.behaviour.LargeBasinSpoutingBehaviour;
import io.github.dovehome.create.next.generation.blockies.tile.FluidVaultGameTests;
import io.github.dovehome.create.next.generation.recipe.AssemblySupportGameTests;
import io.github.dovehome.create.next.generation.recipe.CNGRecipeTypes;
import io.github.dovehome.create.next.generation.recipe.KubeJSRecipeSupportGameTests;
import io.github.dovehome.create.next.generation.recipe.CraftingRecipeGameTests;
import io.github.dovehome.create.next.generation.recipe.DepotRecipeGameTests;
import io.github.dovehome.create.next.generation.recipe.FluidTankRecipeGameTests;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CreateNextGeneration.MODID)
public class CreateNextGeneration {
    public static final String MODID = "createnextgeneration";
    public static final Logger logger = LoggerFactory.getLogger(MODID);

    private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID);

    public static CreateRegistrate registrate() {
        return REGISTRATE;
    }

    public CreateNextGeneration() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        
        modEventBus.addListener(this::setup);
        modEventBus.addListener(this::onRegister);
        modEventBus.addListener(this::registerGameTests);

        // Register creative mode tab
        CNGCreativeModeTabs.REGISTER.register(modEventBus);

        REGISTRATE.registerEventListeners(modEventBus);
        REGISTRATE.setCreativeTab(CNGCreativeModeTabs.NEXT_GENERATION_TAB);
        CNGRecipeTypes.register(modEventBus);
        CNGItems.register();
        CNGPackets.register();
        
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CreateNextGenerationConfig.GENERAL_SPEC, "create-next-generation.toml");

        // Load all Registrate holders so both root and blockies registrations are applied.
        CNGBlocks.init();
        CNGBlockEntityTypes.init();
        io.github.dovehome.create.next.generation.blockies.CNGBlocks.register();
        io.github.dovehome.create.next.generation.blockies.tile.CNGBlockEntityTypes.register();

        CNGParticleTypes.init(modEventBus);

        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> CreateNextGenerationClient::onCtorClient);
    }

    private void setup(final FMLCommonSetupEvent event) {
        logger.info("Initialization Create Next Generation Mod");
        event.enqueueWork(() -> {
            BlockSpoutingBehaviour.BY_BLOCK_ENTITY.register(
                CNGBlockEntityTypes.LARGE_BASIN.get(),
                LargeBasinSpoutingBehaviour.INSTANCE);
        });
    }

    private void onRegister(final RegisterEvent event) {
        CNGFanProcessingTypes.init();
        CNGItemAttributeTypes.init();
    }

    private void registerGameTests(final RegisterGameTestsEvent event) {
        event.register(LargeBasinGameTests.class);
        event.register(ItemVaultGameTests.class);
        event.register(FluidVaultGameTests.class);
        event.register(AssemblySupportGameTests.class);
        event.register(FanProcessingGameTests.class);
        event.register(DepotRecipeGameTests.class);
        event.register(FluidTankRecipeGameTests.class);
        event.register(KubeJSRecipeSupportGameTests.class);
        event.register(CraftingRecipeGameTests.class);
        event.register(SmartFilterGameTests.class);
        event.register(EntityDetectorGameTests.class);
        event.register(FasterMechanicalPumpGameTests.class);
        event.register(WirelessSignalFilterGameTests.class);
        event.register(PowerMoldingMachineGameTests.class);
    }
}
