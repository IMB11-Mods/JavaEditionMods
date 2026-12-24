//? if >=26 {
package dev.imb11.snow.mixin.frost.compat;

import dev.imb11.snow.client.frost.FrostShader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
//~ if >=26.4 'com.mojang.renderpearl.api.pipeline'->'com.mojang.blaze3d.pipeline'
@Mixin(targets = "com.mojang.blaze3d.pipeline.ShaderSource$CachedIncludeSource")
public class ShaderIncludeMixin {
    @ModifyVariable(method = "create", at = @At("HEAD"), argsOnly = true)
    private static String snow$patchFrostInclude(String source) {
        return FrostShader.patchGlobals(source);
    }
}
//?}
