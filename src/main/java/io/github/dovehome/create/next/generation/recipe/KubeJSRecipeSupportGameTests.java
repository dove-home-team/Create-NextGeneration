package io.github.dovehome.create.next.generation.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.blockentity.LargeBasinRecipeSelection;
import io.github.dovehome.create.next.generation.data.HeatConditionEx;
import io.github.dovehome.create.next.generation.data.IProcessingRecipeExt;
import io.github.dovehome.create.next.generation.recipe.fan.BlazingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.DryingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.FreezingRecipe;
import io.github.dovehome.create.next.generation.recipe.fan.LingeringRecipe;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Field;
import java.util.List;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class KubeJSRecipeSupportGameTests {
    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void kubeJsPowerMoldingJsonReadsMoldField(GameTestHelper helper) {
        PowerMoldingRecipe recipe = deserialize(helper, CNGRecipeTypes.POWER_MOLDING.getSerializer(),
            id("power_molding_json"), powerMoldingJson(), PowerMoldingRecipe.class);

        helper.assertTrue(recipe.matchesMold(new ItemStack(Items.IRON_INGOT)),
            "Expected KubeJS-style power molding JSON to deserialize the required mold ingredient");
        helper.assertTrue(!recipe.matchesMold(new ItemStack(Items.COPPER_INGOT)),
            "Expected the mold requirement to reject mismatched items");
        helper.assertTrue(recipe.getIngredients().size() == 2 && recipe.getFluidIngredients().size() == 1,
            "Expected power molding JSON to preserve both item inputs and the fluid input");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void kubeJsDepotJsonMatchesCatalyst(GameTestHelper helper) {
        DepotRecipe recipe = deserialize(helper, CNGRecipeTypes.DEPOT.getSerializer(),
            id("depot_json"), depotJson(), DepotRecipe.class);

        helper.assertTrue(recipe.matchesInput(new ItemStack(Items.IRON_INGOT)),
            "Expected KubeJS-style depot JSON to match the configured item input");
        helper.assertTrue(recipe.matchesCatalyst(Blocks.MAGMA_BLOCK.defaultBlockState()),
            "Expected KubeJS-style depot JSON to match the catalyst block below the depot");
        helper.assertTrue(!recipe.matchesCatalyst(Blocks.STONE.defaultBlockState()),
            "Expected the depot catalyst requirement to reject unrelated blocks");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void kubeJsFluidTankJsonConvertsWholeTank(GameTestHelper helper) {
        FluidTankRecipe recipe = deserialize(helper, CNGRecipeTypes.FLUID_TANK.getSerializer(),
            id("fluid_tank_json"), fluidTankJson(), FluidTankRecipe.class);

        helper.assertTrue(recipe.matchesCatalyst(Blocks.MAGMA_BLOCK.defaultBlockState()),
            "Expected KubeJS-style fluid tank JSON to deserialize the catalyst block");
        helper.assertTrue(recipe.matchesFluid(new FluidStack(Fluids.WATER, 1000)),
            "Expected the fluid tank JSON to accept an exact multiple of the configured input fluid amount");

        FluidStack converted = recipe.getConvertedFluid(new FluidStack(Fluids.WATER, 1000));
        helper.assertTrue(converted.getFluid().isSame(Fluids.LAVA) && converted.getAmount() == 1000,
            "Expected the fluid tank JSON to convert the full stored amount into the configured result fluid");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void kubeJsFanJsonLoadsAllCustomFanTypes(GameTestHelper helper) {
        DryingRecipe drying = deserialize(helper, CNGRecipeTypes.DRYING.getSerializer(),
            id("drying_json"), fanJson(CNGRecipeTypes.DRYING.getId().toString(), "minecraft:kelp", "minecraft:dried_kelp"),
            DryingRecipe.class);
        FreezingRecipe freezing = deserialize(helper, CNGRecipeTypes.FREEZING.getSerializer(),
            id("freezing_json"), fanJson(CNGRecipeTypes.FREEZING.getId().toString(), "minecraft:water_bucket", "minecraft:snowball"),
            FreezingRecipe.class);
        BlazingRecipe blazing = deserialize(helper, CNGRecipeTypes.BLAZING.getSerializer(),
            id("blazing_json"), fanJson(CNGRecipeTypes.BLAZING.getId().toString(), "minecraft:raw_gold", "minecraft:gold_ingot"),
            BlazingRecipe.class);
        LingeringRecipe lingering = deserialize(helper, CNGRecipeTypes.LINGERING.getSerializer(),
            id("lingering_json"), fanJson(CNGRecipeTypes.LINGERING.getId().toString(), "minecraft:arrow", "minecraft:tipped_arrow"),
            LingeringRecipe.class);

        helper.assertTrue(drying.getIngredients().size() == 1 && freezing.getIngredients().size() == 1
                && blazing.getIngredients().size() == 1 && lingering.getIngredients().size() == 1,
            "Expected each custom fan recipe type to deserialize the single input item emitted by KubeJS-style JSON");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void kubeJsHeatingJsonSupportsExtendedHeatAndLargeBasinRecipes(GameTestHelper helper) {
        MixingRecipe hotHeatedRecipe = deserialize(helper, AllRecipeTypes.MIXING.getSerializer(),
            id("hot_heated_mixing_json"), mixingJson("hot_heated", false), MixingRecipe.class);
        MixingRecipe exactHeatRecipe = deserialize(helper, AllRecipeTypes.MIXING.getSerializer(),
            id("dragon_breath_heat_only_json"), mixingJson("dragon_breathing", true), MixingRecipe.class);

        helper.assertTrue(hotHeatedRecipe.getRequiredHeat() == HeatConditionEx.HOT_HEATED,
            "Expected hot-heated Create processing JSON to deserialize the extended heat requirement");
        helper.assertTrue(exactHeatRecipe.getRequiredHeat() == HeatConditionEx.DRAGON_BREATHING,
            "Expected dragon-breathing Create processing JSON to deserialize the extended heat requirement");
        helper.assertTrue(((IProcessingRecipeExt) exactHeatRecipe).onlyHeat(),
            "Expected KubeJS-style processing JSON to preserve the exact-heat onlyHeat flag");
        helper.assertTrue(LargeBasinRecipeSelection.prioritizePureFluidRecipes(List.of(hotHeatedRecipe)).size() == 1,
            "Expected standard Create basin recipes emitted from KubeJS to stay compatible with the large basin pipeline");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void kubeJsSequencedAssemblyJsonAcceptsCngSteps(GameTestHelper helper) {
        SequencedAssemblyRecipe recipe = deserialize(helper, AllRecipeTypes.SEQUENCED_ASSEMBLY.getSerializer(),
            id("sequenced_assembly_json"), sequencedAssemblyJson(), SequencedAssemblyRecipe.class);

        List<SequencedRecipe<?>> sequence = getSequence(helper, recipe);
        helper.assertTrue(recipe.getLoops() == 1, "Expected the KubeJS-style sequenced assembly JSON to keep the configured loop count");
        helper.assertTrue(sequence.size() == 2, "Expected the sequenced assembly JSON to deserialize both custom sequence steps");
        helper.assertTrue(sequence.get(0).getRecipe() instanceof DepotRecipe,
            "Expected the first nested KubeJS sequence step to deserialize as a custom depot recipe");
        helper.assertTrue(sequence.get(1).getRecipe() instanceof DryingRecipe,
            "Expected the second nested KubeJS sequence step to deserialize as a custom drying recipe");
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    private static List<SequencedRecipe<?>> getSequence(GameTestHelper helper, SequencedAssemblyRecipe recipe) {
        try {
            Field field = SequencedAssemblyRecipe.class.getDeclaredField("sequence");
            field.setAccessible(true);
            return (List<SequencedRecipe<?>>) field.get(recipe);
        } catch (ReflectiveOperationException e) {
            helper.fail("Expected to inspect sequenced assembly steps reflectively, but failed: " + e.getMessage());
            throw new IllegalStateException(e);
        }
    }

    private static <T extends Recipe<?>> T deserialize(GameTestHelper helper, RecipeSerializer<?> serializer,
                                                       ResourceLocation id, JsonObject json, Class<T> expectedType) {
        Recipe<?> recipe = serializer.fromJson(id, json);
        helper.assertTrue(expectedType.isInstance(recipe),
            "Expected serializer for " + id + " to produce " + expectedType.getSimpleName() + ", got "
                + (recipe == null ? "null" : recipe.getClass().getSimpleName()));
        return expectedType.cast(recipe);
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation("kubejs", "createnextgeneration_examples/" + path);
    }

    private static JsonObject depotJson() {
        JsonObject json = baseRecipe(CNGRecipeTypes.DEPOT.getId().toString());
        json.add("ingredients", arrayOf(item("minecraft:iron_ingot"), item("minecraft:magma_block")));
        json.add("results", arrayOf(resultItem("minecraft:gold_ingot", 1)));
        return json;
    }

    private static JsonObject fluidTankJson() {
        JsonObject json = baseRecipe(CNGRecipeTypes.FLUID_TANK.getId().toString());
        json.add("ingredients", arrayOf(item("minecraft:magma_block"), fluid("minecraft:water", 250)));
        json.add("results", arrayOf(resultFluid("minecraft:lava", 250)));
        return json;
    }

    private static JsonObject powerMoldingJson() {
        JsonObject json = baseRecipe(CNGRecipeTypes.POWER_MOLDING.getId().toString());
        json.add("ingredients", arrayOf(item("minecraft:iron_nugget"), item("minecraft:redstone"), fluid("minecraft:water", 250)));
        json.add("results", arrayOf(resultItem("minecraft:gold_nugget", 1)));
        json.add("mold", item("minecraft:iron_ingot"));
        return json;
    }

    private static JsonObject fanJson(String type, String inputItem, String outputItem) {
        JsonObject json = baseRecipe(type);
        json.add("ingredients", arrayOf(item(inputItem)));
        json.add("results", arrayOf(resultItem(outputItem, 1)));
        return json;
    }

    private static JsonObject mixingJson(String heatRequirement, boolean onlyHeat) {
        JsonObject json = baseRecipe(AllRecipeTypes.MIXING.getId().toString());
        json.add("ingredients", arrayOf(item("minecraft:iron_nugget")));
        json.add("results", arrayOf(resultItem("minecraft:gold_nugget", 1)));
        json.addProperty("heatRequirement", heatRequirement);
        if (onlyHeat) {
            json.addProperty("onlyHeat", true);
        }
        return json;
    }

    private static JsonObject sequencedAssemblyJson() {
        JsonObject json = baseRecipe(AllRecipeTypes.SEQUENCED_ASSEMBLY.getId().toString());
        json.add("ingredient", item("minecraft:iron_ingot"));
        json.add("transitionalItem", resultItem(itemId(AllItems.INCOMPLETE_PRECISION_MECHANISM.get().asItem().getDefaultInstance()), 1));
        json.addProperty("loops", 1);
        json.add("results", arrayOf(resultItem("minecraft:gold_nugget", 1)));

        JsonObject depotStep = baseRecipe(CNGRecipeTypes.DEPOT.getId().toString());
        depotStep.add("ingredients", arrayOf(
            item(itemId(AllItems.INCOMPLETE_PRECISION_MECHANISM.get().asItem().getDefaultInstance())),
            item("minecraft:magma_block")));
        depotStep.add("results", arrayOf(resultItem(itemId(AllItems.INCOMPLETE_PRECISION_MECHANISM.get().asItem().getDefaultInstance()), 1)));

        JsonObject dryingStep = baseRecipe(CNGRecipeTypes.DRYING.getId().toString());
        dryingStep.add("ingredients", arrayOf(item(itemId(AllItems.INCOMPLETE_PRECISION_MECHANISM.get().asItem().getDefaultInstance()))));
        dryingStep.add("results", arrayOf(resultItem(itemId(AllItems.INCOMPLETE_PRECISION_MECHANISM.get().asItem().getDefaultInstance()), 1)));

        json.add("sequence", arrayOf(depotStep, dryingStep));
        return json;
    }

    private static JsonObject baseRecipe(String type) {
        JsonObject json = new JsonObject();
        json.addProperty("type", type);
        return json;
    }

    private static JsonArray arrayOf(JsonObject... elements) {
        JsonArray array = new JsonArray();
        for (JsonObject element : elements) {
            array.add(element);
        }
        return array;
    }

    private static JsonObject item(String itemId) {
        JsonObject json = new JsonObject();
        json.addProperty("item", itemId);
        return json;
    }

    private static JsonObject fluid(String fluidId, int amount) {
        JsonObject json = new JsonObject();
        json.addProperty("fluid", fluidId);
        json.addProperty("amount", amount);
        return json;
    }

    private static JsonObject resultItem(String itemId, int count) {
        JsonObject json = item(itemId);
        if (count != 1) {
            json.addProperty("count", count);
        }
        return json;
    }

    private static JsonObject resultFluid(String fluidId, int amount) {
        return fluid(fluidId, amount);
    }

    private static String itemId(ItemStack stack) {
        return itemId(stack.getItem());
    }

    private static String itemId(net.minecraft.world.item.Item item) {
        ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item);
        if (id == null) {
            throw new IllegalStateException("Expected a registered item id for " + item);
        }
        return id.toString();
    }
}