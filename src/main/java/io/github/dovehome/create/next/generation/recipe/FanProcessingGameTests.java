package io.github.dovehome.create.next.generation.recipe;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipeSerializer;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.data.HeatLevelEx;
import io.github.dovehome.create.next.generation.fan.CNGFanProcessingTypes;
import io.github.dovehome.create.next.generation.recipe.fan.BlazingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.DryingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.FreezingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.LingeringRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class FanProcessingGameTests {
    private static final BlockPos DEFAULT_ORIGIN = new BlockPos(1, 1, 1);

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void dryingRecipeCanBecomeSequencedStep(GameTestHelper helper) {
        DryingRecipe recipe = new ProcessingRecipeBuilder<>(DryingRecipe::new,
            new ResourceLocation(CreateNextGeneration.MODID, "assembly_drying"))
            .require(Items.KELP)
            .output(Items.DRIED_KELP)
            .build();

        SequencedRecipe<?> sequenced = SequencedRecipe.fromJson(new SequencedRecipe<>(recipe).toJson(),
            new TestSequencedAssemblyRecipe("assembly_drying_parent"), 0);
        helper.assertTrue(sequenced.getRecipe() instanceof DryingRecipe,
            "Expected drying recipes to be accepted as sequenced assembly steps");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void freezingRecipeCanBecomeSequencedStep(GameTestHelper helper) {
        FreezingRecipe recipe = new ProcessingRecipeBuilder<>(FreezingRecipe::new,
            new ResourceLocation(CreateNextGeneration.MODID, "assembly_freezing"))
            .require(Items.WATER_BUCKET)
            .output(Items.SNOWBALL)
            .build();

        SequencedRecipe<?> sequenced = SequencedRecipe.fromJson(new SequencedRecipe<>(recipe).toJson(),
            new TestSequencedAssemblyRecipe("assembly_freezing_parent"), 0);
        helper.assertTrue(sequenced.getRecipe() instanceof FreezingRecipe,
            "Expected freezing recipes to be accepted as sequenced assembly steps");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void blazingRecipeCanBecomeSequencedStep(GameTestHelper helper) {
        BlazingRecipe recipe = new ProcessingRecipeBuilder<>(BlazingRecipe::new,
            new ResourceLocation(CreateNextGeneration.MODID, "assembly_blazing"))
            .require(Items.RAW_GOLD)
            .output(Items.GOLD_INGOT)
            .build();

        SequencedRecipe<?> sequenced = SequencedRecipe.fromJson(new SequencedRecipe<>(recipe).toJson(),
            new TestSequencedAssemblyRecipe("assembly_blazing_parent"), 0);
        helper.assertTrue(sequenced.getRecipe() instanceof BlazingRecipe,
            "Expected blazing recipes to be accepted as sequenced assembly steps");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void lingeringRecipeCanBecomeSequencedStep(GameTestHelper helper) {
        LingeringRecipe recipe = new ProcessingRecipeBuilder<>(LingeringRecipe::new,
            new ResourceLocation(CreateNextGeneration.MODID, "assembly_lingering"))
            .require(Items.ARROW)
            .output(Items.TIPPED_ARROW)
            .build();

        SequencedRecipe<?> sequenced = SequencedRecipe.fromJson(new SequencedRecipe<>(recipe).toJson(),
            new TestSequencedAssemblyRecipe("assembly_lingering_parent"), 0);
        helper.assertTrue(sequenced.getRecipe() instanceof LingeringRecipe,
            "Expected lingering recipes to be accepted as sequenced assembly steps");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void fanRegistryReturnsDryingWithoutCatalyst(GameTestHelper helper) {
        helper.runAtTickTime(2, () -> {
            FanProcessingType type = FanProcessingType.getAt(helper.getLevel(), helper.absolutePos(DEFAULT_ORIGIN));
            helper.assertTrue(type == CNGFanProcessingTypes.DRYING,
                "Expected the default fan catalyst lookup to fall back to drying when no other catalyst is present");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void fanRegistryReturnsFreezingForPowderSnow(GameTestHelper helper) {
        helper.setBlock(DEFAULT_ORIGIN, Blocks.POWDER_SNOW.defaultBlockState());
        helper.runAtTickTime(2, () -> {
            FanProcessingType type = FanProcessingType.getAt(helper.getLevel(), helper.absolutePos(DEFAULT_ORIGIN));
            helper.assertTrue(type == CNGFanProcessingTypes.FREEZING,
                "Expected powder snow to enable the freezing fan processing type");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void fanRegistryReturnsBlazingForHotHeatedBurner(GameTestHelper helper) {
        helper.setBlock(DEFAULT_ORIGIN,
            AllBlocks.BLAZE_BURNER.getDefaultState().setValue(BlazeBurnerBlock.HEAT_LEVEL,
                BlazeBurnerBlock.HeatLevel.SMOULDERING));
        helper.runAtTickTime(2, () -> {
            BlockPos absolutePos = helper.absolutePos(DEFAULT_ORIGIN);
            helper.assertTrue(helper.getLevel().getBlockEntity(absolutePos) != null,
                "Expected a placed blaze burner with smouldering heat to create its block entity before inserting fuel");
            BlazeBurnerBlock.tryInsert(helper.getLevel().getBlockState(absolutePos), helper.getLevel(), absolutePos,
                AllItems.BLAZE_CAKE.asStack(), true, true, false);
        });

        helper.runAtTickTime(3, () -> {
            BlockPos absolutePos = helper.absolutePos(DEFAULT_ORIGIN);
            BlazeBurnerBlock.HeatLevel currentHeat = helper.getLevel().getBlockState(absolutePos).getValue(BlazeBurnerBlock.HEAT_LEVEL);
            helper.assertTrue(currentHeat.isAtLeast(HeatLevelEx.HOT_HEATED),
                "Expected blaze cake fuel to put the burner at or above hot-heated before fan lookup, actual heat was " + currentHeat);

            FanProcessingType type = FanProcessingType.getAt(helper.getLevel(), absolutePos);
            helper.assertTrue(type == CNGFanProcessingTypes.BLAZING,
                "Expected a high-heat blaze burner to enable the blazing fan processing type");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void fanRegistryReturnsLingeringForAreaEffectCloud(GameTestHelper helper) {
        helper.runAtTickTime(2, () -> {
            BlockPos absolutePos = helper.absolutePos(DEFAULT_ORIGIN);
            AreaEffectCloud cloud = new AreaEffectCloud(helper.getLevel(), absolutePos.getX() + 0.5f,
                absolutePos.getY() + 0.25f, absolutePos.getZ() + 0.5f);
            cloud.setRadius(1.0f);
            helper.getLevel().addFreshEntity(cloud);

            FanProcessingType type = FanProcessingType.getAt(helper.getLevel(), absolutePos);
            helper.assertTrue(type == CNGFanProcessingTypes.LINGERING,
                "Expected an area effect cloud to enable the lingering fan processing type");
            helper.succeed();
        });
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
