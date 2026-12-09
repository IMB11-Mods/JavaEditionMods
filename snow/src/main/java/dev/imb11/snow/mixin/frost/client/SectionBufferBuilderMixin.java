package dev.imb11.snow.mixin.frost.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.ARGB;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.mojang.blaze3d.vertex.SectionBufferBuilder")
public class SectionBufferBuilderMixin {
    @Inject(method = "addQuad(Lnet/minecraft/client/resources/model/geometry/BakedQuad;FFFIIJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;toABGR(I)I"))
    private void snow$writeTintAlpha(CallbackInfo ci, @Local(argsOnly = true, ordinal = 0) int color, @Local(ordinal = 1) long pointer) {
        MemoryUtil.memPutByte(pointer + 4L, (byte) ARGB.alpha(color));
    }
}
