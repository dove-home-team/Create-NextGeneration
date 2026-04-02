package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.content.redstone.link.RedstoneLinkBlock;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import io.github.dovehome.create.next.generation.redstone.IWirelessSignalFilterLink;
import io.github.dovehome.create.next.generation.redstone.WirelessSignalFilterSlot;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = RedstoneLinkBlockEntity.class, remap = false)
public class MixinRedstoneLinkBlockEntity implements IWirelessSignalFilterLink {
    @Shadow
    private boolean receivedSignalChanged;

    @Shadow
    private int receivedSignal;

    @Shadow
    private boolean transmitter;

    @Unique
    private boolean createnextgeneration$hasWirelessSignalFilter;

    @Unique
    private int createnextgeneration$rawReceivedSignal;

    @Unique
    private ScrollValueBehaviour createnextgeneration$requiredSignalStrength;

    @Inject(method = "addBehaviours", at = @At("TAIL"))
    private void createnextgeneration$addWirelessSignalFilterBehaviour(List<BlockEntityBehaviour> behaviours, CallbackInfo ci) {
        ScrollValueBehaviour behaviour = new ScrollValueBehaviour(
            Component.translatable("createnextgeneration.redstone_link.signal_strength"),
            (SmartBlockEntity) (Object) this,
            new WirelessSignalFilterSlot())
            .between(0, 15)
            .requiresWrench()
            .withCallback($ -> createnextgeneration$refreshFilteredSignal())
            .onlyActiveWhen(() -> createnextgeneration$hasWirelessSignalFilter && !transmitter);
        behaviour.value = 15;
        createnextgeneration$requiredSignalStrength = behaviour;
        behaviours.add(behaviour);
    }

    @Inject(method = "setSignal", at = @At("HEAD"), cancellable = true)
    private void createnextgeneration$filterIncomingSignal(int power, CallbackInfo ci) {
        createnextgeneration$rawReceivedSignal = power;
        if (!createnextgeneration$hasWirelessSignalFilter) {
            return;
        }

        int filteredSignal = createnextgeneration$filterSignal(power);
        if (receivedSignal != filteredSignal) {
            receivedSignalChanged = true;
        }
        receivedSignal = filteredSignal;
        ci.cancel();
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void createnextgeneration$writeWirelessSignalFilter(CompoundTag compound, boolean clientPacket,
                                                                CallbackInfo ci) {
        if (createnextgeneration$hasWirelessSignalFilter) {
            compound.putBoolean("CNGWirelessSignalFilter", true);
        }
        compound.putInt("CNGWirelessSignalFilterRawSignal", createnextgeneration$rawReceivedSignal);
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void createnextgeneration$readWirelessSignalFilter(CompoundTag compound, boolean clientPacket,
                                                               CallbackInfo ci) {
        createnextgeneration$hasWirelessSignalFilter = compound.getBoolean("CNGWirelessSignalFilter");
        createnextgeneration$rawReceivedSignal = compound.contains("CNGWirelessSignalFilterRawSignal")
            ? compound.getInt("CNGWirelessSignalFilterRawSignal")
            : receivedSignal;
    }

    @Override
    public boolean cng$hasWirelessSignalFilter() {
        return createnextgeneration$hasWirelessSignalFilter;
    }

    @Override
    public void cng$installWirelessSignalFilter() {
        if (createnextgeneration$hasWirelessSignalFilter) {
            return;
        }

        createnextgeneration$hasWirelessSignalFilter = true;
        createnextgeneration$refreshFilteredSignal();
    }

    @Override
    public int cng$getRequiredSignalStrength() {
        return createnextgeneration$requiredSignalStrength == null ? 15
            : createnextgeneration$requiredSignalStrength.getValue();
    }

    @Override
    public void cng$setRequiredSignalStrength(int signalStrength) {
        if (createnextgeneration$requiredSignalStrength != null) {
            createnextgeneration$requiredSignalStrength.setValue(signalStrength);
        }
    }

    @Unique
    private int createnextgeneration$filterSignal(int signalStrength) {
        return signalStrength == cng$getRequiredSignalStrength() ? 15 : 0;
    }

    @Unique
    private void createnextgeneration$refreshFilteredSignal() {
        RedstoneLinkBlockEntity link = (RedstoneLinkBlockEntity) (Object) this;
        if (link.getLevel() == null || link.getLevel().isClientSide) {
            return;
        }

        int expectedSignal = createnextgeneration$hasWirelessSignalFilter
            ? createnextgeneration$filterSignal(createnextgeneration$rawReceivedSignal)
            : createnextgeneration$rawReceivedSignal;
        if (receivedSignal != expectedSignal) {
            receivedSignalChanged = true;
        }
        receivedSignal = expectedSignal;

        link.setChanged();
        if (!transmitter) {
            BlockState blockState = link.getBlockState();
            boolean shouldPower = receivedSignal > 0;
            if (blockState.getValue(RedstoneLinkBlock.POWERED) != shouldPower) {
                receivedSignalChanged = true;
                link.getLevel().setBlockAndUpdate(link.getBlockPos(),
                    blockState.setValue(RedstoneLinkBlock.POWERED, shouldPower));
                blockState = link.getBlockState();
            }

            if (receivedSignalChanged) {
                link.updateSelfAndAttached(blockState);
            }
        }

        link.sendData();
    }
}