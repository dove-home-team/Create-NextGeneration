package io.github.dovehome.create.next.generation;

import io.github.dovehome.create.next.generation.client.CNGPartialModels;
import io.github.dovehome.create.next.generation.client.CNGSpriteShifts;
import io.github.dovehome.create.next.generation.client.EntityDetectorRangeDisplay;
import io.github.dovehome.create.next.generation.particles.CNGParticleTypes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public class CreateNextGenerationClient {

    public static void onCtorClient() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(CreateNextGenerationClient::clientSetup);
        modEventBus.addListener(CNGParticleTypes::registerFactory);
        MinecraftForge.EVENT_BUS.addListener(CreateNextGenerationClient::onClientTick);
        CNGPartialModels.init();
        CNGSpriteShifts.init();
    }

    private static void clientSetup(final FMLClientSetupEvent event) {
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        EntityDetectorRangeDisplay.tick();
    }

}
