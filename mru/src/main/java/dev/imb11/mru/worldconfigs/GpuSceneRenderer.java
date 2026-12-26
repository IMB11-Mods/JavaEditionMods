//? if >=26 {
package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
//? if >=26.4 {
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.StagedVertexBuffer;
//?} else {
/*import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.textures.GpuTextureView;
*///?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

import java.util.ArrayList;
import java.util.List;

final class GpuSceneRenderer implements SceneRenderer {
    private record Draw(PreparedRenderType type, GpuMesh mesh) {
        static Draw withIndices(PreparedRenderType type, GpuMesh mesh) {
            RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS).getBuffer(mesh.indices());
            return new Draw(type, mesh);
        }

        //? if >=26.4 {
        void execute(RenderPass pass) {
            RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
            type.drawFromBuffer(new StagedVertexBuffer.ExecuteInfo(mesh.vertices(), indices.getBuffer(), indices.type(), 0, 0, mesh.indices(), PrimitiveTopology.QUADS), pass);
        }
        //?} else {
        /*void execute() {
            RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
            type.drawFromBuffer(mesh.vertices(), indices.getBuffer(mesh.indices()), indices.type(), 0, 0, mesh.indices());
        }
        *///?}
    }

    private final Scene scene;
    private final int background;
    private final Lightmap lightmap = new Lightmap();
    private final Lighting lighting = new Lighting();
    private final Projection projection = new Projection();
    private final ProjectionMatrixBuffer projectionBuffer = new ProjectionMatrixBuffer("World config scene");
    private final GpuBuffer fog;
    private final GpuOutline outline = new GpuOutline();
    //? if >=26.4 {
    private final RenderTarget target = new TextureTarget("World config scene", 1, 1, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
    //?} else {
    /*private final RenderTarget target = new TextureTarget("World config scene", 1, 1, true, GpuFormat.RGBA8_UNORM);
    *///?}
    private @Nullable BlockStateModelSet models;
    private @Nullable SceneMeshes<GpuMesher.Section, GpuMesh> meshes;
    private @Nullable RuntimeException failure;

    GpuSceneRenderer(Scene scene) {
        SceneDefinition.Environment environment = scene.definition().environment();
        this.scene = scene;
        background = ARGB.opaque(environment.background());
        lighting.updateLevel(CardinalLighting.Type.DEFAULT);

        LightmapRenderState light = new LightmapRenderState();
        light.needsUpdate = true;
        light.skyFactor = SceneLight.SKY_FACTOR;
        light.skyLightColor = ARGB.vector3fFromRGB24(environment.skyLight());
        light.blockFactor = SceneLight.BLOCK_FACTOR;
        light.blockLightTint = ARGB.vector3fFromRGB24(environment.blockLight());
        light.ambientColor = ARGB.vector3fFromRGB24(environment.ambient());
        light.brightness = SceneLight.BRIGHTNESS;
        lightmap.render(light);

        List<Float> fade = environment.fade();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            fog = RenderSystem.getDevice().createBuffer(() -> "World config fog", GpuBuffer.USAGE_UNIFORM, Std140Builder.onStack(stack, FogRenderer.FOG_UBO_SIZE)
                .putVec4(ARGB.vector4fFromARGB32(background))
                .putFloat(Float.MAX_VALUE)
                .putFloat(Float.MAX_VALUE)
                .putFloat(fade.get(0))
                .putFloat(fade.get(1))
                .putFloat(Float.MAX_VALUE)
                .putFloat(Float.MAX_VALUE)
                .get());
        }
    }

    @Override
    public boolean build(long budgetNanos) {
        if (failure != null) {
            throw failure;
        }
        BlockStateModelSet current = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        if (current != models) {
            freeMeshes();
            models = current;
            GpuMesher mesher = new GpuMesher(scene);
            meshes = new SceneMeshes<>(scene, mesher::section, GpuMesher.Section::close, mesher::outline, GpuMesh::close);
        }
        return meshes.build(budgetNanos);
    }

    @Override
    public void draw(SceneView view, GuiGraphicsExtractor graphics, int width, int height) {
        if (width == 0 || height == 0) {
            return;
        }
        graphics.fill(0, 0, width, height, background);
        ScenePicture picture = new ScenePicture(this, view, width, height);
        //? fabric {
        graphics.guiRenderState.addPicturesInPictureState(picture);
        //?}
        //? neoforge {
        /*graphics.submitPictureInPictureRenderState(picture);
        *///?}
    }

    @Nullable GpuTextureView render(SceneView view, int width, int height, FeatureRenderDispatcher features) {
        try {
            drawFrame(view, width, height, features);
            return target.getColorTextureView();
        } catch (RuntimeException | LinkageError e) {
            failure = new IllegalStateException(e);
            return null;
        }
    }

    private void drawFrame(SceneView view, int width, int height, FeatureRenderDispatcher features) {
        if (target.width != width || target.height != height) {
            target.resize(width, height);
        }
        projection.setupPerspective(view.near(), view.far(), SceneView.FOV, width, height);

        GpuBufferSlice oldProjection = RenderSystem.getProjectionMatrixBuffer();
        ProjectionType oldProjectionType = RenderSystem.getProjectionType();
        GpuBufferSlice oldFog = RenderSystem.getShaderFog();
        GpuBufferSlice oldLights = RenderSystem.getShaderLights();
        RenderSystem.getModelViewStack().pushMatrix().set(view.modelView());
        try {
            RenderSystem.setProjectionMatrix(projectionBuffer.getBuffer(projection), ProjectionType.PERSPECTIVE);
            RenderSystem.setShaderFog(fog.slice());
            lighting.setupFor(Lighting.Entry.LEVEL);
            SceneLight.override = lightmap.getTextureView();

            SubmitNodeStorage nodes = new SubmitNodeStorage();
            view.actors().draw(view, nodes);
            try (FeatureRenderDispatcher.PreparedFrame frame = features.prepareFrame(nodes)) {
                drawScene(frame);
                if (view.outlined() != null) {
                    GpuMesh blocks = meshes.outline(view.outlined());
                    outline.draw(target, shape -> drawOutline(shape, blocks, frame));
                }
            }
        } finally {
            //? if <26.4 {
            /*RenderSystem.outputColorTextureOverride = null;
            RenderSystem.outputDepthTextureOverride = null;
            *///?}
            SceneLight.override = null;
            RenderSystem.getModelViewStack().popMatrix();
            RenderSystem.setShaderLights(oldLights);
            RenderSystem.setShaderFog(oldFog);
            RenderSystem.setProjectionMatrix(oldProjection, oldProjectionType);
        }
    }

    private void drawScene(FeatureRenderDispatcher.PreparedFrame frame) {
        List<Draw> opaque = new ArrayList<>(draws(ChunkSectionLayer.SOLID, RenderTypes.solidMovingBlock()));
        opaque.addAll(draws(ChunkSectionLayer.CUTOUT, RenderTypes.cutoutMovingBlock()));
        List<Draw> translucent = draws(ChunkSectionLayer.TRANSLUCENT, RenderTypes.translucentMovingBlock());
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(), ARGB.vector4fFromARGB32(background), target.getDepthTexture(), 0);
        //? if >=26.4 {
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "World config scene", RenderPassLayouts.COLOR_DEPTH, target.getColorTextureView(), target.getDepthTextureView())) {
            opaque.forEach(draw -> draw.execute(pass));
            FeatureRenderDispatcher.renderAllFeatures(pass, frame);
            translucent.forEach(draw -> draw.execute(pass));
        }
        //?} else {
        /*RenderSystem.outputColorTextureOverride = target.getColorTextureView();
        RenderSystem.outputDepthTextureOverride = target.getDepthTextureView();
        opaque.forEach(Draw::execute);
        frame.executeSolid();
        frame.executeTranslucent();
        frame.executeTranslucentAfterTerrain();
        frame.executeAlwaysOnTop();
        translucent.forEach(Draw::execute);
        *///?}
    }

    private List<Draw> draws(ChunkSectionLayer layer, RenderType renderType) {
        PreparedRenderType type = renderType.prepare();
        List<Draw> draws = new ArrayList<>();
        for (GpuMesher.Section section : meshes.visible()) {
            GpuMesh mesh = section.layers().get(layer);
            if (mesh != null) {
                draws.add(Draw.withIndices(at(section.box(), type), mesh));
            }
        }
        return draws;
    }

    private PreparedRenderType at(BoundingBox box, PreparedRenderType type) {
        Vector3f offset = new Vec3(box.minX(), box.minY(), box.minZ()).subtract(scene.definition().camera().focus()).toVector3f();
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), new Vector4f(1), offset, new Matrix4f());
        //? if >=26.4 {
        return new PreparedRenderType(type.name(), type.pipelineProvider(), transforms, type.textures());
        //?} else {
        /*return new PreparedRenderType(type.pipeline(), type.outputTarget(), transforms, type.scissorState(), type.textures());
        *///?}
    }

    private void drawOutline(RenderTarget shape, @Nullable GpuMesh blocks, FeatureRenderDispatcher.PreparedFrame frame) {
        PreparedRenderType type = RenderTypes.outline(TextureAtlas.LOCATION_BLOCKS).prepare();
        //? if >=26.4 {
        if (blocks != null) {
            Draw draw = Draw.withIndices(new PreparedRenderType(type.name(), stage -> GpuOutline.VISIBLE_BLOCKS, type.dynamicTransforms(), type.textures()), blocks);
            try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "World config block outline", RenderPassLayouts.COLOR_DEPTH, shape.getColorTextureView(), target.getDepthTextureView())) {
                draw.execute(pass);
            }
        }
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "World config outline", RenderPassLayouts.COLOR_ONLY, shape.getColorTextureView())) {
            frame.executeOutline(pass);
        }
        //?} else {
        /*RenderSystem.outputColorTextureOverride = shape.getColorTextureView();
        if (blocks != null) {
            new Draw(new PreparedRenderType(GpuOutline.VISIBLE_BLOCKS, type.outputTarget(), type.dynamicTransforms(), type.scissorState(), type.textures()), blocks).execute();
        }
        frame.executeOutline();
        *///?}
    }

    private void freeMeshes() {
        if (meshes != null) {
            meshes.close();
        }
    }

    @Override
    public void close() {
        freeMeshes();
        outline.close();
        target.destroyBuffers();
        fog.close();
        projectionBuffer.close();
        lighting.close();
        lightmap.close();
    }
}
//?}
