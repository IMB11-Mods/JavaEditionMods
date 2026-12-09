package dev.imb11.skinshuffle.mixin;

import dev.imb11.skinshuffle.client.gui.renderer.InstancedGuiEntityRenderState;
import dev.imb11.skinshuffle.client.gui.renderer.PreviewRenderContext;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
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

    @Inject(method = "prepare", at = @At("HEAD"))
    private void beginPreview(PictureInPictureRenderState renderState, GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, int guiScale, CallbackInfo ci) {
        //noinspection ConstantValue
        if (renderState instanceof GuiEntityRenderState entityState
                && entityState.renderState() instanceof AvatarRenderState avatarState
                && renderState instanceof InstancedGuiEntityRenderState instanced
                && instanced.getPreviewSkin() != null) {
            PreviewRenderContext.begin(instanced.getPreviewSkin(), avatarState);
        }
    }

    @Inject(method = "prepare", at = @At("RETURN"))
    private void endPreview(PictureInPictureRenderState renderState, GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, int guiScale, CallbackInfo ci) {
        PreviewRenderContext.end();
    }

    @Inject(method = "blitTexture", at = @At("HEAD"))
    private void captureAlpha(PictureInPictureRenderState renderState, GuiRenderState guiRenderState, CallbackInfo ci) {
        this.skinshuffle$blitAlpha = renderState instanceof InstancedGuiEntityRenderState state ? state.getAlpha() : 1.0F;
    }

    //? if >=26.4 {
    /*@ModifyArg(method = "blitTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/gui/BlitRenderState;<init>(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/client/gui/render/TextureSetup;Lorg/joml/Matrix3x2fc;IIIIFFFFILnet/minecraft/client/gui/navigation/ScreenRectangle;Lnet/minecraft/client/gui/navigation/ScreenRectangle;)V"), index = 11)
    *///?} elif >=26.3 {
    /*@ModifyArg(method = "blitTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/gui/BlitRenderState;<init>(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/client/gui/render/TextureSetup;Lorg/joml/Matrix3x2fc;IIIIFFFFILnet/minecraft/client/gui/navigation/ScreenRectangle;Lnet/minecraft/client/gui/navigation/ScreenRectangle;)V"), index = 11)
    *///?} else {
    @ModifyArg(method = "blitTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/gui/BlitRenderState;<init>(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/gui/render/TextureSetup;Lorg/joml/Matrix3x2fc;IIIIFFFFILnet/minecraft/client/gui/navigation/ScreenRectangle;Lnet/minecraft/client/gui/navigation/ScreenRectangle;)V"), index = 11)
    //?}
    private int applyAlpha(int color) {
        float alpha = this.skinshuffle$blitAlpha;
        return ARGB.multiply(color, ARGB.colorFromFloat(alpha, alpha, alpha, alpha));
    }
}
