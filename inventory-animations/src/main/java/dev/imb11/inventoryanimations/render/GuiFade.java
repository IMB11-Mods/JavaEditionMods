//? if >=26 {
package dev.imb11.inventoryanimations.render;

//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.TiledBlitRenderState;
import net.minecraft.util.ARGB;

import java.util.IdentityHashMap;
import java.util.Map;

// for jei/rei shit
public final class GuiFade {
    //? if >=26.4 {
    private static final Object PREMULTIPLIED = GuiPipeline.TEXTURED_PREMULTIPLIED_ALPHA;
    //?} else {
    /*private static final Object PREMULTIPLIED = RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA;
    *///?}
    private static final Map<GuiItemRenderState, Float> ITEMS = new IdentityHashMap<>();
    private static float alpha = 1f;

    public static void run(float fade, Runnable draw) {
        float previous = alpha;
        alpha = previous * fade;
        try {
            draw.run();
        } finally {
            alpha = previous;
        }
    }

    public static int color(int color) {
        return alpha < 1f ? ARGB.multiplyAlpha(color, alpha) : color;
    }

    public static GuiElementRenderState element(GuiElementRenderState element) {
        if (alpha >= 1f) return element;
        // lord help me
        return switch (element) {
            case BlitRenderState blit -> new BlitRenderState(blit.pipeline(), blit.textureSetup(), blit.pose(),
                    blit.x0(), blit.y0(), blit.x1(), blit.y1(), blit.u0(), blit.u1(), blit.v0(), blit.v1(),
                    color(blit.pipeline(), blit.color(), alpha), blit.scissorArea(), blit.bounds());
            case TiledBlitRenderState blit -> new TiledBlitRenderState(blit.pipeline(), blit.textureSetup(), blit.pose(),
                    blit.tileWidth(), blit.tileHeight(), blit.x0(), blit.y0(), blit.x1(), blit.y1(),
                    blit.u0(), blit.u1(), blit.v0(), blit.v1(),
                    color(blit.pipeline(), blit.color(), alpha), blit.scissorArea(), blit.bounds());
            case ColoredRectangleRenderState rectangle -> new ColoredRectangleRenderState(rectangle.pipeline(), rectangle.textureSetup(), rectangle.pose(),
                    rectangle.x0(), rectangle.y0(), rectangle.x1(), rectangle.y1(),
                    color(rectangle.col1()), color(rectangle.col2()), rectangle.scissorArea(), rectangle.bounds());
            default -> element;
        };
    }

    public static void trackItem(GuiItemRenderState item) {
        if (alpha < 1f) ITEMS.put(item, alpha);
    }

    public static int itemColor(GuiItemRenderState item, int color) {
        Float itemAlpha = ITEMS.get(item);
        return itemAlpha == null ? color : color(PREMULTIPLIED, color, itemAlpha);
    }

    public static void reset() {
        ITEMS.clear();
    }

    private static int color(Object pipeline, int color, float fade) {
        int faded = ARGB.multiplyAlpha(color, fade);
        return pipeline == PREMULTIPLIED ? ARGB.scaleRGB(faded, fade) : faded;
    }
}
//?} else {
/*package dev.imb11.inventoryanimations.render;

import com.mojang.blaze3d.systems.RenderSystem;

public final class GuiFade {
    private static boolean fading;
    private static float alpha;

    public static void run(float fade, Runnable draw) {
        if (!InventoryAnimator.isAnimating()) {
            draw.run();
            return;
        }

        fading = true;
        alpha = fade;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        try {
            draw.run();
        } finally {
            fading = false;
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        }
    }

    public static boolean isFading() {
        return fading;
    }

    public static float alpha(float shaderAlpha) {
        return fading ? shaderAlpha * alpha : shaderAlpha;
    }
}
*///?}
