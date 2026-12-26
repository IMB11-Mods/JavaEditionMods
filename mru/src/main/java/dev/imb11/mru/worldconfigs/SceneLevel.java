package dev.imb11.mru.worldconfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.LevelTicks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

final class SceneLevel extends ActorLevel {
    private record Hover(BlockPos pos, Block block, BlockItemStateProperties before) {
    }

    private SceneVolume volume;
    private LevelTicks<Block> blockTicks;
    private LinkedHashSet<BlockEventData> blockEvents;
    private Map<BlockPos, BlockEntity> blockEntities;
    private List<Hover> hovered;
    private boolean handlingTick;
    private boolean changed;

    static SceneLevel create(Scene scene) {
        SceneLevel level = allocate(SceneLevel.class);
        level.volume = scene.volume();
        //? if >=26 {
        level.blockTicks = new LevelTicks<>(chunk -> true);
        //?} else {
        /*level.blockTicks = new LevelTicks<>(chunk -> true, () -> InactiveProfiler.INSTANCE);
        *///?}
        level.blockEvents = new LinkedHashSet<>();
        level.blockEntities = new LinkedHashMap<>();
        level.hovered = new ArrayList<>();
        Vec3i size = level.volume.size();
        for (int x = 0; x < size.getX(); x += 16) {
            for (int z = 0; z < size.getZ(); z += 16) {
                level.blockTicks.addContainer(new ChunkPos(x >> 4, z >> 4), new LevelChunkTicks<>());
            }
        }
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, size.getX() - 1, size.getY() - 1, size.getZ() - 1)) {
            BlockState state = level.getBlockState(pos);
            if (state.hasBlockEntity()) {
                level.createBlockEntity(pos.immutable(), state);
            }
        }
        return level;
    }

    void hover(@Nullable SceneDefinition.Area area) {
        for (Hover hover : hovered.reversed()) {
            if (getBlockState(hover.pos()).is(hover.block())) {
                change(hover.pos(), hover.before());
            }
        }
        hovered.clear();
        if (area == null) {
            return;
        }
        for (BoundingBox box : area.boxes()) {
            BlockPos.betweenClosedStream(box).map(BlockPos::immutable).forEach(pos -> {
                Block block = getBlockState(pos).getBlock();
                BlockItemStateProperties properties = area.hover().get(block);
                if (properties != null) {
                    hovered.add(new Hover(pos, block, change(pos, properties)));
                }
            });
        }
    }

    private BlockItemStateProperties change(BlockPos pos, BlockItemStateProperties properties) {
        BlockState old = getBlockState(pos);
        BlockState state = properties.apply(old);
        BlockItemStateProperties before = BlockItemStateProperties.EMPTY;
        for (String name : properties.properties().keySet()) {
            before = before.with(old.getBlock().getStateDefinition().getProperty(name), old);
        }
        setBlockAndUpdate(pos, state);
        for (Direction side : Direction.values()) {
            if (old.getDirectSignal(this, pos, side) != state.getDirectSignal(this, pos, side)) {
                updateNeighborsAt(pos.relative(side.getOpposite()), state.getBlock());
            }
        }
        return before;
    }

    void tick() {
        data.setGameTime(getGameTime() + 1);
        handlingTick = true;
        blockTicks.tick(getGameTime(), 65536, (pos, block) -> {
            BlockState state = getBlockState(pos);
            if (state.is(block) && !(block instanceof Fallable)) {
                state.tick(this, pos, getRandom());
            }
        });
        while (!blockEvents.isEmpty()) {
            BlockEventData event = blockEvents.removeFirst();
            BlockState state = getBlockState(event.pos());
            if (state.is(event.block())) {
                state.triggerEvent(this, event.pos(), event.paramA(), event.paramB());
            }
        }
        handlingTick = false;
        for (BlockEntity entity : List.copyOf(blockEntities.values())) {
            if (entity instanceof PistonMovingBlockEntity piston && !piston.isRemoved()) {
                PistonMovingBlockEntity.tick(this, piston.getBlockPos(), piston.getBlockState(), piston);
            }
        }
        if (changed) {
            changed = false;
            volume.update();
        }
    }

    Collection<BlockEntity> blockEntities() {
        return blockEntities.values();
    }

    private void createBlockEntity(BlockPos pos, BlockState state) {
        BlockEntity entity = ((EntityBlock) state.getBlock()).newBlockEntity(pos, state);
        if (entity != null) {
            setBlockEntity(entity);
        }
    }

    @Override
    public boolean setBlock(BlockPos target, BlockState state, int flags, int limit) {
        BlockPos pos = target.immutable();
        BlockState old = getBlockState(pos);
        volume.set(pos, state);
        if (getBlockState(pos) == old) {
            return false;
        }
        changed = true;
        Block block = state.getBlock();
        boolean moved = (flags & Block.UPDATE_MOVE_BY_PISTON) != 0;
        //? if >=26 {
        boolean replaced = !old.is(block);
        if (replaced && old.hasBlockEntity() && !state.shouldChangedStateKeepBlockEntity(old)) {
            BlockEntity entity = getBlockEntity(pos);
            if (entity != null && (flags & Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS) == 0) {
                entity.preRemoveSideEffects(pos, old);
            }
            removeBlockEntity(pos);
        }
        if ((replaced || block instanceof BaseRailBlock) && ((flags & Block.UPDATE_NEIGHBORS) != 0 || moved)) {
            old.affectNeighborsAfterRemoval(this, pos, moved);
        }
        //?} else {
        /*old.onRemove(this, pos, state, moved);
        *///?}
        if (!getBlockState(pos).is(block)) {
            return false;
        }
        //? if >=26 {
        if ((flags & Block.UPDATE_SKIP_ON_PLACE) == 0) {
            state.onPlace(this, pos, old, moved);
        }
        //?} else {
        /*state.onPlace(this, pos, old, moved);
        *///?}
        if (state.hasBlockEntity() && getBlockState(pos).is(block)) {
            BlockEntity entity = getBlockEntity(pos);
            if (entity == null) {
                createBlockEntity(pos, state);
            } else {
                entity.setBlockState(state);
            }
        }
        if (getBlockState(pos) == state) {
            if ((flags & Block.UPDATE_NEIGHBORS) != 0) {
                updateNeighborsAt(pos, old.getBlock());
                if (state.hasAnalogOutputSignal()) {
                    updateNeighbourForOutputSignal(pos, block);
                }
            }
            if ((flags & Block.UPDATE_KNOWN_SHAPE) == 0 && limit > 0) {
                int shapeFlags = flags & ~(Block.UPDATE_NEIGHBORS | Block.UPDATE_SUPPRESS_DROPS);
                old.updateIndirectNeighbourShapes(this, pos, shapeFlags, limit - 1);
                state.updateNeighbourShapes(this, pos, shapeFlags, limit - 1);
                state.updateIndirectNeighbourShapes(this, pos, shapeFlags, limit - 1);
            }
        }
        return true;
    }

    @Override
    public boolean destroyBlock(BlockPos pos, boolean drop, @Nullable Entity breaker, int limit) {
        return false;
    }

    private boolean keepsShape(BlockPos pos) {
        Block block = getBlockState(pos).getBlock();
        return block instanceof CrossCollisionBlock || block instanceof WallBlock || block instanceof FenceGateBlock;
    }

    //? if >=26 {
    @Override
    public void neighborShapeChanged(Direction direction, BlockPos pos, BlockPos neighborPos, BlockState neighbor, int flags, int limit) {
        if (!keepsShape(pos)) {
            super.neighborShapeChanged(direction, pos, neighborPos, neighbor, flags, limit);
        }
    }
    //?} else {
    /*@Override
    public void neighborShapeChanged(Direction direction, BlockState neighbor, BlockPos pos, BlockPos neighborPos, int flags, int limit) {
        if (!keepsShape(pos)) {
            super.neighborShapeChanged(direction, neighbor, pos, neighborPos, flags, limit);
        }
    }

    @Override
    public float getShade(Direction direction, boolean shade) {
        return volume.getShade(direction, shade);
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver resolver) {
        return volume.getBlockTint(pos, resolver);
    }
    *///?}

    @Override
    public int getHeight() {
        return volume.getHeight();
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return volume.getBlockState(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return volume.getFluidState(pos);
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return volume.getLightEngine();
    }

    @Override
    public int getBrightness(LightLayer layer, BlockPos pos) {
        return volume.getBrightness(layer, pos);
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
        return blockEntities.get(pos);
    }

    @Override
    public void setBlockEntity(BlockEntity entity) {
        entity.setLevel(this);
        entity.clearRemoved();
        BlockEntity previous = blockEntities.put(entity.getBlockPos(), entity);
        if (previous != null) {
            previous.setRemoved();
        }
    }

    @Override
    public void removeBlockEntity(BlockPos pos) {
        BlockEntity entity = blockEntities.remove(pos);
        if (entity != null) {
            entity.setRemoved();
        }
    }

    @Override
    public LevelTicks<Block> getBlockTicks() {
        return blockTicks;
    }

    @Override
    public void scheduleTick(BlockPos pos, Fluid fluid, int delay) {
    }

    @Override
    public void blockEvent(BlockPos pos, Block block, int paramA, int paramB) {
        blockEvents.add(new BlockEventData(pos, block, paramA, paramB));
    }

    @Override
    public boolean isHandlingTick() {
        return handlingTick;
    }
}
