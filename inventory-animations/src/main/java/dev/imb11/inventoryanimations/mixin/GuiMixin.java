package dev.imb11.inventoryanimations.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.imb11.inventoryanimations.render.InventoryAnimator;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
//? if >=26 {
import net.minecraft.client.gui.Gui;
//?} else {
/*import net.minecraft.client.renderer.GameRenderer;
*///?}
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if neoforge {
/*import java.util.Stack;
*///?}

//? if >=26 {
@Mixin(Gui.class)
//?} else {
/*@Mixin(GameRenderer.class)
*///?}
public abstract class GuiMixin {
    //? if >=26 {
    @Inject(method = "setScreen", at = @At("HEAD"), order = 2000, cancellable = true)
    private void inventoryAnimations$setScreen(@Nullable Screen next, CallbackInfo ci) {
        if (InventoryAnimator.onSetScreen(((Gui) (Object) this).screen(), next)) {
            ci.cancel();
        }
    }
    //?}

    //? if neoforge && >=26.4 {
    /*@WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/ClientHooks;extractScreen(Lnet/minecraft/client/gui/screens/Screen;Ljava/util/Stack;Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void inventoryAnimations$extractScreen(Screen screen, Stack<Screen> layers, GuiGraphicsExtractor graphics, Operation<Void> original) {
        inventoryAnimations$extract(screen, graphics, () -> original.call(screen, layers, graphics));
    }
    *///?} else if neoforge && >=26 {
    /*@WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/ClientHooks;extractScreen(Lnet/minecraft/client/gui/screens/Screen;Ljava/util/Stack;Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    private void inventoryAnimations$extractScreen(Screen screen, Stack<Screen> layers, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, Operation<Void> original) {
        inventoryAnimations$extract(screen, graphics, hideMouse -> original.call(screen, layers, graphics, hideMouse ? -1 : mouseX, hideMouse ? -1 : mouseY, delta));
    }
    *///?} else if >=26.4 {
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"), order = 2000)
    private void inventoryAnimations$extractScreen(Screen screen, GuiGraphicsExtractor graphics, Operation<Void> original) {
        inventoryAnimations$extract(screen, graphics, () -> original.call(screen, graphics));
    }
    //?} else {
    /*//? if >=26 {
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"), order = 2000)
    //?} else if neoforge {
    /^@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/ClientHooks;drawScreen(Lnet/minecraft/client/gui/screens/Screen;Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    ^///?} else {
    /^@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"), order = 2000)
    ^///?}
    private void inventoryAnimations$extractScreen(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, Operation<Void> original) {
        inventoryAnimations$extract(screen, graphics, hideMouse -> original.call(screen, graphics, hideMouse ? -1 : mouseX, hideMouse ? -1 : mouseY, delta));
    }
    *///?}

    //? if >=26.4 {
    @Unique
    private static void inventoryAnimations$extract(Screen screen, GuiGraphicsExtractor graphics, Runnable draw) {
        inventoryAnimations$extract(screen, graphics, hideMouse -> {
            if (hideMouse) graphics.extractWithoutMouse(draw);
            else draw.run();
        });
    }
    //?}

    @Unique
    private static void inventoryAnimations$extract(Screen screen, GuiGraphicsExtractor graphics, BooleanConsumer draw) {
        if (!InventoryAnimator.beforeExtract(screen)) return;
        InventoryAnimator.extractTint(graphics, screen);

        boolean animating = InventoryAnimator.isAnimating(screen);
        if (animating) {
            InventoryAnimator.pushOffset(graphics.pose(), screen);
        }
        draw.accept(animating);
        if (animating) {
            InventoryAnimator.popOffset(graphics.pose());
        }
    }
}
