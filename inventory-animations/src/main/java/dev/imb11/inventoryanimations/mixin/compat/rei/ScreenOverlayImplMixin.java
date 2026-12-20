package dev.imb11.inventoryanimations.mixin.compat.rei;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.imb11.inventoryanimations.render.InventoryAnimator;
import dev.imb11.inventoryanimations.render.GuiFade;
import me.shedaniel.rei.api.client.gui.compat.GuiGraphics;
import me.shedaniel.rei.impl.client.gui.ScreenOverlayImpl;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ScreenOverlayImpl.class)
public abstract class ScreenOverlayImplMixin {
    @WrapMethod(method = {"render", "lateRender"})
    private void inventoryAnimations$fade(GuiGraphics graphics, int mouseX, int mouseY, float delta, Operation<Void> original) {
        GuiFade.run(InventoryAnimator.fade(), () -> original.call(graphics, mouseX, mouseY, delta));
    }
}
