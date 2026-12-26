package cc.cassian.mru.mixin;

import dev.imb11.mru.worldconfigs.SceneSession;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenBackdropMixin {
	//? if >=26 {
	@Inject(method = "extractBlurredBackground", at = @At("HEAD"))
	private void mru$drawScene(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (SceneSession.drawBackdrop((Screen) (Object) this, graphics)) {
			graphics.nextStratum();
		}
	}
	//?} else {
	/*@Inject(method = "renderBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderBlurredBackground(F)V"))
	private void mru$drawScene(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		SceneSession.drawBackdrop((Screen) (Object) this, graphics);
	}
	*///?}
}
