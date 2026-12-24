//? if >=26 {
package dev.imb11.inventoryanimations.mixin;

import dev.imb11.inventoryanimations.render.InventoryAnimator;
import dev.imb11.inventoryanimations.render.GuiFade;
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
    private void inventoryAnimations$trackPicture(PictureInPictureRenderState state, CallbackInfo ci) {
        InventoryAnimator.trackPicture(state);
    }

    @ModifyVariable(method = "addGuiElement", at = @At("HEAD"), argsOnly = true)
    private GuiElementRenderState inventoryAnimations$fadeElement(GuiElementRenderState element) {
        return GuiFade.element(element);
    }

    @Inject(method = "addItem", at = @At("HEAD"))
    private void inventoryAnimations$fadeItem(GuiItemRenderState item, CallbackInfo ci) {
        GuiFade.trackItem(item);
    }

    @Inject(method = "reset", at = @At("TAIL"))
    private void inventoryAnimations$resetFade(CallbackInfo ci) {
        GuiFade.reset();
    }
}
//?}
