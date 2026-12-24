//? if <26 {
/*package dev.imb11.snow.mixin.frost.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.imb11.snow.client.frost.FrostShader;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.gl.shader.ShaderLoader", remap = false)
abstract class SodiumShaderLoaderMixin {
    @ModifyReturnValue(method = "getShaderSource", at = @At("RETURN"))
    private static String snow$patchFrostVertex(String source, Identifier name) {
        return FrostShader.patchSodium(name, source);
    }
}
*///?}
