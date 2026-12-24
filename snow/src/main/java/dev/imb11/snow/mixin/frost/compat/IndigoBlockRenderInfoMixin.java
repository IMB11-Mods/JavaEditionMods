//? if fabric && <26 {
/*package dev.imb11.snow.mixin.frost.compat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.imb11.snow.frost.FrostableLeaves;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.BlockRenderInfo", remap = false)
abstract class IndigoBlockRenderInfoMixin {
    @Shadow
    public BlockState blockState;

    @ModifyExpressionValue(method = "blockColor", at = @At(value = "CONSTANT", args = "intValue=-16777216"))
    private int snow$keepTintAlpha(int opaque) {
        return FrostableLeaves.contains(this.blockState) ? 0 : opaque;
    }
}
*///?}
