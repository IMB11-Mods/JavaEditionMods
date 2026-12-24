package dev.imb11.snow.client.frost;

import dev.imb11.snow.frost.FrostableLeaves;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
//? if <26 {
/*import net.minecraft.client.renderer.chunk.RenderChunkRegion;
*///?}
import net.minecraft.core.BlockPos;
//? if <26 {
/*import net.minecraft.util.ARGB;
*///?}
import net.minecraft.world.level.block.state.BlockState;

public final class LeafFrost {
    private static final float SNOW_TEMPERATURE = 0.15F;

    public static float weight(BlockAndTintGetter level, BlockState state, BlockPos pos) {
        if (!FrostableLeaves.contains(state)) {
            return 0.0F;
        }

        float temperature = BiomeTemperatureResolver.temperatureAt(level, pos, FrostWeather.INSTANCE.seaLevel());
        return Math.clamp((SNOW_TEMPERATURE - temperature) / (SNOW_TEMPERATURE - 0.05F), 0.0F, 1.0F);
    }

    //? if <26 {
    /*public static int color(int color, BlockAndTintGetter level, BlockState state, BlockPos pos) {
        int opaque = ARGB.opaque(color);
        float weight = weight(level, state, pos);
        if (weight <= 0.0F) {
            return opaque;
        }

        return level instanceof RenderChunkRegion
                ? FrostBackend.INSTANCE.meshColor(opaque, weight, pos)
                : FrostColor.apply(opaque, weight * FrostWeather.INSTANCE.interpolatedProgress());
    }
    *///?}
}
