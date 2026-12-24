//? if <26 {
/*package dev.imb11.snow.mixin.frost.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import dev.imb11.snow.frost.FrostableLeaves;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {
    @ModifyExpressionValue(method = "putQuadData", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/color/block/BlockColors;getColor(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;I)I"))
    private int snow$captureTint(int color, @Share("tint") LocalIntRef tint) {
        tint.set(color);
        return color;
    }

    @ModifyArg(method = "putQuadData", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;putBulkData(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;[FFFFF[IIZ)V"), index = 6)
    private float snow$writeTintAlpha(float alpha, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BakedQuad quad, @Share("tint") LocalIntRef tint) {
        return quad.isTinted() && FrostableLeaves.contains(state) ? (ARGB.alpha(tint.get()) + 0.5F) / 255.0F : alpha;
    }
}
*///?}
