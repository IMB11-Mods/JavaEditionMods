package dev.imb11.fog.mixin.client.compat;

//? if >=26.4 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import org.spongepowered.asm.mixin.injection.At;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer", remap = false)
abstract class SodiumShaderChunkRendererMixin {
    //? if >=26.4 {
    /*@WrapOperation(method = "begin", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"), require = 0)
    private Object fog$useRenderStateImprovedFog(OptionInstance<?> option, Operation<Object> original) {
        var client = Minecraft.getInstance();
        if (option != client.options.improvedFog()) {
            return original.call(option);
        }
        return client.gameRenderer.gameRenderState().optionsRenderState.improvedFog;
    }
    *///?}
}
