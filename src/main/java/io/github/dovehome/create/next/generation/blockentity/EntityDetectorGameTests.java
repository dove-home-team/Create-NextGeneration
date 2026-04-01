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
}