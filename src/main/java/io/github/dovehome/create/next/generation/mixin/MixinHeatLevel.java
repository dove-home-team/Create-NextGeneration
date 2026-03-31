package io.github.dovehome.create.next.generation.mixin;


import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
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

@Mixin(value = BlazeBurnerBlock.HeatLevel.class, remap = false)
public abstract class MixinHeatLevel {

    @Invoker("<init>")
    public static BlazeBurnerBlock.HeatLevel creative$generation$init(String name, int ordinal) {
        throw new AssertionError();
    }

    @Unique
    private static BlazeBurnerBlock.HeatLevel[] creative$generation$getValues() {
        Field field = creative$generation$getValuesField();
        Unsafe unsafe = creative$generation$getUnsafe();
        return (BlazeBurnerBlock.HeatLevel[]) unsafe.getObject(unsafe.staticFieldBase(field), unsafe.staticFieldOffset(field));
    }

    @Unique
    private static void creative$generation$setValues(BlazeBurnerBlock.HeatLevel[] values) {
        Field field = creative$generation$getValuesField();
        Unsafe unsafe = creative$generation$getUnsafe();
        unsafe.putObject(unsafe.staticFieldBase(field), unsafe.staticFieldOffset(field), values);
    }

    @Unique
    private static Field creative$generation$getValuesField() {
        try {
            Field field = BlazeBurnerBlock.HeatLevel.class.getDeclaredField("$VALUES");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to access BlazeBurner heat levels", exception);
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
        HeatLevelEx.HOT_HEATED = creative$generation$add("HOT_HEATED");
        HeatLevelEx.OVERLOAD = creative$generation$add("OVERLOAD");
        HeatLevelEx.COLLAPSE = creative$generation$add("COLLAPSE");

        HeatLevelEx.DRAGON_BREATH = creative$generation$add("DRAGON_BREATH");
        HeatLevelEx.GHOST = creative$generation$add("GHOST");
        HeatLevelEx.GENTLY_PERMANENT = creative$generation$add("GENTLY_PERMANENT");
        HeatLevelEx.GENTLY = creative$generation$add("GENTLY");
    }

    @Unique
    private static BlazeBurnerBlock.HeatLevel creative$generation$add(String key) {
        BlazeBurnerBlock.HeatLevel[] values = creative$generation$getValues();
        int ordinal = values.length;
        BlazeBurnerBlock.HeatLevel[] expandedValues = Arrays.copyOf(values, ordinal + 1);
        BlazeBurnerBlock.HeatLevel ret = creative$generation$init(key, ordinal);
        expandedValues[ordinal] = ret;
        creative$generation$setValues(expandedValues);
        return ret;
    }

    @Inject(method = "isAtLeast", at = @At("HEAD"), cancellable = true)
    public void inject_isAtLeast(BlazeBurnerBlock.HeatLevel heatLevel, CallbackInfoReturnable<Boolean> cir) {
        boolean ret = HeatLevelEx.getActualIndex((BlazeBurnerBlock.HeatLevel) (Object) this) >= HeatLevelEx.getActualIndex(heatLevel);
        cir.setReturnValue(ret);
        cir.cancel();
    }

    @Inject(method = "nextActiveLevel", at = @At("HEAD"), cancellable = true)
    public void inject_nextActiveLevel(CallbackInfoReturnable<BlazeBurnerBlock.HeatLevel> cir) {
        int index = HeatLevelEx.getActualIndex((BlazeBurnerBlock.HeatLevel) (Object) this);
        BlazeBurnerBlock.HeatLevel ret = HeatLevelEx.byActualIndex((index % (HeatLevelEx.levelCount() - 1) + 1));
        cir.setReturnValue(ret);
    }

}
