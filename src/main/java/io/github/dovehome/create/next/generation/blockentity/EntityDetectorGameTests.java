package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import io.github.dovehome.create.next.generation.CNGBlocks;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.block.EntityDetectorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class EntityDetectorGameTests {
    private static final BlockPos DETECTOR_POS = new BlockPos(1, 1, 1);
    private static final Direction FRONT = Direction.EAST;

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 30)
    public static void entityDetectorPowersForMatchingDrop(GameTestHelper helper) {
        BlockPos targetPos = DETECTOR_POS.relative(FRONT);
        helper.setBlock(DETECTOR_POS,
            CNGBlocks.ENTITY_DETECTOR_BLOCK.getDefaultState().setValue(EntityDetectorBlock.FACING, FRONT));
        setFilter(helper, new ItemStack(Items.ROTTEN_FLESH));
        spawnNoAiEntity(helper, EntityType.ZOMBIE, targetPos);

        helper.runAtTickTime(3, () -> {
            helper.assertTrue(helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
                "Expected the entity detector to power when a mob in front can drop the filtered item");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 30)
    public static void entityDetectorIgnoresNonMatchingDrop(GameTestHelper helper) {
        BlockPos targetPos = DETECTOR_POS.relative(FRONT);
        helper.setBlock(DETECTOR_POS,
            CNGBlocks.ENTITY_DETECTOR_BLOCK.getDefaultState().setValue(EntityDetectorBlock.FACING, FRONT));
        setFilter(helper, new ItemStack(Items.ROTTEN_FLESH));
        spawnNoAiEntity(helper, EntityType.COW, targetPos);

        helper.runAtTickTime(3, () -> {
            helper.assertTrue(!helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
                "Expected the entity detector to stay unpowered when the mob in front does not match the filtered drop");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 30)
    public static void entityDetectorTreatsWoolAsSheepMarker(GameTestHelper helper) {
        BlockPos targetPos = DETECTOR_POS.relative(FRONT);
        helper.setBlock(DETECTOR_POS,
            CNGBlocks.ENTITY_DETECTOR_BLOCK.getDefaultState().setValue(EntityDetectorBlock.FACING, FRONT));
        setFilter(helper, new ItemStack(Items.WHITE_WOOL));
        EntityDetectorBlockEntity blockEntity = requireDetector(helper);
        spawnNoAiEntity(helper, EntityType.SHEEP, targetPos);

        helper.runAtTickTime(3, () -> {
            helper.assertTrue(helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
                "Expected the entity detector to power when wool is used as a sheep marker");
            helper.assertTrue(blockEntity.getMatchingEntityTypes().contains(EntityType.SHEEP.builtInRegistryHolder().key().location()),
                "Expected sheep to appear in the detector preview list for wool filters");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 40)
    public static void entityDetectorUsesConfiguredFrontRange(GameTestHelper helper) {
        BlockPos targetPos = DETECTOR_POS.relative(FRONT, 2).relative(FRONT.getClockWise());
        helper.setBlock(DETECTOR_POS,
            CNGBlocks.ENTITY_DETECTOR_BLOCK.getDefaultState().setValue(EntityDetectorBlock.FACING, FRONT));

        EntityDetectorBlockEntity blockEntity = requireDetector(helper);
        blockEntity.setRange(1);
        spawnNoAiEntity(helper, EntityType.COW, targetPos);

        helper.runAtTickTime(3, () -> helper.assertTrue(!helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
            "Expected size 1 to ignore entities outside the 1x1 frontal area"));

        helper.runAtTickTime(4, () -> blockEntity.setRange(2));

        helper.runAtTickTime(6, () -> helper.assertTrue(!helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
            "Expected size 2 to keep the frontal strip at 1x2 and ignore side-adjacent entities"));

        helper.runAtTickTime(7, () -> blockEntity.setRange(3));

        helper.runAtTickTime(10, () -> {
            helper.assertTrue(helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
                "Expected size 3 to expand the frontal area to 3x3 and detect side-adjacent entities");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 30)
    public static void entityDetectorWithoutFilterMatchesAnyLivingEntity(GameTestHelper helper) {
        BlockPos targetPos = DETECTOR_POS.relative(FRONT);
        helper.setBlock(DETECTOR_POS,
            CNGBlocks.ENTITY_DETECTOR_BLOCK.getDefaultState().setValue(EntityDetectorBlock.FACING, FRONT));
        spawnNoAiEntity(helper, EntityType.COW, targetPos);

        helper.runAtTickTime(3, () -> {
            helper.assertTrue(helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
                "Expected the entity detector to power for any living entity when no filter is installed");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 30)
    public static void entityDetectorDoesNotDetectBehindIt(GameTestHelper helper) {
        BlockPos rearPos = DETECTOR_POS.relative(FRONT.getOpposite());
        helper.setBlock(DETECTOR_POS,
            CNGBlocks.ENTITY_DETECTOR_BLOCK.getDefaultState().setValue(EntityDetectorBlock.FACING, FRONT));
        spawnNoAiEntity(helper, EntityType.COW, rearPos);

        helper.runAtTickTime(3, () -> {
            helper.assertTrue(!helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
                "Expected the entity detector to ignore entities behind the detection face");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 30)
    public static void entityDetectorRespectsConfiguredEntityCount(GameTestHelper helper) {
        BlockPos targetPos = DETECTOR_POS.relative(FRONT);
        helper.setBlock(DETECTOR_POS,
            CNGBlocks.ENTITY_DETECTOR_BLOCK.getDefaultState().setValue(EntityDetectorBlock.FACING, FRONT));

        EntityDetectorBlockEntity blockEntity = requireDetector(helper);
        blockEntity.configure(1, 2, false);
        spawnNoAiEntity(helper, EntityType.COW, targetPos);

        helper.runAtTickTime(3, () -> helper.assertTrue(!helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
            "Expected the entity detector to stay unpowered until the configured entity count is met"));

        helper.runAtTickTime(4, () -> spawnNoAiEntity(helper, EntityType.SHEEP, targetPos));

        helper.runAtTickTime(7, () -> {
            helper.assertTrue(helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
                "Expected the entity detector to power once the configured entity count is met");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 30)
    public static void entityDetectorCanInvertItsSignal(GameTestHelper helper) {
        helper.setBlock(DETECTOR_POS,
            CNGBlocks.ENTITY_DETECTOR_BLOCK.getDefaultState().setValue(EntityDetectorBlock.FACING, FRONT));

        EntityDetectorBlockEntity blockEntity = requireDetector(helper);
        blockEntity.configure(0, 1, true);

        helper.runAtTickTime(3, () -> {
            helper.assertTrue(helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
                "Expected the inverted entity detector to power while no matching entities are present");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 30)
    public static void entityDetectorOnlyBlocksRedstoneOnDetectionFace(GameTestHelper helper) {
        BlockPos frontLampPos = DETECTOR_POS.relative(FRONT);
        BlockPos rearLampPos = DETECTOR_POS.relative(FRONT.getOpposite());
        BlockPos sideLampPos = DETECTOR_POS.relative(FRONT.getClockWise());
        helper.setBlock(DETECTOR_POS,
            CNGBlocks.ENTITY_DETECTOR_BLOCK.getDefaultState().setValue(EntityDetectorBlock.FACING, FRONT));
        helper.setBlock(frontLampPos, Blocks.REDSTONE_LAMP.defaultBlockState());
        helper.setBlock(rearLampPos, Blocks.REDSTONE_LAMP.defaultBlockState());
        helper.setBlock(sideLampPos, Blocks.REDSTONE_LAMP.defaultBlockState());

        EntityDetectorBlockEntity blockEntity = requireDetector(helper);
        blockEntity.configure(0, 1, true);

        helper.runAtTickTime(3, () -> {
            helper.assertTrue(helper.getBlockState(DETECTOR_POS).getValue(EntityDetectorBlock.POWERED),
                "Expected the entity detector to power while checking redstone-side behaviour");
            helper.assertTrue(!helper.getBlockState(frontLampPos).getValue(RedstoneLampBlock.LIT),
                "Expected the detection face lamp to stay dark");
            helper.assertTrue(helper.getBlockState(rearLampPos).getValue(RedstoneLampBlock.LIT),
                "Expected the rear face lamp to receive redstone power");
            helper.assertTrue(helper.getBlockState(sideLampPos).getValue(RedstoneLampBlock.LIT),
                "Expected side lamps to receive redstone power when the detector powers");
            helper.succeed();
        });
    }

    private static void setFilter(GameTestHelper helper, ItemStack stack) {
        FilteringBehaviour behaviour = BlockEntityBehaviour.get(helper.getLevel(), helper.absolutePos(DETECTOR_POS),
            FilteringBehaviour.TYPE);
        helper.assertTrue(behaviour != null, "Expected the entity detector to expose a filtering behaviour");
        behaviour.setFilter(stack);
    }

    private static void spawnNoAiEntity(GameTestHelper helper, EntityType<? extends LivingEntity> entityType,
        BlockPos pos) {
        LivingEntity entity = entityType.create(helper.getLevel());
        helper.assertTrue(entity != null, "Expected the entity detector test to create the requested entity type");
        if (entity instanceof Mob mob) {
            mob.setNoAi(true);
        }
        BlockPos absolutePos = helper.absolutePos(pos);
        entity.moveTo(absolutePos.getX() + 0.5d, absolutePos.getY(), absolutePos.getZ() + 0.5d, 0.0f, 0.0f);
        helper.getLevel().addFreshEntity(entity);
    }

    private static EntityDetectorBlockEntity requireDetector(GameTestHelper helper) {
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(DETECTOR_POS)) instanceof EntityDetectorBlockEntity,
            "Expected an entity detector block entity at the detector position");
        return (EntityDetectorBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(DETECTOR_POS));
    }
}