package dev.imb11.inventoryanimations.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.imb11.inventoryanimations.render.InventoryAnimator;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyboardHandler;
//? if >=26
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    // The closing screen stays open while it eases out, and vanilla only feeds key mappings
    // when no screen is open. Feed them here so movement works during the animation.
    @Inject(method = "keyPress", at = @At("HEAD"))
    //? if >=26 {
    private void inventoryAnimations$passGameKeysWhileClosing(long handle, int action, KeyEvent event, CallbackInfo ci) {
    //?} else {
    /*private void inventoryAnimations$passGameKeysWhileClosing(long handle, int keyCode, int scanCode, int action, int modifiers, CallbackInfo ci) {
    *///?}
        if (!InventoryAnimator.isClosing()) return;

        //~ if >=26 'keyCode, scanCode' -> 'event'
        InputConstants.Key key = InputConstants.getKey(event);
        if (action == InputConstants.RELEASE) {
            KeyMapping.set(key, false);
            return;
        }

        KeyMapping.set(key, true);
        if (action == InputConstants.PRESS) {
            KeyMapping.click(key);
        }
    }
}
