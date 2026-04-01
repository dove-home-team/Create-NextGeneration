package io.github.dovehome.create.next.generation.config;


import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

public class CreateNextGenerationConfig {
    public static final ForgeConfigSpec GENERAL_SPEC;
    public static ForgeConfigSpec.IntValue FLUID_TANK_RECIPE_RATE;


    static {
        ForgeConfigSpec.Builder configBuilder = new ForgeConfigSpec.Builder();
        setupConfig(configBuilder);
        GENERAL_SPEC = configBuilder.build();
    }

    private static boolean isValidItem(Object obj) {
        String item = obj.toString();
        if (!ResourceLocation.isValidResourceLocation(item)) {
            return false;
        }
        return ForgeRegistries.ITEMS.containsKey(new ResourceLocation(item));
    }

    private static void setupConfig(ForgeConfigSpec.Builder builder) {
        builder.push("recipes");
        builder.push("fluidTank");
        FLUID_TANK_RECIPE_RATE = builder
            .comment("Millibuckets converted per tick for fluid tank recipes.")
            .defineInRange("rate", 50, 1, Integer.MAX_VALUE);
        builder.pop();
        builder.pop();
    }

    public static int fluidTankRecipeRate() {
        return FLUID_TANK_RECIPE_RATE.get();
    }
}
