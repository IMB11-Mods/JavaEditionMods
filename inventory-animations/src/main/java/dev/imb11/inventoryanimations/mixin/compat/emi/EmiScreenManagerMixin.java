package dev.imb11.inventoryanimations.mixin.compat.emi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.screen.EmiScreenManager;
import dev.imb11.inventoryanimations.render.GuiFade;
import dev.imb11.inventoryanimations.render.InventoryAnimator;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EmiScreenManager.class)
public abstract class EmiScreenManagerMixin {
    @WrapMethod(method = {"drawBackground", "render", "drawForeground"})
    private static void inventoryAnimations$fade(EmiDrawContext context, int mouseX, int mouseY, float delta, Operation<Void> original) {
        context.push();
        InventoryAnimator.removeOffset(context.matrices());
        GuiFade.run(InventoryAnimator.fade(), () -> original.call(context, mouseX, mouseY, delta));
        context.pop();
    }
}
