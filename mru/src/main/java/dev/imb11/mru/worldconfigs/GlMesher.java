//? if <26 {
/*package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
//? neoforge {
/^import net.minecraft.client.resources.model.BakedModel;
^///?}
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
//? neoforge {
/^import net.neoforged.neoforge.client.model.data.ModelData;
^///?}
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

final class GlMesher {
    record Section(BoundingBox box, Map<RenderType, VertexBuffer> layers) implements AutoCloseable {
        @Override
        public void close() {
            layers.values().forEach(VertexBuffer::close);
        }
    }

    private final Scene scene;
    private final BlockRenderDispatcher renderer = Minecraft.getInstance().getBlockRenderer();
    private final RandomSource random = RandomSource.create();

    GlMesher(Scene scene) {
        this.scene = scene;
        ItemBlockRenderTypes.setFancy(Minecraft.useFancyGraphics());
    }

    Section section(BoundingBox box) {
        Map<RenderType, BufferBuilder> builders = new HashMap<>();
        ModelBlockRenderer.enableCaching();
        try (SectionBufferBuilderPack memory = new SectionBufferBuilderPack()) {
            Function<RenderType, VertexConsumer> out = layer -> builders.computeIfAbsent(layer, key -> new BufferBuilder(memory.buffer(key), VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK));
            scene.backToFront(box, pos -> {
                BlockState state = scene.volume().getBlockState(pos);
                FluidState fluid = state.getFluidState();
                if (!fluid.isEmpty()) {
                    renderer.renderLiquid(pos, scene.volume(), out.apply(ItemBlockRenderTypes.getRenderLayer(fluid)), state, fluid);
                }
                model(pos, state, new Vec3(box.minX(), box.minY(), box.minZ()), out);
            });
            Map<RenderType, VertexBuffer> layers = new HashMap<>();
            builders.forEach((layer, builder) -> layers.computeIfAbsent(layer, key -> upload(builder)));
            return new Section(box, layers);
        } finally {
            ModelBlockRenderer.clearCache();
        }
    }

    @Nullable VertexBuffer outline(SceneDefinition.Area area) {
        try (ByteBufferBuilder memory = new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE)) {
            BufferBuilder builder = new BufferBuilder(memory, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            BlockPos.betweenClosedStream(area.bounds()).forEach(pos -> {
                BlockState state = scene.volume().getBlockState(pos);
                if (area.contains(pos, state)) {
                    model(pos, state, scene.definition().camera().focus(), layer -> new Flat(builder));
                }
            });
            return upload(builder);
        }
    }

    private void model(BlockPos pos, BlockState state, Vec3 origin, Function<RenderType, VertexConsumer> out) {
        if (state.getRenderShape() != RenderShape.MODEL) {
            return;
        }
        //? fabric {
        renderer.renderBatched(state, pos, scene.volume(), poses(pos, origin), out.apply(ItemBlockRenderTypes.getChunkRenderType(state)), true, random);
        //?}
        //? neoforge {
        /^BakedModel model = renderer.getBlockModel(state);
        ModelData data = model.getModelData(scene.volume(), pos, state, ModelData.EMPTY);
        random.setSeed(state.getSeed(pos));
        for (RenderType layer : model.getRenderTypes(state, random, data)) {
            renderer.renderBatched(state, pos, scene.volume(), poses(pos, origin), out.apply(layer), true, random, data, layer);
        }
        ^///?}
    }

    private static PoseStack poses(BlockPos pos, Vec3 origin) {
        PoseStack poses = new PoseStack();
        poses.translate(pos.getX() - origin.x, pos.getY() - origin.y, pos.getZ() - origin.z);
        return poses;
    }

    private static @Nullable VertexBuffer upload(BufferBuilder builder) {
        MeshData mesh = builder.build();
        if (mesh == null) {
            return null;
        }
        VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        buffer.upload(mesh);
        VertexBuffer.unbind();
        return buffer;
    }

    private record Flat(VertexConsumer out) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            out.addVertex(x, y, z).setColor(SceneView.OUTLINE);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            out.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }
}
*///?}
