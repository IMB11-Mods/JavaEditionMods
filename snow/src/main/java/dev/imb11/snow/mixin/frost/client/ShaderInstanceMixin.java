//? if <26 {
/*package dev.imb11.snow.mixin.frost.client;

import com.mojang.blaze3d.shaders.Uniform;
import dev.imb11.snow.client.frost.FrostBackend;
import dev.imb11.snow.client.frost.FrostWeather;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.GL20C;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderInstance.class)
public class ShaderInstanceMixin {
    @Shadow
    @Final
    private int programId;
    @Unique
    private int snow$frostLocation;

    @Inject(method = "updateLocations", at = @At("TAIL"))
    private void snow$locateFrost(CallbackInfo ci) {
        this.snow$frostLocation = Uniform.glGetUniformLocation(this.programId, "SnowFrost");
    }

    @Inject(method = "apply", at = @At("TAIL"))
    private void snow$uploadFrost(CallbackInfo ci) {
        if (this.snow$frostLocation != -1) {
            GL20C.glUniform1f(this.snow$frostLocation, FrostBackend.INSTANCE.useShader() ? FrostWeather.INSTANCE.interpolatedProgress() : 0.0F);
        }
    }
}
*///?}
