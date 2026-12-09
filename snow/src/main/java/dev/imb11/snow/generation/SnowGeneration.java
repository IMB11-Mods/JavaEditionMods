package dev.imb11.snow.generation;

import dev.imb11.snow.config.SnowConfig;
import dev.imb11.snow.profile.SnowProfile;
import dev.imb11.snow.profile.SnowProfiles;
import dev.imb11.snow.util.SnowColumn;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.SnowLayerBlock;

public class SnowGeneration {
    public static boolean place(WorldGenLevel level, BlockPos pos, int flags) {
        if (!SnowConfig.get().generation) {
            return false;
        }

        return SnowProfiles.get(level, level.getBiome(pos)).map(profile -> {
            SnowColumn.place(level, pos, layers(level, pos, profile), flags, false);
            return true;
        }).orElse(false);
    }

    public static int layers(WorldGenLevel level, BlockPos pos, SnowProfile profile) {
        long seed = level.getSeed();
        int x = pos.getX();
        int z = pos.getZ();
        float depth = Math.clamp(0.5f + 0.75f * SnowNoise.DEPTH.sample(seed, x, z), 0f, 1f);
        float detail = 1.5f * SnowNoise.DETAIL.sample(seed, x, z);
        float surface = Math.clamp(Mth.lerp(depth, profile.minLayers(), profile.maxLayers()) + detail, profile.minLayers(), profile.maxLayers());
        float driftScale = Math.clamp(0.8f + 0.9f * SnowNoise.DRIFT.sample(seed, x, z), 0.2f, 1.4f);
        float drift = SnowDrift.sample(level, pos) * SnowLayerBlock.MAX_HEIGHT * profile.driftStrength() * driftScale;
        return Math.clamp(Math.round(surface + drift), 1, SnowColumn.MAX_LAYERS);
    }
}
