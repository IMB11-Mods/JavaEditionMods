//? if >=26 {
package dev.imb11.snow.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class SnowloggedTintSource implements BlockTintSource {
    private static final int WHITE = -1;

    @Override
    public int color(BlockState state) {
        return WHITE;
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        BlockState plant = SnowloggingClient.INSTANCE.plantAt(pos);
        if (plant == null) {
            return WHITE;
        }

        BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(plant, 0);
        return source == null ? WHITE : source.colorInWorld(plant, level, pos);
    }

    @Override
    public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        return WHITE;
    }
}
//?} else {
/*package dev.imb11.snow.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class SnowloggedTintSource implements BlockColor {
    private static final int WHITE = -1;

    @Override
    public int getColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex) {
        if (level == null || pos == null || level instanceof ClientLevel) {
            return WHITE;
        }

        BlockState plant = SnowloggingClient.INSTANCE.plantAt(pos);
        return plant == null ? WHITE : Minecraft.getInstance().getBlockColors().getColor(plant, level, pos, tintIndex);
    }
}
*///?}
