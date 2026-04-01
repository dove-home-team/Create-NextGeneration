package io.github.dovehome.create.next.generation.recipe;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class DepotRecipeGameTests {
    private static final BlockPos DEFAULT_ORIGIN = new BlockPos(1, 1, 1);
    private static final BlockPos CHEST_POS = DEFAULT_ORIGIN.offset(2, 0, 0);

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 40)
    public static void matchesDepotRecipeWithCatalystBelow(GameTestHelper helper) {
        helper.setBlock(DEFAULT_ORIGIN, AllBlocks.DEPOT.getDefaultState());
        helper.setBlock(DEFAULT_ORIGIN.below(), Blocks.MAGMA_BLOCK.defaultBlockState());

        helper.runAtTickTime(5, () -> {
            DepotBlockEntity depot = requireDepot(helper, DEFAULT_ORIGIN);
            DepotRecipe recipe = depotRecipe("iron_to_gold_on_magma", Items.IRON_INGOT, Blocks.MAGMA_BLOCK,
                new ItemStack(Items.GOLD_INGOT));

            DepotRecipe match = DepotRecipeLogic.findMatchingRecipe(depot, new ItemStack(Items.IRON_INGOT), List.of(recipe));
            helper.assertTrue(match == recipe, "Expected the depot recipe to match when the catalyst is directly below the depot");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 40)
    public static void rejectsNonDepotSourcesAndMissingCatalyst(GameTestHelper helper) {
        helper.setBlock(DEFAULT_ORIGIN, AllBlocks.DEPOT.getDefaultState());
        helper.setBlock(DEFAULT_ORIGIN.below(), Blocks.STONE.defaultBlockState());
        helper.setBlock(CHEST_POS, Blocks.CHEST.defaultBlockState());
        helper.setBlock(CHEST_POS.below(), Blocks.MAGMA_BLOCK.defaultBlockState());

        helper.runAtTickTime(5, () -> {
            DepotBlockEntity depot = requireDepot(helper, DEFAULT_ORIGIN);
            BlockEntity chest = helper.getLevel().getBlockEntity(helper.absolutePos(CHEST_POS));
            helper.assertTrue(chest != null, "Expected a chest block entity for the non-depot source check");

            DepotRecipe recipe = depotRecipe("iron_to_gold_requires_depot", Items.IRON_INGOT, Blocks.MAGMA_BLOCK,
                new ItemStack(Items.GOLD_INGOT));

            helper.assertTrue(DepotRecipeLogic.findMatchingRecipe(depot, new ItemStack(Items.IRON_INGOT), List.of(recipe)) == null,
                "Expected the depot recipe to stay inactive without the matching catalyst block below the depot");
            helper.assertTrue(DepotRecipeLogic.findMatchingRecipe(chest, new ItemStack(Items.IRON_INGOT), List.of(recipe)) == null,
                "Expected the depot recipe to reject non-depot sources so belts cannot use it through this path");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 40)
    public static void singleItemProcessingLeavesHeldRemainder(GameTestHelper helper) {
        helper.runAtTickTime(5, () -> {
            DepotRecipe recipe = depotRecipe("iron_to_gold_single", Items.IRON_INGOT, Blocks.MAGMA_BLOCK,
                new ItemStack(Items.GOLD_INGOT));
            TransportedItemStack transported = new TransportedItemStack(new ItemStack(Items.IRON_INGOT, 3));

            DepotRecipeLogic.DepotProcessOutput output = DepotRecipeLogic.processTransportedItem(helper.getLevel(), transported,
                recipe, false);
            TransportedResult transportedResult = output.transportedResult();

            helper.assertTrue(!transportedResult.doesNothing(), "Expected the depot recipe to produce a transport result");
            helper.assertTrue(transportedResult.getOutputs().size() == 1,
                "Expected one processed output stack when bulk processing is disabled");
            helper.assertTrue(transportedResult.getOutputs().get(0).stack.is(Items.GOLD_INGOT)
                    && transportedResult.getOutputs().get(0).stack.getCount() == 1,
                "Expected exactly one gold ingot to be produced from the processed item");
            helper.assertTrue(transportedResult.hasHeldOutput()
                    && transportedResult.getHeldOutput().stack.is(Items.IRON_INGOT)
                    && transportedResult.getHeldOutput().stack.getCount() == 2,
                "Expected the remaining two iron ingots to stay held on the depot");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 40)
    public static void bulkProcessingConsumesWholeStack(GameTestHelper helper) {
        helper.runAtTickTime(5, () -> {
            DepotRecipe recipe = depotRecipe("iron_to_gold_bulk", Items.IRON_INGOT, Blocks.MAGMA_BLOCK,
                new ItemStack(Items.GOLD_INGOT));
            TransportedItemStack transported = new TransportedItemStack(new ItemStack(Items.IRON_INGOT, 3));

            DepotRecipeLogic.DepotProcessOutput output = DepotRecipeLogic.processTransportedItem(helper.getLevel(), transported,
                recipe, true);
            TransportedResult transportedResult = output.transportedResult();

            helper.assertTrue(!transportedResult.doesNothing(), "Expected the depot recipe to produce a transport result");
            helper.assertTrue(!transportedResult.hasHeldOutput(),
                "Expected bulk processing to consume the entire held stack at once");
            helper.assertTrue(transportedResult.getOutputs().size() == 1,
                "Expected stacked outputs to merge into one transported stack");
            helper.assertTrue(transportedResult.getOutputs().get(0).stack.is(Items.GOLD_INGOT)
                    && transportedResult.getOutputs().get(0).stack.getCount() == 3,
                "Expected bulk processing to convert all three iron ingots into three gold ingots");
            helper.succeed();
        });
    }

    private static DepotBlockEntity requireDepot(GameTestHelper helper, BlockPos relativePos) {
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(relativePos));
        helper.assertTrue(blockEntity instanceof DepotBlockEntity, "Expected a depot block entity at " + relativePos);
        if (!(blockEntity instanceof DepotBlockEntity depot)) {
            return null;
        }

        return depot;
    }

    private static DepotRecipe depotRecipe(String path, ItemLike input, Block catalyst, ItemStack output) {
        return new ProcessingRecipeBuilder<>(DepotRecipe::new, new ResourceLocation(CreateNextGeneration.MODID, path))
            .require(input)
            .require(catalyst)
            .output(output)
            .build();
    }
}