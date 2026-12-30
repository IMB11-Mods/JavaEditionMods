package dev.imb11.mru.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

@FunctionalInterface
public interface IconRenderer {
    void draw(GuiGraphicsExtractor guiGraphics, int x, int y);
}
