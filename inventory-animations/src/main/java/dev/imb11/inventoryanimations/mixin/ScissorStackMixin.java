//? if <26 {
/*package dev.imb11.inventoryanimations.mixin;

import dev.imb11.inventoryanimations.render.InventoryAnimator;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "net.minecraft.client.gui.GuiGraphicsExtractor$ScissorStack")
public abstract class ScissorStackMixin {
    @ModifyVariable(method = "push", at = @At("HEAD"), argsOnly = true)
    private ScreenRectangle inventoryAnimations$offsetScissor(ScreenRectangle area) {
        return InventoryAnimator.offsetScissor(area);
    }
}
*///?}
