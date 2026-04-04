package io.github.dovehome.create.next.generation.client;

import com.mojang.datafixers.util.Pair;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllSpecialTextures;
import io.github.dovehome.create.next.generation.block.EntityDetectorBlock;
import io.github.dovehome.create.next.generation.blockentity.EntityDetectorBlockEntity;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class EntityDetectorRangeDisplay {
    private static final Map<BlockPos, Entry> ENTRIES = new HashMap<>();

    private EntityDetectorRangeDisplay() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        Level level = minecraft.level;

        if (player == null || level == null) {
            clearImmediately();
            return;
        }

        EntityDetectorBlockEntity hoveredDetector = getHoveredDetector(minecraft, level, player);
        if (hoveredDetector == null) {
            clearTrackedEntries();
            return;
        }

        BlockPos hoveredPos = hoveredDetector.getBlockPos();
        for (Iterator<Map.Entry<BlockPos, Entry>> iterator = ENTRIES.entrySet().iterator(); iterator.hasNext(); ) {
            Map.Entry<BlockPos, Entry> mapEntry = iterator.next();
            Entry entry = mapEntry.getValue();
            if (!mapEntry.getKey().equals(hoveredPos) || isInvalid(entry, level)) {
                iterator.remove();
            }
        }

        display(hoveredDetector);
    }

    private static EntityDetectorBlockEntity getHoveredDetector(Minecraft minecraft, Level level, Player player) {
        if (!AllItems.WRENCH.isIn(player.getMainHandItem())) {
            return null;
        }

        HitResult hitResult = minecraft.hitResult;
        if (!(hitResult instanceof BlockHitResult blockHitResult)) {
            return null;
        }

        BlockEntity blockEntity = level.getBlockEntity(blockHitResult.getBlockPos());
        if (!(blockEntity instanceof EntityDetectorBlockEntity detector) || blockEntity.isRemoved()) {
            return null;
        }

        Direction facing = detector.getBlockState().getValue(EntityDetectorBlock.FACING);
        Direction hitFace = blockHitResult.getDirection();
        if (!hitFace.getAxis().isHorizontal() || hitFace.getAxis() == facing.getAxis()) {
            return null;
        }

        return detector;
    }

    public static void display(EntityDetectorBlockEntity blockEntity) {
        Entry entry = ENTRIES.computeIfAbsent(blockEntity.getBlockPos(), ignored -> new Entry(blockEntity));
        entry.blockEntity = blockEntity;
        entry.chaseOutline();
    }

    private static boolean isInvalid(Entry entry, Level level) {
        EntityDetectorBlockEntity blockEntity = entry.blockEntity;
        Level blockEntityLevel = blockEntity.getLevel();
        return blockEntity.isRemoved() || blockEntityLevel == null || blockEntityLevel != level
            || !level.isLoaded(blockEntity.getBlockPos());
    }

    private static void clearTrackedEntries() {
        ENTRIES.clear();
    }

    private static void clearImmediately() {
        for (Entry entry : ENTRIES.values()) {
            Outliner.getInstance().remove(entry.getOutlineKey());
        }
        ENTRIES.clear();
    }

    private static final class Entry {
        private EntityDetectorBlockEntity blockEntity;

        private Entry(EntityDetectorBlockEntity blockEntity) {
            this.blockEntity = blockEntity;
            chaseOutline();
        }

        private Object getOutlineKey() {
            return Pair.of(blockEntity.getBlockPos(), 2);
        }

        private void chaseOutline() {
            Outliner.getInstance().chaseAABB(getOutlineKey(), blockEntity.getDetectionArea(true))
                .colored(0x95E1D3)
                .disableLineNormals()
                .lineWidth(1 / 32f)
                .withFaceTexture(AllSpecialTextures.HIGHLIGHT_CHECKERED);
        }
    }
}