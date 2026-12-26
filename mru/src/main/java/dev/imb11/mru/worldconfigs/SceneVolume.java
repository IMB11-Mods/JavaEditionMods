package dev.imb11.mru.worldconfigs;

import net.minecraft.client.renderer.BiomeColors;
//? if >=26 {
import net.minecraft.client.renderer.block.BlockAndTintGetter;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
//? if >=26 {
import net.minecraft.world.level.CardinalLighting;
//?} else {
/*import net.minecraft.world.level.BlockAndTintGetter;
*///?}
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

final class SceneVolume implements BlockAndTintGetter, LightChunkGetter {
    private final Vec3i size;
    private final BoundingBox bounds;
    private final BlockState[] states;
    private final SceneDefinition.Environment environment;
    private final List<BoundingBox> sections = new ArrayList<>();
    private final Set<BoundingBox> dirty = new LinkedHashSet<>();
    private final Map<ChunkPos, Column> columns = new HashMap<>();
    private final LevelLightEngine lights;
    private int version;

    SceneVolume(Vec3i size, BlockState[] states, SceneDefinition.Environment environment) {
        this.size = size;
        this.bounds = BoundingBox.fromCorners(Vec3i.ZERO, size.offset(-1, -1, -1));
        this.states = states;
        this.environment = environment;
        this.lights = new LevelLightEngine(this, true, true);
        for (int y = 0; y < size.getY(); y += 16) {
            for (int z = 0; z < size.getZ(); z += 16) {
                for (int x = 0; x < size.getX(); x += 16) {
                    sections.add(new BoundingBox(x, y, z, Math.min(x + 15, bounds.maxX()), Math.min(y + 15, bounds.maxY()), Math.min(z + 15, bounds.maxZ())));
                    SectionPos section = SectionPos.of(new BlockPos(x, y, z));
                    columns.computeIfAbsent(section.chunk(), Column::new);
                    lights.updateSectionStatus(section, false);
                }
            }
        }
        BlockPos.betweenClosedStream(bounds).forEach(this::updateSkySources);
        ChunkPos.rangeClosed(new ChunkPos(-1, -1), new ChunkPos((bounds.maxX() >> 4) + 1, (bounds.maxZ() >> 4) + 1)).forEach(lights::propagateLightSources);
        lights.runLightUpdates();
        dirty.clear();
    }

    static int index(Vec3i size, Vec3i pos) {
        return (pos.getY() * size.getZ() + pos.getZ()) * size.getX() + pos.getX();
    }

    Vec3i size() {
        return size;
    }

    List<BoundingBox> sections() {
        return sections;
    }

    int version() {
        return version;
    }

    void set(BlockPos pos, BlockState state) {
        if (!bounds.isInside(pos)) {
            return;
        }
        BlockState old = getBlockState(pos);
        states[index(size, pos)] = state;
        BoundingBox touched = new BoundingBox(pos).inflatedBy(1);
        sections.stream().filter(touched::intersects).forEach(dirty::add);
        //? if >=26 {
        if (LightEngine.hasDifferentLightProperties(old, state)) {
        //?} else {
        /*if (LightEngine.hasDifferentLightProperties(this, pos, old, state)) {
        *///?}
            updateSkySources(pos);
            lights.checkBlock(pos);
        }
    }

    void update() {
        lights.runLightUpdates();
        version++;
    }

    private void updateSkySources(BlockPos pos) {
        Column column = columns.get(SectionPos.of(pos).chunk());
        column.skySources.update(column, pos.getX() & 15, pos.getY(), pos.getZ() & 15);
    }

    List<BoundingBox> drainDirty() {
        List<BoundingBox> drained = List.copyOf(dirty);
        dirty.clear();
        return drained;
    }

    int packedLight(BlockPos pos) {
        return getBrightness(LightLayer.SKY, pos) << 20 | getBrightness(LightLayer.BLOCK, pos) << 4;
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return lights;
    }

    @Override
    public BlockGetter getLevel() {
        return this;
    }

    @Override
    public @Nullable LightChunk getChunkForLighting(int x, int z) {
        return columns.get(new ChunkPos(x, z));
    }

    @Override
    public void onLightUpdate(LightLayer layer, SectionPos section) {
        sections.stream().filter(box -> box.isInside(section.origin())).forEach(dirty::add);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return bounds.isInside(pos) ? states[index(size, pos)] : Blocks.AIR.defaultBlockState();
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public int getBlockTint(BlockPos pos, ColorResolver resolver) {
        int color = resolver == BiomeColors.GRASS_COLOR_RESOLVER ? environment.grass()
            : resolver == BiomeColors.WATER_COLOR_RESOLVER ? environment.water()
            : environment.foliage();
        return 0xFF000000 | color;
    }

    @Override
    public int getHeight() {
        return size.getY();
    }

    //? if >=26 {
    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public CardinalLighting cardinalLighting() {
        return CardinalLighting.DEFAULT;
    }
    //?} else {
    /*@Override
    public int getMinBuildHeight() {
        return 0;
    }

    @Override
    public float getShade(Direction direction, boolean shade) {
        if (!shade) {
            return 1;
        }
        return switch (direction) {
            case DOWN -> 0.5F;
            case UP -> 1;
            case NORTH, SOUTH -> 0.8F;
            case WEST, EAST -> 0.6F;
        };
    }
    *///?}

    private final class Column implements LightChunk {
        private final ChunkPos pos;
        private final ChunkSkyLightSources skySources = new ChunkSkyLightSources(SceneVolume.this);

        private Column(ChunkPos pos) {
            this.pos = pos;
        }

        @Override
        public void findBlockLightSources(BiConsumer<BlockPos, BlockState> consumer) {
            BlockPos.betweenClosedStream(pos.getMinBlockX(), 0, pos.getMinBlockZ(), pos.getMaxBlockX(), bounds.maxY(), pos.getMaxBlockZ()).forEach(at -> {
                BlockState state = SceneVolume.this.getBlockState(at);
                if (state.getLightEmission() > 0) {
                    consumer.accept(at, state);
                }
            });
        }

        @Override
        public ChunkSkyLightSources getSkyLightSources() {
            return skySources;
        }

        @Override
        public BlockState getBlockState(BlockPos at) {
            return SceneVolume.this.getBlockState(pos.getBlockAt(at.getX() & 15, at.getY(), at.getZ() & 15));
        }

        @Override
        public FluidState getFluidState(BlockPos at) {
            return getBlockState(at).getFluidState();
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(BlockPos at) {
            return null;
        }

        @Override
        public int getHeight() {
            return size.getY();
        }

        //? if >=26 {
        @Override
        public int getMinY() {
            return 0;
        }
        //?} else {
        /*@Override
        public int getMinBuildHeight() {
            return 0;
        }
        *///?}
    }
}
