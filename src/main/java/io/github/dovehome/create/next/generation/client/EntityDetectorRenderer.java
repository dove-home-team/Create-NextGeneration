package io.github.dovehome.create.next.generation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import io.github.dovehome.create.next.generation.block.EntityDetectorBlock;
import io.github.dovehome.create.next.generation.block.EntityDetectorFilterSlot;
import io.github.dovehome.create.next.generation.blockentity.EntityDetectorBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EntityDetectorRenderer extends SmartBlockEntityRenderer<EntityDetectorBlockEntity> {
    public EntityDetectorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(EntityDetectorBlockEntity blockEntity, float partialTicks, PoseStack ms,
        MultiBufferSource buffer, int light, int overlay) {
        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }

        ItemStack filterItem = blockEntity.getFilterItem();
        if (filterItem.isEmpty()) {
            return;
        }

        Direction side = blockEntity.getBlockState().getValue(EntityDetectorBlock.FACING).getOpposite();
        BlockPos lightSamplePos = blockEntity.getBlockPos().relative(side);
        int filterLight = LevelRenderer.getLightColor(level, lightSamplePos);

        ms.pushPose();
        new EntityDetectorFilterSlot().fromSide(side)
            .transform(level, blockEntity.getBlockPos(), blockEntity.getBlockState(), ms);
        ValueBoxRenderer.renderItemIntoValueBox(filterItem, ms, buffer, filterLight, overlay);
        ms.popPose();
    }
}