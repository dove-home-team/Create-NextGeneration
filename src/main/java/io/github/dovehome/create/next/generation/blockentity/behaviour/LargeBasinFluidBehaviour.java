package io.github.dovehome.create.next.generation.blockentity.behaviour;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import io.github.dovehome.create.next.generation.mixin.TankSegmentAccessor;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;

public class LargeBasinFluidBehaviour extends SmartFluidTankBehaviour {
    public LargeBasinFluidBehaviour(BehaviourType<SmartFluidTankBehaviour> type, SmartBlockEntity be, int tanks, int tankCapacity, boolean enforceVariety) {
        super(type, be, tanks, tankCapacity, enforceVariety);
        this.enforceVariety = enforceVariety;
    }

    private final boolean enforceVariety;


    public void resize(int tanks, int tankCapacity) {
        TankSegment[] tankSegments = new TankSegment[tanks];
        IFluidHandler[] handlers = new IFluidHandler[tanks];
        for (int i = 0; i < tanks; i++) {
            TankSegment tankSegment = new TankSegment(tankCapacity);
            tankSegments[i] = tankSegment;
            handlers[i] = ((TankSegmentAccessor) tankSegment).getTank();
        }
        this.tanks = tankSegments;
        LazyOptional<? extends IFluidHandler> oldCap = this.capability;
        capability = LazyOptional.of(() -> new InternalFluidHandler(handlers, enforceVariety));
        oldCap.invalidate();
    }

}
