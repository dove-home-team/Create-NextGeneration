package io.github.dovehome.create.next.generation.recipe;

import io.github.dovehome.create.next.generation.CreateNextGeneration;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Optional;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class CraftingRecipeGameTests {
    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void powerMoldingMachineCraftingRecipeLoads(GameTestHelper helper) {
        assertCrafts(helper,
            "createnextgeneration:power_molding_machine",
            "createnextgeneration:power_molding_machine",
            ItemStack.EMPTY, itemStack(helper, "create:brass_sheet"), ItemStack.EMPTY,
            itemStack(helper, "create:mechanical_press"), itemStack(helper, "create:brass_casing"), itemStack(helper, "create:electron_tube"),
            ItemStack.EMPTY, itemStack(helper, "minecraft:iron_ingot"), ItemStack.EMPTY);
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void fasterMechanicalPumpCraftingRecipeLoads(GameTestHelper helper) {
        assertCrafts(helper,
            "createnextgeneration:faster_mechanical_pump",
            "createnextgeneration:faster_mechanical_pump",
            ItemStack.EMPTY, itemStack(helper, "create:brass_sheet"), ItemStack.EMPTY,
            ItemStack.EMPTY, itemStack(helper, "create:mechanical_pump"), ItemStack.EMPTY,
            ItemStack.EMPTY, itemStack(helper, "create:cogwheel"), ItemStack.EMPTY);
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void entityDetectorCraftingRecipeLoads(GameTestHelper helper) {
        assertCrafts(helper,
            "createnextgeneration:entity_detector",
            "createnextgeneration:entity_detector",
            ItemStack.EMPTY, itemStack(helper, "minecraft:redstone"), ItemStack.EMPTY,
            itemStack(helper, "minecraft:observer"), itemStack(helper, "create:filter"), itemStack(helper, "minecraft:observer"),
            ItemStack.EMPTY, itemStack(helper, "create:andesite_alloy"), ItemStack.EMPTY);
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void wirelessSignalFilterCraftingRecipeLoads(GameTestHelper helper) {
        assertCrafts(helper,
            "createnextgeneration:wireless_signal_filter",
            "createnextgeneration:wireless_signal_filter",
            ItemStack.EMPTY, itemStack(helper, "create:brass_sheet"), ItemStack.EMPTY,
            itemStack(helper, "minecraft:comparator"), itemStack(helper, "create:electron_tube"), itemStack(helper, "minecraft:comparator"),
            ItemStack.EMPTY, itemStack(helper, "minecraft:redstone"), ItemStack.EMPTY);
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void smartFilterCraftingRecipeLoads(GameTestHelper helper) {
        assertCrafts(helper,
            "createnextgeneration:smart_filter",
            "createnextgeneration:smart_filter",
            itemStack(helper, "minecraft:comparator"), ItemStack.EMPTY, ItemStack.EMPTY,
            ItemStack.EMPTY, itemStack(helper, "create:attribute_filter"), ItemStack.EMPTY,
            ItemStack.EMPTY, itemStack(helper, "create:electron_tube"), ItemStack.EMPTY);
        helper.succeed();
    }

    private static void assertCrafts(GameTestHelper helper, String expectedRecipeId, String expectedResultId,
                                     ItemStack... ingredients) {
        helper.assertTrue(ingredients.length == 9, "Expected a 3x3 crafting grid, got " + ingredients.length + " slots");

        CraftingContainer craftingGrid = new TransientCraftingContainer(new DummyMenu(), 3, 3);
        for (int slot = 0; slot < ingredients.length; slot++) {
            craftingGrid.setItem(slot, ingredients[slot]);
        }

        Optional<CraftingRecipe> recipe = helper.getLevel().getRecipeManager()
            .getRecipeFor(RecipeType.CRAFTING, craftingGrid, helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "Expected crafting recipe " + expectedRecipeId + " to be loaded by the recipe manager");
        if (recipe.isEmpty()) {
            return;
        }

        CraftingRecipe matchedRecipe = recipe.get();
        helper.assertTrue(matchedRecipe.getId().toString().equals(expectedRecipeId),
            "Expected crafting recipe " + expectedRecipeId + ", got " + matchedRecipe.getId());

        ItemStack result = matchedRecipe.assemble(craftingGrid, helper.getLevel().registryAccess());
        Item expectedItem = resolveItem(helper, expectedResultId);
        helper.assertTrue(result.is(expectedItem),
            "Expected recipe " + expectedRecipeId + " to assemble into " + expectedResultId + ", got " + result);
    }

    private static ItemStack itemStack(GameTestHelper helper, String itemId) {
        return new ItemStack(resolveItem(helper, itemId));
    }

    private static Item resolveItem(GameTestHelper helper, String itemId) {
        ResourceLocation id = ResourceLocation.tryParse(itemId);
        helper.assertTrue(id != null, "Expected a valid resource location, got " + itemId);
        if (id == null) {
            return Items.AIR;
        }

        Item item = ForgeRegistries.ITEMS.getValue(id);
        helper.assertTrue(item != null && item != Items.AIR, "Expected registered item " + itemId);
        return item == null ? Items.AIR : item;
    }

    private static class DummyMenu extends AbstractContainerMenu {
        protected DummyMenu() {
            super(null, -1);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return false;
        }
    }
}