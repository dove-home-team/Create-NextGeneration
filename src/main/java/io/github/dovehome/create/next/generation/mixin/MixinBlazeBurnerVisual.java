package io.github.dovehome.create.next.generation.mixin;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerVisual;
import com.simibubi.create.content.processing.burner.ScrollInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import io.github.dovehome.create.next.generation.client.BlazeBurnerRenderHelper;
import io.github.dovehome.create.next.generation.data.HeatLevelEx;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.SpriteShiftEntry;
import net.minecraft.client.renderer.LightTexture;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlazeBurnerVisual.class, remap = false)
public abstract class MixinBlazeBurnerVisual extends AbstractBlockEntityVisual<BlazeBurnerBlockEntity> {

    @Shadow
    private BlazeBurnerBlock.HeatLevel heatLevel;

    @Shadow
    private ScrollInstance flame;

    private MixinBlazeBurnerVisual(VisualizationContext ctx, BlazeBurnerBlockEntity blockEntity, float partialTick) {
        super(ctx, blockEntity, partialTick);
    }

    @Unique
    private final ThreadLocal<BlazeBurnerBlock.HeatLevel> createnextgenerate$currentHeatLevel = new ThreadLocal<>();

    @Inject(method = "animate", at= @At(value = "INVOKE", target = "Lcom/simibubi/create/content/processing/burner/BlazeBurnerBlockEntity;getHeatLevelForRender()Lcom/simibubi/create/content/processing/burner/BlazeBurnerBlock$HeatLevel;"))
    private void inject_getHeatLevelForRender(float partialTicks, CallbackInfo ci) {
        BlazeBurnerBlock.HeatLevel heatLevel = blockEntity.getHeatLevelForRender();
        createnextgenerate$currentHeatLevel.set(heatLevel);
    }

    @Inject(method = "animate", at=@At("RETURN"))
    private void inject_animate_return(float partialTicks, CallbackInfo ci) {
        createnextgenerate$currentHeatLevel.set(BlazeBurnerBlock.HeatLevel.FADING);
    }

    /**
     * 重定向 blaze model 选择，使用自定义的模型
     */
    @Redirect(method = "animate", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/processing/burner/BlazeBurnerRenderer;getBlazeModel(Lcom/simibubi/create/content/processing/burner/BlazeBurnerBlock$HeatLevel;Z)Ldev/engine_room/flywheel/lib/model/baked/PartialModel;"))
    private PartialModel redirect_getBlazeModel(BlazeBurnerBlock.HeatLevel heatLevel, boolean validBlockAbove) {
        return BlazeBurnerRenderHelper.getBurnerModel(heatLevel, validBlockAbove);
    }

    /**
     * 重定向 blaze model 选择，使用自定义的模型
     */
    @Redirect(method = "animate", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/processing/burner/BlazeBurnerBlock$HeatLevel;isAtLeast(Lcom/simibubi/create/content/processing/burner/BlazeBurnerBlock$HeatLevel;)Z"))
    private boolean redirect_isAtLeast(BlazeBurnerBlock.HeatLevel instance, BlazeBurnerBlock.HeatLevel heatLevel) {
        return HeatLevelEx.isBurning(instance);
    }

    /**
     * 重定向 rods 模型创建，使用自定义的模型
     */
    @Redirect(method = "animate", at = @At(value = "FIELD", target = "Lcom/simibubi/create/AllPartialModels;BLAZE_BURNER_SUPER_RODS:Ldev/engine_room/flywheel/lib/model/baked/PartialModel;", opcode = Opcodes.GETSTATIC))
    private PartialModel redirect_rodsModel_superRods() {
        var heatLevel = createnextgenerate$currentHeatLevel.get();
        return BlazeBurnerRenderHelper.getRodModel1(heatLevel);
    }

    @Redirect(method = "animate", at = @At(value = "FIELD", target = "Lcom/simibubi/create/AllPartialModels;BLAZE_BURNER_RODS:Ldev/engine_room/flywheel/lib/model/baked/PartialModel;", opcode = Opcodes.GETSTATIC))
    private PartialModel redirect_rodsModel_rods() {
        var heatLevel = createnextgenerate$currentHeatLevel.get();
        return BlazeBurnerRenderHelper.getRodModel1(heatLevel);
    }

    @Redirect(method = "animate", at = @At(value = "FIELD", target = "Lcom/simibubi/create/AllPartialModels;BLAZE_BURNER_SUPER_RODS_2:Ldev/engine_room/flywheel/lib/model/baked/PartialModel;", opcode = Opcodes.GETSTATIC))
    private PartialModel redirect_rodsModel_superRods2() {
        var heatLevel = createnextgenerate$currentHeatLevel.get();
        return BlazeBurnerRenderHelper.getRodModel2(heatLevel);
    }

    @Redirect(method = "animate", at = @At(value = "FIELD", target = "Lcom/simibubi/create/AllPartialModels;BLAZE_BURNER_RODS_2:Ldev/engine_room/flywheel/lib/model/baked/PartialModel;", opcode = Opcodes.GETSTATIC))
    private PartialModel redirect_rodsModel_rods2() {
        var heatLevel = createnextgenerate$currentHeatLevel.get();
        return BlazeBurnerRenderHelper.getRodModel2(heatLevel);
    }

    /**
     * @author WarmthDawn
     * @reason the rendering is too complex to be done with redirect
     */
    @Overwrite
	private void setupFlameInstance() {
        float time = AnimationTickHolder.getRenderTime(level);
        SpriteShiftEntry flameSprite = BlazeBurnerRenderHelper.getFlameSprite(heatLevel);
		flame = instancerProvider().instancer(AllInstanceTypes.SCROLLING, Models.partial(AllPartialModels.BLAZE_BURNER_FLAME))
				.createInstance();

		flame.position(getVisualPosition())
				.light(LightTexture.FULL_BRIGHT);

		SpriteShiftEntry spriteShift = BlazeBurnerRenderHelper.getFlameSprite(heatLevel);
		float spriteWidth = spriteShift.getTarget()
				.getU1()
				- spriteShift.getTarget()
				.getU0();

		float spriteHeight = spriteShift.getTarget()
				.getV1()
				- spriteShift.getTarget()
				.getV0();

        float speed = BlazeBurnerRenderHelper.getFlameSpeed(heatLevel);

        double vScroll = BlazeBurnerRenderHelper.getBurnerVScroll(heatLevel, speed, 0, spriteHeight);

		flame.speedU = speed / 2;
        if(heatLevel == HeatLevelEx.COLLAPSE) {
            flame.speedV = speed / 1.5f;
        } else {
            flame.speedV = speed;
        }

        flame.offsetV = (float) vScroll;

		flame.scaleU = spriteWidth / 2;
		flame.scaleV = spriteHeight / 2;

		flame.diffU = spriteShift.getTarget().getU0() - spriteShift.getOriginal().getU0();
		flame.diffV = spriteShift.getTarget().getV0() - spriteShift.getOriginal().getV0();
	}
}
