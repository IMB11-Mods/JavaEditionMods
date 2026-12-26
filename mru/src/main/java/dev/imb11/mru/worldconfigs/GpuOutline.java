//? if >=26 {
package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
//? if >=26.4 {
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
//?} else {
/*import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.platform.CompareOp;
*///?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import org.joml.Vector4f;

import java.util.function.Consumer;

final class GpuOutline implements AutoCloseable {
    static final RenderPipeline VISIBLE_BLOCKS = RenderPipeline.builder()
        .withLocation(Identifier.fromNamespaceAndPath("mru", "pipeline/world_config_outline"))
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withVertexShader("core/rendertype_outline")
        .withFragmentShader("core/rendertype_outline")
        .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withColorTargetState(ColorTargetState.DEFAULT)
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 1, 10))
        .build();
    private static final Identifier EFFECT = Identifier.withDefaultNamespace("entity_outline");

    private final CrossFrameResourcePool pool = new CrossFrameResourcePool(3);
    //? if >=26.4 {
    private final RenderTarget shape = new TextureTarget("World config outline", 1, 1, GpuFormat.RGBA8_UNORM, null);
    //?} else {
    /*private final RenderTarget shape = new TextureTarget("World config outline", 1, 1, false, GpuFormat.RGBA8_UNORM);
    *///?}

    void draw(RenderTarget target, Consumer<RenderTarget> contents) {
        PostChain chain = Minecraft.getInstance().getShaderManager().getPostChain(EFFECT, LevelTargetBundle.OUTLINE_TARGETS);
        if (chain == null) {
            return;
        }
        if (shape.width != target.width || shape.height != target.height) {
            shape.resize(target.width, target.height);
        }
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(shape.getColorTexture(), new Vector4f(0F));
        contents.accept(shape);

        FrameGraphBuilder graph = new FrameGraphBuilder();
        LevelTargetBundle targets = new LevelTargetBundle();
        targets.main = graph.importExternal("main", target);
        targets.entityOutline = graph.importExternal("entity_outline", shape);
        chain.addToFrame(graph, target.width, target.height, targets);
        graph.execute(pool);
        pool.endFrame();

        //? if >=26.4 {
        shape.blitAndBlendToTexture(target.getColorTextureView());
        //?} else {
        /*shape.blitAndBlendToTexture(target.getColorTextureView(), target.getDepthTextureView());
        *///?}
    }

    @Override
    public void close() {
        shape.destroyBuffers();
        pool.close();
    }
}
//?}
