package io.github.dovehome.create.next.generation.recipe;

import com.google.gson.JsonObject;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.fan.processing.HauntingRecipe;
import com.simibubi.create.content.kinetics.fan.processing.SplashingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipeSerializer;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class AssemblySupportGameTests {
    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void crushingRecipeCanBecomeSequencedStep(GameTestHelper helper) {
        CrushingRecipe recipe = new ProcessingRecipeBuilder<>(CrushingRecipe::new,
            new ResourceLocation(CreateNextGeneration.MODID, "assembly_crushing"))
            .require(Items.IRON_INGOT)
            .output(Items.GOLD_NUGGET)
            .build();

        SequencedRecipe<?> sequenced = SequencedRecipe.fromJson(new SequencedRecipe<>(recipe).toJson(),
            new TestSequencedAssemblyRecipe("assembly_crushing_parent"), 0);
        helper.assertTrue(sequenced.getRecipe() instanceof CrushingRecipe,
            "Expected crushing recipes to be accepted as sequenced assembly steps");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void hauntingRecipeCanBecomeSequencedStep(GameTestHelper helper) {
        HauntingRecipe recipe = new ProcessingRecipeBuilder<>(HauntingRecipe::new,
            new ResourceLocation(CreateNextGeneration.MODID, "assembly_haunting"))
            .require(Items.IRON_INGOT)
            .output(Items.GOLD_NUGGET)
            .build();

        SequencedRecipe<?> sequenced = SequencedRecipe.fromJson(new SequencedRecipe<>(recipe).toJson(),
            new TestSequencedAssemblyRecipe("assembly_haunting_parent"), 0);
        helper.assertTrue(sequenced.getRecipe() instanceof HauntingRecipe,
            "Expected haunting recipes to be accepted as sequenced assembly steps");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void splashingRecipeCanBecomeSequencedStep(GameTestHelper helper) {
        SplashingRecipe recipe = new ProcessingRecipeBuilder<>(SplashingRecipe::new,
            new ResourceLocation(CreateNextGeneration.MODID, "assembly_splashing"))
            .require(Items.IRON_INGOT)
            .output(Items.GOLD_NUGGET)
            .build();

        SequencedRecipe<?> sequenced = SequencedRecipe.fromJson(new SequencedRecipe<>(recipe).toJson(),
            new TestSequencedAssemblyRecipe("assembly_splashing_parent"), 0);
        helper.assertTrue(sequenced.getRecipe() instanceof SplashingRecipe,
            "Expected splashing recipes to be accepted as sequenced assembly steps");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void depotRecipeCanBecomeSequencedStep(GameTestHelper helper) {
        DepotRecipe recipe = new ProcessingRecipeBuilder<>(DepotRecipe::new,
            new ResourceLocation(CreateNextGeneration.MODID, "assembly_depot"))
            .require(Items.IRON_INGOT)
            .require(Blocks.MAGMA_BLOCK)
            .output(Items.GOLD_NUGGET)
            .build();

        SequencedRecipe<?> sequenced = SequencedRecipe.fromJson(new SequencedRecipe<>(recipe).toJson(),
            new TestSequencedAssemblyRecipe("assembly_depot_parent"), 0);
        helper.assertTrue(sequenced.getRecipe() instanceof DepotRecipe,
            "Expected depot recipes to be accepted as sequenced assembly steps");
        helper.succeed();
    }

    private static class TestSequencedAssemblyRecipe extends SequencedAssemblyRecipe {
        private TestSequencedAssemblyRecipe(String path) {
            super(new ResourceLocation(CreateNextGeneration.MODID, path),
                (SequencedAssemblyRecipeSerializer) AllRecipeTypes.SEQUENCED_ASSEMBLY.getSerializer());
            ingredient = Ingredient.of(Items.IRON_INGOT);
            transitionalItem = new ProcessingOutput(new ItemStack(AllItems.INCOMPLETE_PRECISION_MECHANISM.get()), 1);
        }
    }
}