package io.github.dovehome.create.next.generation.item.redstone;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlock;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.item.CNGItems;
import io.github.dovehome.create.next.generation.redstone.IWirelessSignalFilterLink;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class WirelessSignalFilterGameTests {
    private static final BlockPos LINK_POS = new BlockPos(1, 1, 1);

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void wirelessSignalFilterInstallsAndConsumesItem(GameTestHelper helper) {
        placeReceiver(helper);
        installFilter(helper);

        IWirelessSignalFilterLink target = requireTarget(helper);
        helper.assertTrue(target.cng$hasWirelessSignalFilter(),
            "Expected the redstone link to record the installed wireless signal filter addon");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void wirelessSignalFilterOnlyPowersOnMatchingStrength(GameTestHelper helper) {
        placeReceiver(helper);
        installFilter(helper);

        IWirelessSignalFilterLink target = requireTarget(helper);
        target.cng$setRequiredSignalStrength(7);

        RedstoneLinkBlockEntity link = requireLink(helper);
        link.setSignal(7);
        link.tick();

        BlockState blockState = helper.getLevel().getBlockState(helper.absolutePos(LINK_POS));
        helper.assertTrue(link.getReceivedSignal() == 15,
            "Expected an installed wireless signal filter to convert a matching signal strength into an active 15-strength output");
        helper.assertTrue(blockState.getValue(RedstoneLinkBlock.POWERED),
            "Expected the wireless redstone link to power on when the configured signal strength matches");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void wirelessSignalFilterSuppressesMismatchedStrength(GameTestHelper helper) {
        placeReceiver(helper);
        installFilter(helper);

        IWirelessSignalFilterLink target = requireTarget(helper);
        target.cng$setRequiredSignalStrength(7);

        RedstoneLinkBlockEntity link = requireLink(helper);
        link.setSignal(6);
        link.tick();

        BlockState blockState = helper.getLevel().getBlockState(helper.absolutePos(LINK_POS));
        helper.assertTrue(link.getReceivedSignal() == 0,
            "Expected a mismatched wireless signal strength to be filtered out");
        helper.assertTrue(!blockState.getValue(RedstoneLinkBlock.POWERED),
            "Expected the wireless redstone link to stay unpowered when the configured signal strength does not match");
        helper.succeed();
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 20)
    public static void redstoneLinkWithoutFilterKeepsAnalogSignal(GameTestHelper helper) {
        placeReceiver(helper);

        RedstoneLinkBlockEntity link = requireLink(helper);
        link.setSignal(7);
        link.tick();

        BlockState blockState = helper.getLevel().getBlockState(helper.absolutePos(LINK_POS));
        helper.assertTrue(link.getReceivedSignal() == 7,
            "Expected a redstone link without the wireless signal filter to preserve the received analog strength");
        helper.assertTrue(blockState.getValue(RedstoneLinkBlock.POWERED),
            "Expected an unfiltered receiver to power on for any non-zero signal strength");
        helper.succeed();
    }

    private static void placeReceiver(GameTestHelper helper) {
        helper.setBlock(LINK_POS.below(), Blocks.IRON_BLOCK.defaultBlockState());
        helper.setBlock(LINK_POS, AllBlocks.REDSTONE_LINK.getDefaultState()
            .setValue(RedstoneLinkBlock.FACING, Direction.UP)
            .setValue(RedstoneLinkBlock.RECEIVER, true));
    }

    private static void installFilter(GameTestHelper helper) {
        FakePlayer player = FakePlayerFactory.getMinecraft((ServerLevel) helper.getLevel());
        player.setItemInHand(InteractionHand.MAIN_HAND, CNGItems.WIRELESS_SIGNAL_FILTER.asStack());

        BlockHitResult hitResult = new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(LINK_POS)), Direction.UP,
            helper.absolutePos(LINK_POS), false);
        InteractionResult result = CNGItems.WIRELESS_SIGNAL_FILTER.get().useOn(new UseOnContext(player,
            InteractionHand.MAIN_HAND, hitResult));

        helper.assertTrue(result.consumesAction(),
            "Expected the wireless signal filter item to install itself on a redstone link receiver");
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(),
            "Expected installing the wireless signal filter addon to consume the held item");
    }

    private static RedstoneLinkBlockEntity requireLink(GameTestHelper helper) {
        var blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(LINK_POS));
        helper.assertTrue(blockEntity instanceof RedstoneLinkBlockEntity,
            "Expected a redstone link block entity at the test position");
        return (RedstoneLinkBlockEntity) blockEntity;
    }

    private static IWirelessSignalFilterLink requireTarget(GameTestHelper helper) {
        var blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(LINK_POS));
        helper.assertTrue(blockEntity instanceof IWirelessSignalFilterLink,
            "Expected the redstone link block entity to expose the wireless signal filter extension interface");
        return (IWirelessSignalFilterLink) blockEntity;
    }
}