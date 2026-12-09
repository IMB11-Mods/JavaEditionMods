package dev.imb11.skinshuffle.mixin;

import dev.imb11.skinshuffle.client.gui.renderer.InstancedGuiEntityRenderState;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PictureInPictureRenderer.class)
public class PictureInPictureRendererMixin {
    @Unique
    private float skinshuffle$blitAlpha = 1.0F;

    @Inject(method = "blitTexture", at = @At("HEAD"))
    private void captureAlpha(PictureInPictureRenderState renderState, GuiRenderState guiRenderState, CallbackInfo ci) {
        this.skinshuffle$blitAlpha = renderState instanceof InstancedGuiEntityRenderState state ? state.getAlpha() : 1.0F;
    }

    @ModifyArg(method = "blitTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/gui/BlitRenderState;<init>"), index = 11)
    private int applyAlpha(int color) {
        float alpha = this.skinshuffle$blitAlpha;
        return ARGB.multiply(color, ARGB.colorFromFloat(alpha, alpha, alpha, alpha));
    }
}
