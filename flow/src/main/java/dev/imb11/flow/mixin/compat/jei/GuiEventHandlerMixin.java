package dev.imb11.flow.mixin.compat.jei;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.imb11.flow.render.FlowAnimator;
import dev.imb11.flow.render.GuiFade;
import mezz.jei.gui.events.GuiEventHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiEventHandler.class)
public abstract class GuiEventHandlerMixin {
    @WrapMethod(method = "drawForScreenBackground")
    private void flow$fadeBackground(Screen screen, GuiGraphicsExtractor graphics, Operation<Void> original) {
        GuiFade.run(FlowAnimator.fade(), () -> original.call(screen, graphics));
    }

    @WrapMethod(method = "drawForScreenForeground")
    private void flow$fadeForeground(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, Operation<Void> original) {
        GuiFade.run(FlowAnimator.fade(), () -> original.call(screen, graphics, mouseX, mouseY));
    }
}
