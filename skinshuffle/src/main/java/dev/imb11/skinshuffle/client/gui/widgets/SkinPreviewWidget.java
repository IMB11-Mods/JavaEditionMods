package dev.imb11.skinshuffle.client.gui.widgets;

import dev.imb11.skinshuffle.client.config.SkinPresetManager;
import dev.imb11.skinshuffle.client.config.SkinShuffleConfig;
import dev.imb11.skinshuffle.client.gui.renderer.SkinPreviewRenderer;
import dev.imb11.skinshuffle.client.preset.SkinPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class SkinPreviewWidget extends AbstractWidget {
    private final SkinPreset selectedPreset;
    private final SkinPreviewRenderer renderer;

    public SkinPreviewWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.translatable("skinshuffle.button.preview"));
        this.active = false;
        this.selectedPreset = SkinPresetManager.getChosenPreset();
        this.renderer = new SkinPreviewRenderer(Minecraft.getInstance());
    }

    //? if >=26.4 {
    /*@Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
    *///?} else {
    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
    //?}
        if (selectedPreset == null) return;

        renderer.renderSkinPreview(
                context,
                selectedPreset,
                mouseX, mouseY,
                getX(), getY(), getRight(), getBottom(),
                0.8f,
                SkinShuffleConfig.get().widgetSkinRenderStyle,
                false,
                this.alpha
        );
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
