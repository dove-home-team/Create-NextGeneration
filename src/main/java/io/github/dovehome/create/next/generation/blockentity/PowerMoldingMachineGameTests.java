package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.simibubi.create.foundation.fluid.FluidIngredient;
import io.github.dovehome.create.next.generation.CNGBlocks;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.recipe.PowerMoldingRecipe;
import io.github.dovehome.create.next.generation.recipe.PowerMoldingRecipeLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class PowerMoldingMachineGameTests {
    private static final BlockPos BASIN_POS = new BlockPos(1, 1, 1);
    private static final BlockPos MACHINE_POS = BASIN_POS.above(2);

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void powerMoldingMachineInstallsAndExtractsMold(GameTestHelper helper) {
        placeRig(helper);

        FakePlayer player = FakePlayerFactory.getMinecraft((ServerLevel) helper.getLevel());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_INGOT, 2));

        InteractionResult installResult = useMachine(helper, player);
        PowerMoldingMachineBlockEntity machine = requireMachine(helper);
        helper.assertTrue(installResult.consumesAction(),
            "Expected the power molding machine to accept a held item as its installed mold");
        helper.assertTrue(machine.getMoldStack().is(Items.IRON_INGOT),
            "Expected the installed mold to match the consumed held item");
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).getCount() == 1,
            "Expected installing a mold to consume exactly one held item");

        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        InteractionResult extractResult = useMachine(helper, player);
        helper.assertTrue(extractResult.consumesAction(),
            "Expected using the machine with an empty hand to return the installed mold");
        helper.assertTrue(machine.getMoldStack().isEmpty(),
            "Expected the machine to clear its installed mold after extraction");
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.IRON_INGOT),
            "Expected the extracted mold to return to the player's empty hand");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void powerMoldingMachineProcessesMatchingRecipe(GameTestHelper helper) {
        placeRig(helper);

        BasinBlockEntity basin = requireBasin(helper);
        PowerMoldingMachineBlockEntity machine = requireMachine(helper);
        basin.getInputInventory().setStackInSlot(0, new ItemStack(Items.IRON_NUGGET));
        basin.getInputInventory().setStackInSlot(1, new ItemStack(Items.REDSTONE));
        fillWater(helper, basin, 250);
        machine.setMoldStack(new ItemStack(Items.IRON_INGOT));

        PowerMoldingRecipe recipe = powerMoldingRecipe("matching_recipe", Items.IRON_INGOT);
        helper.assertTrue(PowerMoldingRecipeLogic.findMatchingRecipes(machine, List.of(recipe)).size() == 1,
            "Expected a power molding recipe with a matching installed mold to be considered runnable");
        helper.assertTrue(machine.processRecipe(recipe),
            "Expected the power molding machine to process a matching recipe against the basin below it");
        helper.assertTrue(countItems(basin, Items.GOLD_NUGGET) == 1,
            "Expected the processed basin recipe to insert its created output into the basin inventory");
        helper.assertTrue(countItems(basin, Items.IRON_NUGGET) == 0 && countItems(basin, Items.REDSTONE) == 0,
            "Expected the power molding recipe to consume both required item ingredients");
        helper.assertTrue(getStoredWaterAmount(helper, basin) == 0,
            "Expected the power molding recipe to consume the required fluid ingredient");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void powerMoldingMachineRejectsMismatchedMold(GameTestHelper helper) {
        placeRig(helper);

        BasinBlockEntity basin = requireBasin(helper);
        PowerMoldingMachineBlockEntity machine = requireMachine(helper);
        basin.getInputInventory().setStackInSlot(0, new ItemStack(Items.IRON_NUGGET));
        basin.getInputInventory().setStackInSlot(1, new ItemStack(Items.REDSTONE));
        fillWater(helper, basin, 250);
        machine.setMoldStack(new ItemStack(Items.COPPER_INGOT));

        PowerMoldingRecipe recipe = powerMoldingRecipe("mismatched_recipe", Items.IRON_INGOT);
        helper.assertTrue(PowerMoldingRecipeLogic.findMatchingRecipes(machine, List.of(recipe)).isEmpty(),
            "Expected recipes with a non-matching mold requirement to stay unavailable");
        helper.assertTrue(!machine.processRecipe(recipe),
            "Expected the power molding machine not to process recipes when the installed mold does not match");
        helper.assertTrue(countItems(basin, Items.IRON_NUGGET) == 1 && countItems(basin, Items.REDSTONE) == 1,
            "Expected a rejected recipe to leave basin item inputs untouched");
        helper.assertTrue(getStoredWaterAmount(helper, basin) == 250,
            "Expected a rejected recipe to leave basin fluid inputs untouched");
        helper.succeed();
    }

    private static void placeRig(GameTestHelper helper) {
        helper.setBlock(BASIN_POS.below(), Blocks.IRON_BLOCK.defaultBlockState());
        helper.setBlock(BASIN_POS, AllBlocks.BASIN.getDefaultState());
        helper.setBlock(MACHINE_POS,
            CNGBlocks.POWER_MOLDING_MACHINE.getDefaultState().setValue(HorizontalKineticBlock.HORIZONTAL_FACING,
                Direction.NORTH));
    }

    private static InteractionResult useMachine(GameTestHelper helper, FakePlayer player) {
        BlockPos pos = helper.absolutePos(MACHINE_POS);
        return helper.getLevel().getBlockState(pos).use(helper.getLevel(), player, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static PowerMoldingMachineBlockEntity requireMachine(GameTestHelper helper) {
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(MACHINE_POS));
        helper.assertTrue(blockEntity instanceof PowerMoldingMachineBlockEntity,
            "Expected a power molding machine block entity at the machine position");
        return (PowerMoldingMachineBlockEntity) blockEntity;
    }

    private static BasinBlockEntity requireBasin(GameTestHelper helper) {
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(BASIN_POS));
        helper.assertTrue(blockEntity instanceof BasinBlockEntity,
            "Expected a basin block entity below the power molding machine");
        return (BasinBlockEntity) blockEntity;
    }

    private static void fillWater(GameTestHelper helper, BasinBlockEntity basin, int amount) {
        IFluidHandler fluidHandler = basin.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
        helper.assertTrue(fluidHandler != null, "Expected the basin to expose a fluid handler");
        int filled = fluidHandler.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, amount),
            IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(filled == amount, "Expected to insert " + amount + " mB into the basin, got " + filled);
    }

    private static int countItems(BasinBlockEntity basin, Item item) {
        int total = 0;
        for (int slot = 0; slot < basin.getInputInventory().getSlots(); slot++) {
            ItemStack stack = basin.getInputInventory().getStackInSlot(slot);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        for (int slot = 0; slot < basin.getOutputInventory().getSlots(); slot++) {
            ItemStack stack = basin.getOutputInventory().getStackInSlot(slot);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static int getStoredWaterAmount(GameTestHelper helper, BasinBlockEntity basin) {
        IFluidHandler fluidHandler = basin.getCapability(ForgeCapabilities.FLUID_HANDLER).orElse(null);
        helper.assertTrue(fluidHandler != null, "Expected the basin to expose a fluid handler");

        int total = 0;
        for (int tank = 0; tank < fluidHandler.getTanks(); tank++) {
            FluidStack stack = fluidHandler.getFluidInTank(tank);
            if (stack.getFluid().isSame(net.minecraft.world.level.material.Fluids.WATER)) {
                total += stack.getAmount();
            }
        }
        return total;
    }

    private static PowerMoldingRecipe powerMoldingRecipe(String path, Item moldItem) {
        return new ProcessingRecipeBuilder<>(PowerMoldingRecipe::new,
            new ResourceLocation(CreateNextGeneration.MODID, path))
            .require(Items.IRON_NUGGET)
            .require(Items.REDSTONE)
            .require(FluidIngredient.fromFluid(net.minecraft.world.level.material.Fluids.WATER, 250))
            .output(Items.GOLD_NUGGET)
            .build()
            .setMold(Ingredient.of(moldItem));
    }
}