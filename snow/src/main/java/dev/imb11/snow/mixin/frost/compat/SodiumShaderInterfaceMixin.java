//? if <26 {
/*package dev.imb11.snow.mixin.frost.compat;

import dev.imb11.snow.client.frost.FrostBackend;
import dev.imb11.snow.client.frost.FrostWeather;
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.GlUniformFloat;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ShaderBindingContext;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.shader.DefaultShaderInterface", remap = false)
abstract class SodiumShaderInterfaceMixin {
    @Unique
    private @Nullable GlUniformFloat snow$frost;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void snow$bindFrost(ShaderBindingContext context, ChunkShaderOptions options, CallbackInfo ci) {
        this.snow$frost = context.bindUniformOptional("u_SnowFrost", GlUniformFloat::new);
    }

    @Inject(method = "setupState", at = @At("TAIL"))
    private void snow$uploadFrost(CallbackInfo ci) {
        if (this.snow$frost != null) {
            this.snow$frost.setFloat(FrostBackend.INSTANCE.useShader() ? FrostWeather.INSTANCE.interpolatedProgress() : 0.0F);
        }
    }
}
*///?}
