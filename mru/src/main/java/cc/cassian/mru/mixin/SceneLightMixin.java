package cc.cassian.mru.mixin;

import dev.imb11.mru.worldconfigs.SceneLight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if >=26.4 {
import com.mojang.renderpearl.api.textures.GpuTextureView;
//?} else if >=26 {
/*import com.mojang.blaze3d.textures.GpuTextureView;
*///?}
//? if >=26 {
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class SceneLightMixin {
	@Inject(method = "lightmap", at = @At("HEAD"), cancellable = true)
	private void mru$sceneLight(CallbackInfoReturnable<GpuTextureView> cir) {
		if (SceneLight.override != null) {
			cir.setReturnValue(SceneLight.override);
		}
	}
}
//?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.LightTexture;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
public class SceneLightMixin {
	@Inject(method = "turnOnLightLayer", at = @At("TAIL"))
	private void mru$sceneLight(CallbackInfo ci) {
		if (SceneLight.texture != 0) {
			RenderSystem.setShaderTexture(2, SceneLight.texture);
			RenderSystem.bindTextureForSetup(SceneLight.texture);
			RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
			RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
		}
	}
}
*///?}
