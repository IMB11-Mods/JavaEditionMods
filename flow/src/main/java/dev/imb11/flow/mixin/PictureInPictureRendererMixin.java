package dev.imb11.flow.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.imb11.flow.render.FlowAnimator;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.joml.Matrix3x2fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PictureInPictureRenderer.class)
public abstract class PictureInPictureRendererMixin {
    @WrapOperation(method = "blitTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/gui/pip/PictureInPictureRenderState;pose()Lorg/joml/Matrix3x2fc;"))
    private Matrix3x2fc flow$offsetPicture(PictureInPictureRenderState state, Operation<Matrix3x2fc> original) {
        return FlowAnimator.picturePose(state, original.call(state));
    }
}
