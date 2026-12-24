//? if <26 {
/*package dev.imb11.inventoryanimations.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.imb11.inventoryanimations.render.GuiFade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSystem.class)
public abstract class RenderSystemMixin {
    @ModifyVariable(method = "_setShaderColor", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private static float inventoryAnimations$fadeShaderColor(float alpha) {
        return GuiFade.alpha(alpha);
    }

    @Inject(method = "disableBlend", at = @At("HEAD"), cancellable = true)
    private static void inventoryAnimations$keepBlending(CallbackInfo ci) {
        if (GuiFade.isFading()) {
            ci.cancel();
        }
    }
}
*///?}
