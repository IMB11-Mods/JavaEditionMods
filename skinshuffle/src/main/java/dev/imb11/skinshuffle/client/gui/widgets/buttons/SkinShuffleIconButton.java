package dev.imb11.skinshuffle.client.gui.widgets.buttons;

import java.util.function.Function;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class SkinShuffleIconButton extends Button {
    private final Function<SkinShuffleIconButton, Identifier> iconTexture;

    public SkinShuffleIconButton(int x, int y, Component message, OnPress onPress, Function<SkinShuffleIconButton, Identifier> iconTexture) {
        super(x, y, 20, 20, message, onPress, DEFAULT_NARRATION);
        this.iconTexture = iconTexture;
        this.setTooltipMessage(message);
    }

    public void setTooltipMessage(Component message) {
        this.setMessage(message);
        this.setTooltip(Tooltip.create(message));
    }

    //? if >=26.4 {
    /*@Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        boolean hovered = graphics.containsPointInScissor(graphics.mouseX(), graphics.mouseY()) && this.areCoordinatesInRectangle(graphics.mouseX(), graphics.mouseY());
    *///?} else {
    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        boolean hovered = this.isHovered();
    //?}
        this.extractDefaultSprite(graphics);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                iconTexture.apply(this),
                this.getX() + this.getWidth() / 2 - (16 / 2),
                this.getY() + this.getHeight() / 2 - (16 / 2),
                0,
                hovered ? 16 : 0,
                16,
                16,
                16,
                32
        );
    }
}
