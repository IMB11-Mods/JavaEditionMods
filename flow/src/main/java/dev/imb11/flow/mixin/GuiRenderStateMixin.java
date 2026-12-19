package dev.imb11.flow.mixin;

import dev.imb11.flow.render.FlowAnimator;
import dev.imb11.flow.render.GuiFade;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderState.class)
public abstract class GuiRenderStateMixin {
    @Inject(method = "addPicturesInPictureState", at = @At("HEAD"))
    private void flow$trackPicture(PictureInPictureRenderState state, CallbackInfo ci) {
        FlowAnimator.trackPicture(state);
    }

    @ModifyVariable(method = "addGuiElement", at = @At("HEAD"), argsOnly = true)
    private GuiElementRenderState flow$fadeElement(GuiElementRenderState element) {
        return GuiFade.element(element);
    }

    @Inject(method = "addItem", at = @At("HEAD"))
    private void flow$fadeItem(GuiItemRenderState item, CallbackInfo ci) {
        GuiFade.trackItem(item);
    }

    @Inject(method = "reset", at = @At("TAIL"))
    private void flow$resetFade(CallbackInfo ci) {
        GuiFade.reset();
    }
}
