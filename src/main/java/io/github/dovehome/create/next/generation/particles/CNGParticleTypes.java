package io.github.dovehome.create.next.generation.particles;

import net.minecraft.client.particle.FlameParticle;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static io.github.dovehome.create.next.generation.CreateNextGeneration.MODID;

public class CNGParticleTypes {

    private static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MODID);

    public static void init(IEventBus modEventBus) {
        PARTICLE_TYPES.register(modEventBus);
    }

    public static void registerFactory(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(HOT_HEATED_BURNER_FLAME.get(), FlameParticle.Provider::new);
        event.registerSpriteSet(OVERLOAD_BURNER_FLAME.get(), FlameParticle.Provider::new);
        event.registerSpriteSet(COLLAPSE_BURNER_FLAME.get(), FlameParticle.Provider::new);
        event.registerSpriteSet(GENTLY_BURNER_FLAME.get(), FlameParticle.Provider::new);
        event.registerSpriteSet(GHOST_BURNER_FLAME.get(), FlameParticle.Provider::new);
        event.registerSpriteSet(DRAGON_BREATH_BURNER_FLAME.get(), FlameParticle.Provider::new);
    }
    public static final RegistryObject<SimpleParticleType> HOT_HEATED_BURNER_FLAME = PARTICLE_TYPES.register("hot_heated_burner_flame", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> OVERLOAD_BURNER_FLAME = PARTICLE_TYPES.register("overload_burner_flame", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> COLLAPSE_BURNER_FLAME = PARTICLE_TYPES.register("collapse_burner_flame", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> GENTLY_BURNER_FLAME = PARTICLE_TYPES.register("gently_burner_flame", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> GHOST_BURNER_FLAME = PARTICLE_TYPES.register("ghost_burner_flame", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> DRAGON_BREATH_BURNER_FLAME = PARTICLE_TYPES.register("dragon_breath_burner_flame", () -> new SimpleParticleType(false));

}
