package dev.imb11.mru.worldconfigs;

import net.minecraft.client.gui.GuiGraphicsExtractor;

interface SceneRenderer extends AutoCloseable {
    static SceneRenderer create(Scene scene) {
        //? if >=26 {
        return new GpuSceneRenderer(scene);
        //?} else {
        /*return new GlSceneRenderer(scene);
        *///?}
    }

    boolean build(long budgetNanos);

    void draw(SceneView view, GuiGraphicsExtractor graphics, int width, int height);

    @Override
    void close();
}
