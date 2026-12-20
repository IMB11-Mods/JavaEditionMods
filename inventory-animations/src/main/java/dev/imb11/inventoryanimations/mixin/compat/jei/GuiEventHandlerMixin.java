package dev.imb11.inventoryanimations.mixin.compat.jei;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.imb11.inventoryanimations.render.InventoryAnimator;
import dev.imb11.inventoryanimations.render.GuiFade;
import mezz.jei.gui.events.GuiEventHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiEventHandler.class)
public abstract class GuiEventHandlerMixin {
    @WrapMethod(method = "drawForScreenBackground")
    private void inventoryAnimations$fadeBackground(Screen screen, GuiGraphicsExtractor graphics, Operation<Void> original) {
        GuiFade.run(InventoryAnimator.fade(), () -> original.call(screen, graphics));
    }

    @WrapMethod(method = "drawForScreenForeground")
    private void inventoryAnimations$fadeForeground(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, Operation<Void> original) {
        GuiFade.run(InventoryAnimator.fade(), () -> original.call(screen, graphics, mouseX, mouseY));
    }
}
