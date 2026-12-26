package dev.imb11.snow.client.frost;

import dev.imb11.snow.frost.FrostableLeaves;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
//? if >=26 {
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
//?} else {
/*import net.minecraft.client.renderer.chunk.RenderChunkRegion;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
//? if <26 {
/*import net.minecraft.util.ARGB;
*///?}
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

public final class LeafFrost {
    private static final float SNOW_TEMPERATURE = 0.15F;

    public static float weight(BlockAndTintGetter level, BlockState state, BlockPos pos) {
        if (!FrostableLeaves.contains(state)) {
            return 0.0F;
        }

        return weight(BiomeTemperatureResolver.temperatureAt(level, pos, FrostWeather.INSTANCE.seaLevel()));
    }

    public static float biomeWeight(Holder<Biome> biome, BlockState state, int y) {
        return FrostableLeaves.contains(state) ? weight(BiomeTemperatureResolver.temperatureAt(biome, y, FrostWeather.INSTANCE.seaLevel())) : 0.0F;
    }

    private static float weight(float temperature) {
        return Math.clamp((SNOW_TEMPERATURE - temperature) / (SNOW_TEMPERATURE - 0.05F), 0.0F, 1.0F);
    }

    public static float tintWeight(BlockAndTintGetter level, BlockState state, BlockPos pos) {
        //? if >=26 {
        boolean renderLevel = level instanceof ClientLevel || level instanceof RenderSectionRegion || level instanceof MovingBlockRenderState;
        //?} else {
        /*boolean renderLevel = level instanceof ClientLevel || level instanceof RenderChunkRegion;
        *///?}
        return renderLevel ? weight(level, state, pos) : 0.0F;
    }

    //? if <26 {
    /*public static int color(int color, BlockAndTintGetter level, BlockState state, BlockPos pos) {
        int opaque = ARGB.opaque(color);
        float weight = tintWeight(level, state, pos);
        if (weight <= 0.0F) {
            return opaque;
        }

        return level instanceof RenderChunkRegion
                ? FrostBackend.INSTANCE.meshColor(opaque, weight, pos)
                : FrostColor.apply(opaque, weight * FrostWeather.INSTANCE.interpolatedProgress());
    }
    *///?}
}
