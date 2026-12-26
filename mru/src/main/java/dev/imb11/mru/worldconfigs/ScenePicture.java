//? if >=26 {
package dev.imb11.mru.worldconfigs;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
//? if >=26.4 {
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
//?} else {
/*import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
*///?}
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public record ScenePicture(GpuSceneRenderer renderer, SceneView view, int x1, int y1) implements PictureInPictureRenderState {
    @Override
    public int x0() {
        return 0;
    }

    @Override
    public int y0() {
        return 0;
    }

    @Override
    public float scale() {
        return 1;
    }

    @Override
    public @Nullable ScreenRectangle scissorArea() {
        return null;
    }

    @Override
    public ScreenRectangle bounds() {
        return new ScreenRectangle(0, 0, x1, y1);
    }

    public static class Renderer extends PictureInPictureRenderer<ScenePicture> {
        @Override
        public void prepare(ScenePicture picture, GuiRenderState gui, FeatureRenderDispatcher features, int guiScale) {
            GpuTextureView texture = picture.renderer.render(picture.view, picture.x1 * guiScale, picture.y1 * guiScale, features);
            if (texture == null) {
                return;
            }
            gui.addBlitToCurrentLayer(new BlitRenderState(
                //? if >=26.4 {
                GuiPipeline.OPAQUE_TEXTURED_BACKGROUND,
                //?} else {
                /*RenderPipelines.GUI_OPAQUE_TEXTURED_BACKGROUND,
                *///?}
                TextureSetup.singleTexture(texture, RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)),
                picture.pose(), 0, 0, picture.x1, picture.y1, 0, 1, 1, 0, -1, null, null
            ));
        }

        @Override
        public Class<ScenePicture> getRenderStateClass() {
            return ScenePicture.class;
        }

        @Override
        protected void renderToTexture(ScenePicture picture, PoseStack poses, SubmitNodeCollector nodes) {
        }

        @Override
        protected String getTextureLabel() {
            return "world config";
        }
    }
}
//?}
