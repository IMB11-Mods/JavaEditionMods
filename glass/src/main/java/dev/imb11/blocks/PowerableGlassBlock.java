package dev.imb11.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.TransparentBlock;

public class PowerableGlassBlock extends TransparentBlock {
    //? if <26.4 {
    /*public static final MapCodec<PowerableGlassBlock> CODEC = simpleCodec(PowerableGlassBlock::new);
    *///?}

    public PowerableGlassBlock(Properties properties) {
        super(properties);
    }

    //? if <26.4 {
    /*@Override
    protected MapCodec<? extends TransparentBlock> codec() {
        return CODEC;
    }
    *///?}

}
