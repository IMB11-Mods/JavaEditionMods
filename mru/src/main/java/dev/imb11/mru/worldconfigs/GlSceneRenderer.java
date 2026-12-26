//? if <26 {
/*package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

import java.util.List;

final class GlSceneRenderer implements SceneRenderer {
    private final Minecraft minecraft = Minecraft.getInstance();
    private final Scene scene;
    private final GlMesher mesher;
    private final Vector3f background;
    private final DynamicTexture lightmap;
    private final TextureTarget target;
    private final GlOutline outline;
    private SceneMeshes<GlMesher.Section, VertexBuffer> meshes;
    private BakedModel bakedModels;

    GlSceneRenderer(Scene scene) {
        SceneDefinition.Environment environment = scene.definition().environment();
        Window window = minecraft.getWindow();
        this.scene = scene;
        mesher = new GlMesher(scene);
        background = rgb(environment.background());
        lightmap = lightmap(environment);
        target = new TextureTarget(window.getWidth(), window.getHeight(), true, Minecraft.ON_OSX);
        target.setClearColor(background.x, background.y, background.z, 1);
        outline = new GlOutline(target);
        meshes = meshes();
        bakedModels = minecraft.getModelManager().getMissingModel();
    }

    private SceneMeshes<GlMesher.Section, VertexBuffer> meshes() {
        return new SceneMeshes<>(scene, mesher::section, GlMesher.Section::close, mesher::outline, VertexBuffer::close);
    }

    @Override
    public boolean build(long budgetNanos) {
        BakedModel current = minecraft.getModelManager().getMissingModel();
        if (current != bakedModels) {
            bakedModels = current;
            meshes.close();
            meshes = meshes();
        }
        return meshes.build(budgetNanos);
    }

    @Override
    public void draw(SceneView view, GuiGraphicsExtractor graphics, int width, int height) {
        graphics.flush();
        drawScene(view, (float) width / height);

        RenderSystem.setShaderTexture(0, target.getColorTextureId());
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        Matrix4f pose = graphics.pose().last().pose();
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(pose, 0, 0, 0).setUv(0, 1);
        quad.addVertex(pose, 0, height, 0).setUv(0, 0);
        quad.addVertex(pose, width, height, 0).setUv(1, 0);
        quad.addVertex(pose, width, 0, 0).setUv(1, 1);
        BufferUploader.drawWithShader(quad.buildOrThrow());
    }

    private void drawScene(SceneView view, float aspect) {
        Matrix4f projection = RenderSystem.getProjectionMatrix();
        VertexSorting sorting = RenderSystem.getVertexSorting();
        float[] color = RenderSystem.getShaderColor().clone();
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        try {
            minecraft.gameRenderer.setPanoramicMode(true);
            SceneLight.texture = lightmap.getId();
            modelView.set(view.modelView());
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(
                new Matrix4f().setPerspective((float) Math.toRadians(SceneView.FOV), aspect, view.near(), view.far()),
                VertexSorting.byDistance(view.modelView().originAffine(new Vector3f()))
            );
            List<Float> fade = scene.definition().environment().fade();
            RenderSystem.setShaderFogStart(fade.get(0));
            RenderSystem.setShaderFogEnd(fade.get(1));
            RenderSystem.setShaderFogShape(FogShape.CYLINDER);
            RenderSystem.setShaderFogColor(background.x, background.y, background.z);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            Lighting.setupLevel();

            Window window = minecraft.getWindow();
            if (target.width != window.getWidth() || target.height != window.getHeight()) {
                target.resize(window.getWidth(), window.getHeight(), Minecraft.ON_OSX);
            }
            redirect(minecraft.getMainRenderTarget(), target, () -> drawContents(view));
        } finally {
            minecraft.gameRenderer.setPanoramicMode(false);
            SceneLight.texture = 0;
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(projection, sorting);
            FogRenderer.setupNoFog();
            RenderSystem.setShaderColor(color[0], color[1], color[2], color[3]);
            Lighting.setupFor3DItems();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.depthFunc(GlConst.GL_LEQUAL);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            minecraft.getMainRenderTarget().bindWrite(true);
        }
    }

    private static void redirect(RenderTarget from, RenderTarget to, Runnable drawing) {
        int framebuffer = from.frameBufferId;
        from.frameBufferId = to.frameBufferId;
        try {
            drawing.run();
        } finally {
            from.frameBufferId = framebuffer;
        }
    }

    private void drawContents(SceneView view) {
        target.clear(Minecraft.ON_OSX);
        RenderTarget shape = view.outlined() == null ? null : outline.begin();
        target.bindWrite(true);
        if (shape == null) {
            drawLayers(view, null);
        } else {
            redirect(minecraft.levelRenderer.entityTarget(), shape, () -> {
                drawLayers(view, shape);
                drawBlockOutline(view.outlined());
            });
            outline.finish();
        }
    }

    private void drawLayers(SceneView view, @Nullable RenderTarget shape) {
        List<GlMesher.Section> sections = meshes.visible();
        for (RenderType layer : RenderType.chunkBufferLayers()) {
            if (layer == RenderType.translucent()) {
                drawActors(view, shape);
            }
            drawLayer(layer, sections);
        }
    }

    private void drawLayer(RenderType layer, List<GlMesher.Section> sections) {
        Vec3 focus = scene.definition().camera().focus();
        layer.setupRenderState();
        ShaderInstance shader = RenderSystem.getShader();
        shader.setDefaultUniforms(VertexFormat.Mode.QUADS, RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), minecraft.getWindow());
        shader.apply();
        for (GlMesher.Section section : sections) {
            VertexBuffer mesh = section.layers().get(layer);
            if (mesh != null) {
                BoundingBox box = section.box();
                shader.CHUNK_OFFSET.set((float) (box.minX() - focus.x), (float) (box.minY() - focus.y), (float) (box.minZ() - focus.z));
                shader.CHUNK_OFFSET.upload();
                mesh.bind();
                mesh.draw();
            }
        }
        shader.CHUNK_OFFSET.set(0F, 0F, 0F);
        shader.clear();
        VertexBuffer.unbind();
        layer.clearRenderState();
    }

    private void drawActors(SceneView view, @Nullable RenderTarget shape) {
        MultiBufferSource.BufferSource models = minecraft.renderBuffers().bufferSource();
        if (shape == null) {
            view.actors().draw(view, models, models);
            models.endBatch();
            return;
        }
        OutlineBufferSource outlines = minecraft.renderBuffers().outlineBufferSource();
        outlines.setColor(FastColor.ARGB32.red(SceneView.OUTLINE), FastColor.ARGB32.green(SceneView.OUTLINE), FastColor.ARGB32.blue(SceneView.OUTLINE), 255);
        copyDepth(shape);
        view.actors().draw(view, models, type -> {
            models.getBuffer(type);
            RenderSystem.enableDepthTest();
            VertexConsumer buffer = outlines.getBuffer(type);
            RenderSystem.disableDepthTest();
            return buffer;
        });
        models.endBatch();
        RenderSystem.enableDepthTest();
        outlines.endOutlineBatch();
        RenderSystem.disableDepthTest();
        copyDepth(shape);
    }

    private void copyDepth(RenderTarget shape) {
        shape.copyDepthFrom(target);
        target.bindWrite(false);
    }

    private void drawBlockOutline(String zone) {
        VertexBuffer mesh = meshes.outline(zone);
        if (mesh != null) {
            RenderType type = RenderType.outline(TextureAtlas.LOCATION_BLOCKS);
            type.setupRenderState();
            RenderSystem.enableDepthTest();
            RenderSystem.polygonOffset(-1, -10);
            RenderSystem.enablePolygonOffset();
            mesh.bind();
            mesh.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
            VertexBuffer.unbind();
            RenderSystem.polygonOffset(0, 0);
            RenderSystem.disablePolygonOffset();
            RenderSystem.disableDepthTest();
            type.clearRenderState();
        }
    }

    private static DynamicTexture lightmap(SceneDefinition.Environment environment) {
        DynamicTexture texture = new DynamicTexture(16, 16, false);
        for (int sky = 0; sky < 16; sky++) {
            for (int block = 0; block < 16; block++) {
                float whiteness = 2 * block / 15F - 1;
                Vector3f color = rgb(environment.blockLight()).lerp(new Vector3f(1), 0.9F * whiteness * whiteness).mul(brightness(block) * SceneLight.BLOCK_FACTOR)
                    .add(rgb(environment.skyLight()).mul(brightness(sky) * SceneLight.SKY_FACTOR))
                    .add(rgb(environment.ambient()))
                    .min(new Vector3f(1));
                float darkness = 1 - Math.max(color.x, Math.max(color.y, color.z));
                color.mul(Mth.lerp(SceneLight.BRIGHTNESS, 1, (1 + darkness) * (1 + darkness * darkness)));
                texture.getPixels().setPixelRGBA(block, sky, FastColor.ABGR32.color(255, FastColor.as8BitChannel(color.z), FastColor.as8BitChannel(color.y), FastColor.as8BitChannel(color.x)));
            }
        }
        texture.upload();
        return texture;
    }

    private static float brightness(int light) {
        float level = light / 15F;
        return level / (4 - 3 * level);
    }

    private static Vector3f rgb(int color) {
        return Vec3.fromRGB24(color).toVector3f();
    }

    @Override
    public void close() {
        meshes.close();
        outline.close();
        lightmap.close();
        target.destroyBuffers();
        minecraft.getMainRenderTarget().bindWrite(true);
    }
}
*///?}
