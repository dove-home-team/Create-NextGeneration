package io.github.dovehome.create.next.generation.config;


import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class CreateNextGenerationConfig {
    public static final ForgeConfigSpec GENERAL_SPEC;
    public static ForgeConfigSpec.IntValue FLUID_TANK_RECIPE_RATE;
    public static ForgeConfigSpec.IntValue FLUID_VAULT_INFINITE_THRESHOLD_BUCKETS;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> FLUID_VAULT_INFINITE_FLUIDS;
    public static ForgeConfigSpec.BooleanValue ITEM_VAULT_INFINITE_EXTRACTION_ENABLED;
    public static ForgeConfigSpec.IntValue FASTER_MECHANICAL_PUMP_SPEED_MULTIPLIER;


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

    private static boolean isValidFluid(Object obj) {
        String fluid = obj.toString();
        if (!ResourceLocation.isValidResourceLocation(fluid)) {
            return false;
        }
        return ForgeRegistries.FLUIDS.containsKey(new ResourceLocation(fluid));
    }

    private static void setupConfig(ForgeConfigSpec.Builder builder) {
        builder.push("recipes");
        builder.push("fluidTank");
        FLUID_TANK_RECIPE_RATE = builder
            .comment("Millibuckets converted per tick for fluid tank recipes.")
            .defineInRange("rate", 50, 1, Integer.MAX_VALUE);
        builder.pop();
        builder.pop();

        builder.push("blocks");
        builder.push("fluidVault");
        FLUID_VAULT_INFINITE_THRESHOLD_BUCKETS = builder
            .comment("Minimum stored buckets before allowed fluids are treated as infinitely drainable.")
            .defineInRange("infiniteThresholdBuckets", 10000, 1, Integer.MAX_VALUE / 1000);
        FLUID_VAULT_INFINITE_FLUIDS = builder
            .comment("Fluids that may become infinitely drainable once the threshold is reached.")
            .defineListAllowEmpty(List.of("infiniteFluids"),
                () -> List.of("minecraft:water", "minecraft:lava", "create:chocolate"),
                CreateNextGenerationConfig::isValidFluid);
        builder.pop();

        builder.push("itemVault");
        ITEM_VAULT_INFINITE_EXTRACTION_ENABLED = builder
            .comment("Allow item vaults with at least 1024 stacks of the same item to extract without consuming stored items.")
            .define("infiniteExtraction", false);
        builder.pop();

        builder.push("fasterMechanicalPump");
        FASTER_MECHANICAL_PUMP_SPEED_MULTIPLIER = builder
            .comment("Pressure multiplier applied by the faster mechanical pump relative to Create's vanilla pump.")
            .defineInRange("speedMultiplier", 2, 1, 16);
        builder.pop();
        builder.pop();
    }

    public static int fluidTankRecipeRate() {
        return FLUID_TANK_RECIPE_RATE.get();
    }

    public static int fluidVaultInfiniteThreshold() {
        return FLUID_VAULT_INFINITE_THRESHOLD_BUCKETS.get() * 1000;
    }

    public static boolean isFluidVaultInfiniteFluid(Fluid fluid) {
        for (String fluidId : FLUID_VAULT_INFINITE_FLUIDS.get()) {
            Fluid configuredFluid = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(fluidId));
            if (configuredFluid != null && fluid.isSame(configuredFluid)) {
                return true;
            }
        }

        return false;
    }

    public static boolean itemVaultInfiniteExtractionEnabled() {
        return ITEM_VAULT_INFINITE_EXTRACTION_ENABLED.get();
    }

    public static int fasterMechanicalPumpSpeedMultiplier() {
        return FASTER_MECHANICAL_PUMP_SPEED_MULTIPLIER.get();
    }
}
