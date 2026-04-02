package io.github.dovehome.create.next.generation.item.redstone;

import io.github.dovehome.create.next.generation.redstone.IWirelessSignalFilterLink;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;

public class WirelessSignalFilterItem extends Item {
    public WirelessSignalFilterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockEntity blockEntity = context.getLevel().getBlockEntity(context.getClickedPos());
        if (!(blockEntity instanceof IWirelessSignalFilterLink target) || target.cng$hasWirelessSignalFilter()) {
            return InteractionResult.PASS;
        }

        if (!context.getLevel().isClientSide) {
            target.cng$installWirelessSignalFilter();
            Player player = context.getPlayer();
            if (player == null || !player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }

        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}