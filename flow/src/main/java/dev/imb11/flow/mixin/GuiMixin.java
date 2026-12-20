package dev.imb11.flow.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.imb11.flow.render.FlowAnimator;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.Gui;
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

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void flow$setScreen(@Nullable Screen next, CallbackInfo ci) {
        if (FlowAnimator.onSetScreen(((Gui) (Object) this).screen(), next)) {
            ci.cancel();
        }
    }

    //? if neoforge && >=26.4 {
    /*@WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/ClientHooks;extractScreen(Lnet/minecraft/client/gui/screens/Screen;Ljava/util/Stack;Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void flow$extractScreen(Screen screen, Stack<Screen> layers, GuiGraphicsExtractor graphics, Operation<Void> original) {
        flow$extract(screen, graphics, () -> original.call(screen, layers, graphics));
    }
    *///?} else if neoforge {
    /*@WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/ClientHooks;extractScreen(Lnet/minecraft/client/gui/screens/Screen;Ljava/util/Stack;Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    private void flow$extractScreen(Screen screen, Stack<Screen> layers, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, Operation<Void> original) {
        flow$extract(screen, graphics, hideMouse -> original.call(screen, layers, graphics, hideMouse ? -1 : mouseX, hideMouse ? -1 : mouseY, delta));
    }
    *///?} else if >=26.4 {
    /*@WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void flow$extractScreen(Screen screen, GuiGraphicsExtractor graphics, Operation<Void> original) {
        flow$extract(screen, graphics, () -> original.call(screen, graphics));
    }
    *///?} else {
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderStateWithTooltipAndSubtitles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    private void flow$extractScreen(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, Operation<Void> original) {
        flow$extract(screen, graphics, hideMouse -> original.call(screen, graphics, hideMouse ? -1 : mouseX, hideMouse ? -1 : mouseY, delta));
    }
    //?}

    //? if >=26.4 {
    /*@Unique
    private static void flow$extract(Screen screen, GuiGraphicsExtractor graphics, Runnable draw) {
        flow$extract(screen, graphics, hideMouse -> {
            if (hideMouse) graphics.extractWithoutMouse(draw);
            else draw.run();
        });
    }
    *///?}

    @Unique
    private static void flow$extract(Screen screen, GuiGraphicsExtractor graphics, BooleanConsumer draw) {
        if (!FlowAnimator.beforeExtract(screen)) return;
        FlowAnimator.extractTint(graphics, screen);

        boolean animating = FlowAnimator.isAnimating(screen);
        if (animating) {
            FlowAnimator.pushOffset(graphics.pose(), screen);
        }
        draw.accept(animating);
        if (animating) {
            FlowAnimator.popOffset(graphics.pose());
        }
    }
}
