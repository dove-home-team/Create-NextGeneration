package io.github.dovehome.create.next.generation.blockies;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.ConnectedTextureBehaviour;
import io.github.dovehome.create.next.generation.client.CNGSpriteShifts;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public class FluidVaultCTBehaviour extends ConnectedTextureBehaviour.Base {
    @Override
    public CTSpriteShiftEntry getShift(BlockState state, Direction direction, TextureAtlasSprite sprite) {
        Axis vaultBlockAxis = FluidVaultBlock.getVaultBlockAxis(state);
        boolean medium = !FluidVaultBlock.isLarge(state);
        if (vaultBlockAxis == null) {
            return null;
        }

        if (direction.getAxis() == vaultBlockAxis) {
            return CNGSpriteShifts.FLUID_VAULT_FRONT.get(medium);
        }
        if (direction == Direction.UP) {
            return CNGSpriteShifts.FLUID_VAULT_TOP.get(medium);
        }
        if (direction == Direction.DOWN) {
            return CNGSpriteShifts.FLUID_VAULT_BOTTOM.get(medium);
        }

        return CNGSpriteShifts.FLUID_VAULT_SIDE.get(medium);
    }

    @Override
    protected Direction getUpDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
        Axis vaultBlockAxis = FluidVaultBlock.getVaultBlockAxis(state);
        boolean alongX = vaultBlockAxis == Axis.X;
        if (face.getAxis().isVertical() && alongX) {
            return super.getUpDirection(reader, pos, state, face).getClockWise();
        }
        if (face.getAxis() == vaultBlockAxis || face.getAxis().isVertical()) {
            return super.getUpDirection(reader, pos, state, face);
        }
        return Direction.fromAxisAndDirection(vaultBlockAxis, alongX ? AxisDirection.POSITIVE : AxisDirection.NEGATIVE);
    }

    @Override
    protected Direction getRightDirection(BlockAndTintGetter reader, BlockPos pos, BlockState state, Direction face) {
        Axis vaultBlockAxis = FluidVaultBlock.getVaultBlockAxis(state);
        if (face.getAxis().isVertical() && vaultBlockAxis == Axis.X) {
            return super.getRightDirection(reader, pos, state, face).getClockWise();
        }
        if (face.getAxis() == vaultBlockAxis || face.getAxis().isVertical()) {
            return super.getRightDirection(reader, pos, state, face);
        }
        return Direction.fromAxisAndDirection(Axis.Y, face.getAxisDirection());
    }

    @Override
    public boolean connectsTo(BlockState state, BlockState other, BlockAndTintGetter reader, BlockPos pos,
                              BlockPos otherPos, Direction face) {
        return FluidVaultBlock.isVault(state)
            && FluidVaultBlock.isVault(other)
            && FluidVaultBlock.getVaultBlockAxis(state) == FluidVaultBlock.getVaultBlockAxis(other)
            && ConnectivityHandler.isConnected(reader, pos, otherPos);
    }
}