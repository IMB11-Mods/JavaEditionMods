//? if >=26 {
package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
//? if >=26.4 {
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import org.joml.Vector3fc;
//?} else {
/*import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
*///?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

record GpuMesh(GpuBuffer vertices, int indices) implements AutoCloseable {
    @Override
    public void close() {
        vertices.close();
    }
}

final class GpuMesher {
    private static final int INITIAL_BYTES = 1 << 16;

    record Section(BoundingBox box, Map<ChunkSectionLayer, GpuMesh> layers) implements AutoCloseable {
        @Override
        public void close() {
            layers.values().forEach(GpuMesh::close);
        }
    }

    private final Scene scene;
    private final BlockStateModelSet models;
    private final ModelBlockRenderer blocks;
    private final ModelBlockRenderer outlines;
    private final FluidRenderer fluids;
    private final PoseStack poses = new PoseStack();

    GpuMesher(Scene scene) {
        Minecraft minecraft = Minecraft.getInstance();
        BlockColors colors = minecraft.getBlockColors();
        this.scene = scene;
        this.models = minecraft.getModelManager().getBlockStateModelSet();
        this.blocks = new ModelBlockRenderer(minecraft.options.ambientOcclusion().get(), true, colors);
        this.outlines = new ModelBlockRenderer(false, true, colors);
        this.fluids = new FluidRenderer(minecraft.getModelManager().getFluidStateModelSet());
    }

    Section section(BoundingBox box) {
        SceneVolume volume = scene.volume();
        List<ByteBufferBuilder> memory = new ArrayList<>();
        Map<ChunkSectionLayer, BufferBuilder> builders = new EnumMap<>(ChunkSectionLayer.class);
        Function<ChunkSectionLayer, BufferBuilder> builder = layer -> builders.computeIfAbsent(layer, key -> {
            ByteBufferBuilder bytes = new ByteBufferBuilder(INITIAL_BYTES);
            memory.add(bytes);
            return new BufferBuilder(bytes, PrimitiveTopology.QUADS, DefaultVertexFormat.BLOCK);
        });
        BlockQuadOutput quads = (x, y, z, quad, instance) -> put(builder.apply(quad.materialInfo().layer()), x, y, z, quad, instance);
        //? if >=26.4 {
        FluidRenderer.Output fluidQuads = (layer, x, y, z, quad, tint, brightness, light) -> {
            int color = ARGB.scaleRGB(tint, brightness);
            for (int i = 0; i < 4; i++) {
                Vector3fc corner = quad.position(i);
                long uv = quad.packedUV(i);
                builder.apply(layer).addVertex(x + corner.x(), y + corner.y(), z + corner.z(), color, UVPair.unpackU(uv), UVPair.unpackV(uv), OverlayTexture.NO_OVERLAY, light, 0, 1, 0);
            }
        };
        //?} else {
        /*FluidRenderer.Output fluidQuads = builder::apply;
        *///?}
        BlockModelLighter.enableCaching();
        try {
            scene.backToFront(box, pos -> {
                BlockState state = volume.getBlockState(pos);
                FluidState fluid = state.getFluidState();
                if (!fluid.isEmpty()) {
                    fluids.tesselate(volume, pos, fluidQuads, state, fluid);
                }
                tesselate(blocks, quads, pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, pos, state);
            });
            Map<ChunkSectionLayer, GpuMesh> layers = new EnumMap<>(ChunkSectionLayer.class);
            builders.forEach((layer, started) -> layers.computeIfAbsent(layer, key -> upload(started)));
            return new Section(box, layers);
        } finally {
            BlockModelLighter.clearCache();
            memory.forEach(ByteBufferBuilder::close);
        }
    }

    @Nullable GpuMesh outline(SceneDefinition.Area area) {
        Vec3 focus = scene.definition().camera().focus();
        BoundingBox bounds = area.bounds();
        try (ByteBufferBuilder bytes = new ByteBufferBuilder(INITIAL_BYTES)) {
            BufferBuilder builder = new BufferBuilder(bytes, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            BlockQuadOutput quads = (x, y, z, quad, instance) -> {
                instance.setColor(SceneView.OUTLINE);
                //? if >=26.4
                instance.setBrightness((short) 255);
                put(builder, x, y, z, quad, instance);
            };
            for (BlockPos pos : BlockPos.betweenClosed(bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(), bounds.maxY(), bounds.maxZ())) {
                BlockState state = scene.volume().getBlockState(pos);
                if (area.contains(pos, state)) {
                    tesselate(outlines, quads, (float) (pos.getX() - focus.x), (float) (pos.getY() - focus.y), (float) (pos.getZ() - focus.z), pos, state);
                }
            }
            return upload(builder);
        }
    }

    private void tesselate(ModelBlockRenderer renderer, BlockQuadOutput output, float x, float y, float z, BlockPos pos, BlockState state) {
        if (state.getRenderShape() == RenderShape.MODEL) {
            renderer.tesselateBlock(output, x, y, z, scene.volume(), pos, state, models.get(state), state.getSeed(pos));
        }
    }

    private void put(BufferBuilder builder, float x, float y, float z, BakedQuad quad, QuadInstance instance) {
        poses.setIdentity();
        poses.translate(x, y, z);
        builder.putBakedQuad(poses.last(), quad, instance);
    }

    private static @Nullable GpuMesh upload(BufferBuilder builder) {
        try (MeshData mesh = builder.build()) {
            return mesh == null ? null : new GpuMesh(RenderSystem.getDevice().createBuffer(() -> "World config mesh", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer()), mesh.drawState().indexCount());
        }
    }
}
//?}
