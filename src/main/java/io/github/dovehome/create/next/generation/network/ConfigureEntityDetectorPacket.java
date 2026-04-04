package io.github.dovehome.create.next.generation.network;

import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import io.github.dovehome.create.next.generation.blockentity.EntityDetectorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public class ConfigureEntityDetectorPacket extends BlockEntityConfigurationPacket<EntityDetectorBlockEntity> {
    private int offWhenBelow;
    private int onWhenAbove;
    private boolean inverted;

    public ConfigureEntityDetectorPacket(BlockPos pos, int offWhenBelow, int onWhenAbove, boolean inverted) {
        super(pos);
        this.offWhenBelow = offWhenBelow;
        this.onWhenAbove = onWhenAbove;
        this.inverted = inverted;
    }

    public ConfigureEntityDetectorPacket(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    protected void writeSettings(FriendlyByteBuf buffer) {
        buffer.writeVarInt(offWhenBelow);
        buffer.writeVarInt(onWhenAbove);
        buffer.writeBoolean(inverted);
    }

    @Override
    protected void readSettings(FriendlyByteBuf buffer) {
        offWhenBelow = buffer.readVarInt();
        onWhenAbove = buffer.readVarInt();
        inverted = buffer.readBoolean();
    }

    @Override
    protected void applySettings(EntityDetectorBlockEntity be) {
        be.configure(offWhenBelow, onWhenAbove, inverted);
    }
}