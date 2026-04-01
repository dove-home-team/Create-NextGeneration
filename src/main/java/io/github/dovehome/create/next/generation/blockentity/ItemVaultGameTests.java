package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.config.CreateNextGenerationConfig;
import io.github.dovehome.create.next.generation.inventory.ItemVaultInfiniteExtractionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class ItemVaultGameTests {
    private static final BlockPos DEFAULT_ORIGIN = new BlockPos(1, 1, 1);

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 40)
    public static void wrapsItemVaultCapabilityWhenEnabled(GameTestHelper helper) {
        boolean previous = CreateNextGenerationConfig.itemVaultInfiniteExtractionEnabled();
        CreateNextGenerationConfig.ITEM_VAULT_INFINITE_EXTRACTION_ENABLED.set(true);
        helper.setBlock(DEFAULT_ORIGIN,
            AllBlocks.ITEM_VAULT.getDefaultState().setValue(ItemVaultBlock.HORIZONTAL_AXIS, Direction.Axis.X));

        helper.runAtTickTime(5, () -> {
            try {
                BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(DEFAULT_ORIGIN));
                helper.assertTrue(blockEntity instanceof ItemVaultBlockEntity,
                    "Expected an item vault block entity at the test position");
                if (!(blockEntity instanceof ItemVaultBlockEntity vault)) {
                    return;
                }

                IItemHandler handler = vault.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
                helper.assertTrue(handler instanceof ItemVaultInfiniteExtractionHandler,
                    "Expected the item vault capability to be wrapped by the infinite extraction handler when enabled");
                helper.succeed();
            } finally {
                CreateNextGenerationConfig.ITEM_VAULT_INFINITE_EXTRACTION_ENABLED.set(previous);
            }
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void enabledThresholdPreventsConsumption(GameTestHelper helper) {
        boolean previous = CreateNextGenerationConfig.itemVaultInfiniteExtractionEnabled();
        CreateNextGenerationConfig.ITEM_VAULT_INFINITE_EXTRACTION_ENABLED.set(true);

        try {
            ItemStackHandler inventory = new ItemStackHandler(1024);
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                inventory.setStackInSlot(slot, new ItemStack(Items.IRON_INGOT, 64));
            }

            ItemVaultInfiniteExtractionHandler handler = new ItemVaultInfiniteExtractionHandler(inventory);
            ItemStack extracted = handler.extractItem(0, 64, false);

            helper.assertTrue(extracted.is(Items.IRON_INGOT) && extracted.getCount() == 64,
                "Expected infinite extraction to return a full stack once the threshold is reached");
            helper.assertTrue(inventory.getStackInSlot(0).getCount() == 64,
                "Expected infinite extraction not to consume the stored stack when enabled");
            helper.succeed();
        } finally {
            CreateNextGenerationConfig.ITEM_VAULT_INFINITE_EXTRACTION_ENABLED.set(previous);
        }
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void disabledConfigConsumesStoredItems(GameTestHelper helper) {
        boolean previous = CreateNextGenerationConfig.itemVaultInfiniteExtractionEnabled();
        CreateNextGenerationConfig.ITEM_VAULT_INFINITE_EXTRACTION_ENABLED.set(false);

        try {
            ItemStackHandler inventory = new ItemStackHandler(1024);
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                inventory.setStackInSlot(slot, new ItemStack(Items.IRON_INGOT, 64));
            }

            ItemVaultInfiniteExtractionHandler handler = new ItemVaultInfiniteExtractionHandler(inventory);
            ItemStack extracted = handler.extractItem(0, 64, false);

            helper.assertTrue(extracted.is(Items.IRON_INGOT) && extracted.getCount() == 64,
                "Expected normal extraction to still return the requested stack when disabled");
            helper.assertTrue(inventory.getStackInSlot(0).isEmpty(),
                "Expected stored items to be consumed when infinite extraction is disabled");
            helper.succeed();
        } finally {
            CreateNextGenerationConfig.ITEM_VAULT_INFINITE_EXTRACTION_ENABLED.set(previous);
        }
    }
}