package dev.imb11.inventoryanimations.mixin.compat.jei;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.imb11.inventoryanimations.render.InventoryAnimator;
import dev.imb11.inventoryanimations.render.GuiFade;
import mezz.jei.gui.events.GuiEventHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
//? if <26
//import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiEventHandler.class)
public abstract class GuiEventHandlerMixin {
    //? if >=26 {
    @WrapMethod(method = "drawForScreenBackground")
    //?} else {
    /*@WrapMethod(method = "drawForScreenBackground", require = 0)
    *///?}
    private void inventoryAnimations$fadeBackground(Screen screen, GuiGraphicsExtractor graphics, Operation<Void> original) {
        GuiFade.run(InventoryAnimator.fade(), () -> original.call(screen, graphics));
    }

    //? if >=26 {
    @WrapMethod(method = "drawForScreenForeground")
    //?} else {
    /*@WrapMethod(method = {"drawForScreenForeground", "drawForScreen"}, require = 0)
    *///?}
    //? if >=26.4 {
    private void inventoryAnimations$fadeForeground(Screen screen, GuiGraphicsExtractor graphics, Operation<Void> original) {
        GuiFade.run(InventoryAnimator.fade(), () -> original.call(screen, graphics));
    }
    //?} else {
    /*private void inventoryAnimations$fadeForeground(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, Operation<Void> original) {
        GuiFade.run(InventoryAnimator.fade(), () -> original.call(screen, graphics, mouseX, mouseY));
    }
    *///?}

    //? if <26 {
    /*@WrapMethod(method = {"drawForContainerScreen", "onDrawForeground"}, require = 0)
    private void inventoryAnimations$fadeContainerForeground(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, Operation<Void> original) {
        GuiFade.run(InventoryAnimator.fade(), () -> original.call(screen, graphics, mouseX, mouseY));
    }

    @WrapMethod(method = "onDrawScreenPost", require = 0)
    private void inventoryAnimations$fadeScreen(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, Operation<Void> original) {
        graphics.pose().pushPose();
        InventoryAnimator.removeOffset(graphics.pose());
        GuiFade.run(InventoryAnimator.fade(), () -> original.call(screen, graphics, mouseX, mouseY));
        graphics.pose().popPose();
    }
    *///?}
}
