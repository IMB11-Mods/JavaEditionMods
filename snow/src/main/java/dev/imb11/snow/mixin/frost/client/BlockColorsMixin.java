//? if >=26 {
package dev.imb11.snow.mixin.frost.client;

import dev.imb11.snow.client.frost.FrostedLeafTintSource;
import dev.imb11.snow.frost.FrostableLeaves;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(BlockColors.class)
public class BlockColorsMixin {
    @Unique
    private final Map<List<BlockTintSource>, List<BlockTintSource>> snow$frostedSources = new ConcurrentHashMap<>();

    @Inject(method = "getTintSources", at = @At("RETURN"), cancellable = true)
    private void snow$frostLeaves(BlockState state, CallbackInfoReturnable<List<BlockTintSource>> cir) {
        List<BlockTintSource> sources = cir.getReturnValue();
        if (!sources.isEmpty() && FrostableLeaves.contains(state)) {
            cir.setReturnValue(this.snow$frostedSources.computeIfAbsent(sources, original -> {
                List<BlockTintSource> frosted = new ArrayList<>(original);
                frosted.set(0, new FrostedLeafTintSource(original.getFirst()));
                return List.copyOf(frosted);
            }));
        }
    }
}
//?} else {
/*package dev.imb11.snow.mixin.frost.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.imb11.snow.client.frost.LeafFrost;
import dev.imb11.snow.frost.FrostableLeaves;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockColors.class)
public class BlockColorsMixin {
    @ModifyReturnValue(method = "getColor(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;I)I", at = @At("RETURN"))
    private int snow$frostLeaves(int color, BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex) {
        return level == null || pos == null || !FrostableLeaves.contains(state) ? color : LeafFrost.color(color, level, state, pos);
    }
}
*///?}
