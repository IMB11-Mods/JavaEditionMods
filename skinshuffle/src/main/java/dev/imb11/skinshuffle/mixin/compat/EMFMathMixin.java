package dev.imb11.skinshuffle.mixin.compat;

import dev.imb11.skinshuffle.client.gui.renderer.PreviewRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import traben.entity_model_features.models.animation.math.EMFMath;

@Pseudo
@Mixin(value = EMFMath.class, remap = false)
public class EMFMathMixin {
    @Inject(method = "getHeadYaw", at = @At("HEAD"), cancellable = true, require = 0)
    private static void skinshuffle$previewHeadYaw(CallbackInfoReturnable<Float> cir) {
        var state = PreviewRenderContext.state();
        if (state != null) cir.setReturnValue(Mth.wrapDegrees(state.yRot));
    }

    @Inject(method = "getHeadPitch", at = @At("HEAD"), cancellable = true, require = 0)
    private static void skinshuffle$previewHeadPitch(CallbackInfoReturnable<Float> cir) {
        var state = PreviewRenderContext.state();
        if (state != null) cir.setReturnValue(state.xRot);
    }

    @Inject(method = "getAge", at = @At("HEAD"), cancellable = true, require = 0)
    private static void skinshuffle$previewAge(CallbackInfoReturnable<Float> cir) {
        var state = PreviewRenderContext.state();
        if (state != null) cir.setReturnValue(state.ageInTicks % 27720F);
    }

    @Inject(method = "getFrameTime", at = @At("HEAD"), cancellable = true, require = 0)
    private static void skinshuffle$previewFrameTime(CallbackInfoReturnable<Float> cir) {
        if (PreviewRenderContext.state() != null) {
            cir.setReturnValue(Math.max(Minecraft.getInstance().getDeltaTracker().getRealtimeDeltaTicks() / 20F, 1.0E-9F));
        }
    }

    @Inject(method = "getEntityVariable", at = @At("HEAD"), cancellable = true, require = 0)
    private static void skinshuffle$previewGetVariable(String variable, float defaultValue, CallbackInfoReturnable<Float> cir) {
        var variables = PreviewRenderContext.variables();
        if (variables != null) cir.setReturnValue(variables.getOrDefault(variable, defaultValue));
    }

    @Inject(method = "setEntityVariable", at = @At("HEAD"), cancellable = true, require = 0)
    private static void skinshuffle$previewSetVariable(String variable, float value, CallbackInfo ci) {
        var variables = PreviewRenderContext.variables();
        if (variables != null) {
            variables.put(variable, value);
            ci.cancel();
        }
    }
}
