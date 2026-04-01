package io.github.dovehome.create.next.generation.blockentity;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import io.github.dovehome.create.next.generation.CNGBlocks;
import io.github.dovehome.create.next.generation.CreateNextGeneration;
import io.github.dovehome.create.next.generation.blockies.FluidVaultBlock;
import io.github.dovehome.create.next.generation.config.CreateNextGenerationConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Method;

@GameTestHolder(CreateNextGeneration.MODID)
@PrefixGameTestTemplate(false)
public class FasterMechanicalPumpGameTests {
    private static final BlockPos NORMAL_PUMP_POS = new BlockPos(1, 1, 1);
    private static final BlockPos FAST_PUMP_POS = new BlockPos(1, 1, 3);
    private static final Direction FLOW_DIRECTION = Direction.EAST;
    private static final float EPSILON = 0.001f;

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 60)
    public static void fasterMechanicalPumpProducesMorePressureThanVanillaPump(GameTestHelper helper) {
        int previousMultiplier = CreateNextGenerationConfig.fasterMechanicalPumpSpeedMultiplier();

        placeRig(helper, NORMAL_PUMP_POS,
                AllBlocks.MECHANICAL_PUMP.getDefaultState().setValue(PumpBlock.FACING, FLOW_DIRECTION));
        placeRig(helper, FAST_PUMP_POS,
                CNGBlocks.FASTER_MECHANICAL_PUMP.getDefaultState().setValue(PumpBlock.FACING, FLOW_DIRECTION));

        helper.runAtTickTime(5, () -> {
            CreateNextGenerationConfig.FASTER_MECHANICAL_PUMP_SPEED_MULTIPLIER.set(2);
            applyPumpPressure(helper, NORMAL_PUMP_POS, 32);
            applyPumpPressure(helper, FAST_PUMP_POS, 32);
            CreateNextGenerationConfig.FASTER_MECHANICAL_PUMP_SPEED_MULTIPLIER.set(previousMultiplier);
        });

        helper.runAtTickTime(6, () -> {
            float normalPressure = readPipePressure(helper, pipePos(NORMAL_PUMP_POS), FLOW_DIRECTION.getOpposite());
            float fastPressure = readPipePressure(helper, pipePos(FAST_PUMP_POS), FLOW_DIRECTION.getOpposite());

            helper.assertTrue(Math.abs(normalPressure - 32f) < EPSILON,
                "Expected the vanilla pump to apply pressure equal to its configured speed");
            helper.assertTrue(Math.abs(fastPressure - 64f) < EPSILON,
                "Expected the faster mechanical pump to double the applied pressure at the default multiplier");
            helper.assertTrue(fastPressure > normalPressure,
                "Expected the faster mechanical pump to apply more pressure than the vanilla pump at the same input speed");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "forge", template = "empty5x4x5", timeoutTicks = 60)
    public static void fasterMechanicalPumpRespectsConfiguredMultiplier(GameTestHelper helper) {
        int previousMultiplier = CreateNextGenerationConfig.fasterMechanicalPumpSpeedMultiplier();

        placeRig(helper, NORMAL_PUMP_POS,
                CNGBlocks.FASTER_MECHANICAL_PUMP.getDefaultState().setValue(PumpBlock.FACING, FLOW_DIRECTION));

        helper.runAtTickTime(5, () -> {
            CreateNextGenerationConfig.FASTER_MECHANICAL_PUMP_SPEED_MULTIPLIER.set(3);
            applyPumpPressure(helper, NORMAL_PUMP_POS, 16);
            CreateNextGenerationConfig.FASTER_MECHANICAL_PUMP_SPEED_MULTIPLIER.set(previousMultiplier);
        });

        helper.runAtTickTime(6, () -> {
            float pressure = readPipePressure(helper, pipePos(NORMAL_PUMP_POS), FLOW_DIRECTION.getOpposite());
            helper.assertTrue(Math.abs(pressure - 48f) < EPSILON,
                "Expected the faster mechanical pump to scale pressure with the configured multiplier");
            helper.succeed();
        });
    }

    private static void placeRig(GameTestHelper helper, BlockPos pumpPos, BlockState pumpState) {
        helper.setBlock(pumpPos, pumpState);
        helper.setBlock(pipePos(pumpPos),
                AllBlocks.FLUID_PIPE.getDefaultState()
                        .setValue(FluidPipeBlock.PROPERTY_BY_DIRECTION.get(FLOW_DIRECTION.getOpposite()), true)
                        .setValue(FluidPipeBlock.PROPERTY_BY_DIRECTION.get(FLOW_DIRECTION), true));
        helper.setBlock(vaultPos(pumpPos),
                io.github.dovehome.create.next.generation.blockies.CNGBlocks.FLUID_VAULT.getDefaultState()
                        .setValue(FluidVaultBlock.HORIZONTAL_AXIS, FLOW_DIRECTION.getAxis()));
    }

    private static void applyPumpPressure(GameTestHelper helper, BlockPos relativePos, float speed) {
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(relativePos));
        helper.assertTrue(blockEntity instanceof PumpBlockEntity,
                "Expected a pump block entity at " + relativePos);
        if (!(blockEntity instanceof PumpBlockEntity pump)) {
            return;
        }

        pump.setSpeed(speed);
        distributePressure(pump, FLOW_DIRECTION);
    }

    private static float readPipePressure(GameTestHelper helper, BlockPos relativePos, Direction side) {
        FluidTransportBehaviour behaviour = BlockEntityBehaviour.get(helper.getLevel(), helper.absolutePos(relativePos),
                FluidTransportBehaviour.TYPE);
        helper.assertTrue(behaviour != null, "Expected fluid transport behaviour at " + relativePos);
        if (behaviour == null) {
            return 0;
        }

        PipeConnection connection = behaviour.getConnection(side);
        helper.assertTrue(connection != null && connection.hasPressure(),
                "Expected the pipe at " + relativePos + " to receive pressure on side " + side);
        if (connection == null) {
            return 0;
        }

        return Math.abs(connection.comparePressure());
    }

    private static void distributePressure(PumpBlockEntity pump, Direction side) {
        try {
            Method method = PumpBlockEntity.class.getDeclaredMethod("distributePressureTo", Direction.class);
            method.setAccessible(true);
            method.invoke(pump, side);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to invoke pump pressure distribution for GameTest", exception);
        }
    }

    private static BlockPos pipePos(BlockPos pumpPos) {
        return pumpPos.relative(FLOW_DIRECTION);
    }

    private static BlockPos vaultPos(BlockPos pumpPos) {
        return pipePos(pumpPos).relative(FLOW_DIRECTION);
    }
}