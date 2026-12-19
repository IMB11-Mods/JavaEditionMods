package dev.imb11.flow.mixin;

import dev.imb11.flow.render.FlowAnimator;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderState.class)
public abstract class GuiRenderStateMixin {
    @Inject(method = "addPicturesInPictureState", at = @At("HEAD"))
    private void flow$trackPicture(PictureInPictureRenderState state, CallbackInfo ci) {
        FlowAnimator.trackPicture(state);
    }
}
