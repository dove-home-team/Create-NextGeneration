package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import io.github.dovehome.create.next.generation.data.HeatConditionEx;
import io.github.dovehome.create.next.generation.data.HeatLevelEx;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sun.misc.Unsafe;

import java.util.Arrays;
import java.lang.reflect.Field;

@Mixin(value = HeatCondition.class, remap = false)
public abstract class MixinHeatCondition {

    @Invoker("<init>")
    public static HeatCondition creative$generation$init(String name, int ordinal, int color) {
        throw new AssertionError();
    }

    @Unique
    private static HeatCondition[] creative$generation$getValues() {
        Field field = creative$generation$getValuesField();
        Unsafe unsafe = creative$generation$getUnsafe();
        return (HeatCondition[]) unsafe.getObject(unsafe.staticFieldBase(field), unsafe.staticFieldOffset(field));
    }

    @Unique
    private static void creative$generation$setValues(HeatCondition[] values) {
        Field field = creative$generation$getValuesField();
        Unsafe unsafe = creative$generation$getUnsafe();
        unsafe.putObject(unsafe.staticFieldBase(field), unsafe.staticFieldOffset(field), values);
    }

    @Unique
    private static Field creative$generation$getValuesField() {
        try {
            Field field = HeatCondition.class.getDeclaredField("$VALUES");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to access Create heat conditions", exception);
        }
    }

    @Unique
    private static Unsafe creative$generation$getUnsafe() {
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return (Unsafe) field.get(null);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to access Unsafe", exception);
        }
    }


    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void inject_clinit(CallbackInfo ci) {
        HeatConditionEx.DRAGON_BREATHING = creative$generation$add("DRAGON_BREATHING", HeatLevelEx.Colors.DRAGON_BREATH);
        HeatConditionEx.GHOST_HEATED = creative$generation$add("GHOST_HEATED", HeatLevelEx.Colors.GHOST);
        HeatConditionEx.GENTLY_HEATED = creative$generation$add("GENTLY_HEATED", HeatLevelEx.Colors.GENTLY);
        HeatConditionEx.HOT_HEATED = creative$generation$add("HOT_HEATED", HeatLevelEx.Colors.HOT_HEATED);
        HeatConditionEx.OVERLOADED = creative$generation$add("OVERLOADED", HeatLevelEx.Colors.OVERLOAD);
        HeatConditionEx.COLLAPSED = creative$generation$add("COLLAPSED", HeatLevelEx.Colors.COLLAPSE);
    }

    @Unique
    private static HeatCondition creative$generation$add(String key, int color) {
        HeatCondition[] values = creative$generation$getValues();
        int ordinal = values.length;
        HeatCondition[] expandedValues = Arrays.copyOf(values, ordinal + 1);
        HeatCondition ret = creative$generation$init(key, ordinal, color);
        expandedValues[ordinal] = ret;
        creative$generation$setValues(expandedValues);
        return ret;
    }


    /**
     * @author WarmthDawn
     * @reason the heat level changed completely
     */
    @Overwrite
    public boolean testBlazeBurner(BlazeBurnerBlock.HeatLevel level) {
        HeatCondition thisObj = (HeatCondition) (Object) this;
        return HeatConditionEx.testHeat(thisObj, level, false);
    }

    @Inject(method = "visualizeAsBlazeBurner", at = @At("HEAD"), cancellable = true)
    public void inject_visualizeAsBlazeBurner(CallbackInfoReturnable<BlazeBurnerBlock.HeatLevel> cir) {
        HeatCondition thisObj = (HeatCondition) (Object) this;
        if (thisObj == HeatConditionEx.HOT_HEATED) {
            cir.setReturnValue(HeatLevelEx.HOT_HEATED);
        } else if (thisObj == HeatConditionEx.OVERLOADED) {
            cir.setReturnValue(HeatLevelEx.OVERLOAD);
        } else if (thisObj == HeatConditionEx.COLLAPSED) {
            cir.setReturnValue(HeatLevelEx.COLLAPSE);
        } else if (thisObj == HeatConditionEx.DRAGON_BREATHING) {
            cir.setReturnValue(HeatLevelEx.DRAGON_BREATH);
        } else if (thisObj == HeatConditionEx.GHOST_HEATED) {
            cir.setReturnValue(HeatLevelEx.GHOST);
        } else if (thisObj == HeatConditionEx.GENTLY_HEATED) {
            cir.setReturnValue(HeatLevelEx.GENTLY);
        } else {
            // use default logic
            return;
        }
        cir.cancel();

    }
}
