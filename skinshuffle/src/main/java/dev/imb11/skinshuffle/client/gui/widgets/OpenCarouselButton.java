package dev.imb11.skinshuffle.client.gui.widgets;

import dev.imb11.skinshuffle.client.gui.GeneratedScreens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class OpenCarouselButton extends Button {
    public OpenCarouselButton(int x, int y, int width, int height) {
        super(x, y, width, height, Component.translatable("skinshuffle.button"), (btn) -> {
            var client = Minecraft.getInstance();
            client.gui.setScreen(GeneratedScreens.getCarouselScreen(client.gui.screen()));
        }, textSupplier -> Component.empty());
    }

    //? if >=26.4 {
    /*@Override
    protected void extractContents(GuiGraphicsExtractor context) {
    *///?} else {
    @Override
    protected void extractContents(GuiGraphicsExtractor context, int mouseX, int mouseY, float f) {
    //?}
        this.extractDefaultSprite(context);
        this.extractDefaultLabel(context.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }
}