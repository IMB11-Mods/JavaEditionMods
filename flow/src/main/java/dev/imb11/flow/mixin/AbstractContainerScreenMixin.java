package dev.imb11.flow.mixin;

import dev.imb11.flow.render.FlowAnimator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen {
    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Override
    public void extractTransparentBackground(GuiGraphicsExtractor graphics) {
        if (FlowAnimator.ownsBackground(this)) return;
        super.extractTransparentBackground(graphics);
    }

    @Inject(method = {"mouseClicked", "mouseReleased", "mouseDragged", "keyPressed"}, at = @At("HEAD"), cancellable = true)
    private void flow$blockInputWhileClosing(CallbackInfoReturnable<Boolean> cir) {
        if (FlowAnimator.isClosing(this)) {
            cir.setReturnValue(true);
        }
    }

    // 26.4 clicks the keyboard-selected slot on key release; skip that while closing and report
    // the release as unhandled so it still reaches KeyboardHandler.
    //? if >=26.4 {
    /*@Inject(method = "keyReleased", at = @At("HEAD"), cancellable = true)
    private void flow$passKeyReleaseWhileClosing(CallbackInfoReturnable<Boolean> cir) {
        if (FlowAnimator.isClosing(this)) {
            cir.setReturnValue(false);
        }
    }
    *///?}
}
