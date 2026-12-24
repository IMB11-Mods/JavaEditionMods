package dev.imb11.snow.gametest.support;

import dev.imb11.snow.Snow;
import dev.imb11.snow.profile.SnowProfile;
import dev.imb11.snow.profile.SnowProfiles;
import dev.imb11.snow.util.SnowColumn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class SnowTestHelper {
    public static final Identifier PLATFORM = Snow.id("gametest/platform");
    public static final Identifier CHUNK_PLATFORM = Snow.id("gametest/chunk_platform");
    //~ if >=26 '4, 2, 4'->'4, 1, 4'
    public static final BlockPos SURFACE = new BlockPos(4, 1, 4);

    public static List<Holder<Biome>> profiledBiomes(GameTestHelper helper) {
        //~ if >=26 'registryOrThrow'->'lookupOrThrow'
        List<Holder<Biome>> biomes = helper.getLevel().registryAccess().lookupOrThrow(SnowProfiles.KEY).stream()
                .flatMap(profile -> profile.biomes().stream())
                .distinct()
                .toList();
        helper.assertFalse(biomes.isEmpty(), "No snow profiles are loaded");
        return biomes;
    }

    public static Holder<Biome> biome(GameTestHelper helper, ResourceKey<Biome> key) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(key);
    }

    public static SnowProfile setBiome(GameTestHelper helper, Holder<Biome> biome) {
        helper.setBiome(biome.unwrapKey().orElseThrow());
        return SnowProfiles.get(helper.getLevel(), biome).orElseThrow();
    }

    public static int layers(GameTestHelper helper, BlockPos pos) {
        return SnowColumn.layers(helper.getLevel(), helper.absolutePos(pos));
    }

    public static double surfaceY(GameTestHelper helper, BlockPos pos) {
        BlockPos base = helper.absolutePos(pos);
        double surface = base.getY();
        for (BlockPos block : List.of(base, base.above())) {
            VoxelShape shape = helper.getLevel().getBlockState(block).getCollisionShape(helper.getLevel(), block);
            if (!shape.isEmpty()) {
                surface = Math.max(surface, block.getY() + shape.max(Direction.Axis.Y));
            }
        }

        return surface;
    }

    public static void assertLayers(GameTestHelper helper, BlockPos pos, int expected) {
        helper.assertValueEqual(layers(helper, pos), expected, "snow layers");
    }

    //? if <26 {
    /*public static <N extends Comparable<N>> void assertValueInBetween(GameTestHelper helper, N lowerBound, N value, N upperBound, String valueName) {
        helper.assertTrue(value.compareTo(lowerBound) >= 0 && value.compareTo(upperBound) <= 0, "Expected " + valueName + " to be between " + lowerBound + " and " + upperBound + ", but was " + value);
    }
    *///?}

    public static void place(GameTestHelper helper, BlockPos pos, int layers) {
        SnowColumn.place(helper.getLevel(), helper.absolutePos(pos), layers, Block.UPDATE_ALL, false);
    }

    public static void clear(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos.above(), Blocks.AIR);
        helper.setBlock(pos, Blocks.AIR);
    }
}
