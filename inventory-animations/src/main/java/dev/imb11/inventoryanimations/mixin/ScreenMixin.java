//? if <26 {
/*package dev.imb11.inventoryanimations.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.imb11.inventoryanimations.render.InventoryAnimator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @WrapWithCondition(method = "renderTransparentBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fillGradient(IIIIII)V"))
    private boolean inventoryAnimations$replaceGradient(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int top, int bottom) {
        return !InventoryAnimator.ownsBackground(this);
    }
}
*///?}
