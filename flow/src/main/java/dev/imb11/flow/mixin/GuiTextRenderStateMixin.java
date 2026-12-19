package dev.imb11.flow.mixin;

import dev.imb11.flow.render.GuiFade;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GuiTextRenderState.class)
public abstract class GuiTextRenderStateMixin {
    @ModifyArg(method = "ensurePrepared", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;"), index = 3)
    private int flow$fadeText(int color) {
        return GuiFade.color(color);
    }

    @ModifyArg(method = "ensurePrepared", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;"), index = 6)
    private int flow$fadeTextBackground(int color) {
        return GuiFade.color(color);
    }
}
