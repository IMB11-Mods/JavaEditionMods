package dev.imb11.mru.worldconfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;
import sun.reflect.ReflectionFactory;

final class ActorChunk extends LevelChunk {
    private ActorLevel source;

    private ActorChunk() {
        super(null, null);
    }

    static ActorChunk create(ActorLevel source) {
        try {
            ActorChunk chunk = (ActorChunk) ReflectionFactory.getReflectionFactory()
                .newConstructorForSerialization(ActorChunk.class, Object.class.getDeclaredConstructor())
                .newInstance();
            chunk.source = source;
            return chunk;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return source.getBlockState(pos);
    }

    @Override
    public FluidState getFluidState(int x, int y, int z) {
        return source.getBlockState(new BlockPos(x, y, z)).getFluidState();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(BlockPos pos, EntityCreationType creation) {
        return source.getBlockEntity(pos);
    }

    //? if >=26 {
    @Override
    public void markUnsaved() {
    }

    @Override
    public int getMinY() {
        return source.getMinY();
    }

    @Override
    public LevelChunkSection[] getSections() {
        return new LevelChunkSection[0];
    }
    //?}
}
