package io.github.dovehome.create.next.generation.mixin;


import com.simibubi.create.content.fluids.tank.BoilerData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = BoilerData.class, remap = false)
public class MixinBoilerData {


    @Shadow
    @Final
    private static int waterSupplyPerLevel;

    @ModifyConstant(method = {
            "getMaxHeatLevelForBoilerSize",
            "getHeatLevelTextComponent",
            "getMaxHeatLevelForWaterSupply",
            "barComponent",
            "tick"
    }, constant = @Constant(intValue = 18))
    private static int modify_max_boiler_size(int constant) {
        return 36;
    }

    @ModifyConstant(method = "tick", constant = @Constant(floatValue = 200.0f))
    private static float modify_max_water_level(float constant) {
        return 40 * waterSupplyPerLevel;
    }

}
