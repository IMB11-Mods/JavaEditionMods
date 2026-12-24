package dev.imb11.mixins;

import dev.imb11.client.renderer.projection.ProjectionRenderContext;
//~ if >=26.4 'state.GameRenderState' -> 'GameRenderer'
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//~ if >=26.4 'GameRenderState' -> 'GameRenderer'
@Mixin(GameRenderer.class)
abstract class GameRenderStateMixin {
    //~ if >=26.4 'useShaderTransparency' -> 'useImprovedTransparency'
    @Inject(method = "useImprovedTransparency", at = @At("HEAD"), cancellable = true)
    private void glass$useForwardTransparency(CallbackInfoReturnable<Boolean> callbackInfo) {
        if (ProjectionRenderContext.isActive()) {
            callbackInfo.setReturnValue(false);
        }
    }
}
