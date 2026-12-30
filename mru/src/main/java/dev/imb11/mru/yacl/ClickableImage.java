package dev.imb11.mru.yacl;

import dev.isxander.yacl3.gui.image.ImageRenderer;

public interface ClickableImage extends ImageRenderer {
    boolean mouseClicked(double mouseX, double mouseY);
}
