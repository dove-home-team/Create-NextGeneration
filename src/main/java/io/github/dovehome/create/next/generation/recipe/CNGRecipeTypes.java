package io.github.dovehome.create.next.generation.recipe;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder.ProcessingRecipeFactory;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeSerializer;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.recipe.fan.BlazingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.DryingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.FreezingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.LingeringRecipe;
import net.createmod.catnip.lang.Lang;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public enum CNGRecipeTypes implements IRecipeTypeInfo {
    DEPOT(DepotRecipe::new),
    FLUID_TANK(FluidTankRecipe::new),
    DRYING(DryingRecipe::new),
    FREEZING(FreezingRecipe::new),
    BLAZING(BlazingRecipe::new),
    LINGERING(LingeringRecipe::new),
    POWER_MOLDING(PowerMoldingRecipe::new);

    private final ResourceLocation id;
    private final RegistryObject<RecipeSerializer<?>> serializerObject;
    private final RegistryObject<RecipeType<?>> typeObject;

    @SuppressWarnings({"rawtypes", "unchecked"})
    CNGRecipeTypes(ProcessingRecipeFactory<?> processingFactory) {
        String name = Lang.asId(name());
        id = new ResourceLocation(CreateNextGeneration.MODID, name);
        serializerObject = Registers.SERIALIZER_REGISTER.register(name,
            () -> new ProcessingRecipeSerializer((ProcessingRecipeFactory) processingFactory));
        typeObject = Registers.TYPE_REGISTER.register(name, () -> RecipeType.simple(id));
    }

    public static void register(IEventBus modEventBus) {
        Registers.SERIALIZER_REGISTER.register(modEventBus);
        Registers.TYPE_REGISTER.register(modEventBus);
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends RecipeSerializer<?>> T getSerializer() {
        return (T) serializerObject.get();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends RecipeType<?>> T getType() {
        return (T) typeObject.get();
    }

    private static class Registers {
        private static final DeferredRegister<RecipeSerializer<?>> SERIALIZER_REGISTER =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CreateNextGeneration.MODID);
        private static final DeferredRegister<RecipeType<?>> TYPE_REGISTER =
            DeferredRegister.create(Registries.RECIPE_TYPE, CreateNextGeneration.MODID);
    }
}