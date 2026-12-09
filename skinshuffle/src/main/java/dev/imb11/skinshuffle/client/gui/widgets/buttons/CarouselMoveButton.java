package dev.imb11.skinshuffle.client.gui.widgets.buttons;

import dev.imb11.skinshuffle.SkinShuffle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class CarouselMoveButton extends AbstractWidget {
    private static final Identifier ARROW_TEXTURES = SkinShuffle.id("textures/gui/carousel_arrows.png");
    private final Type type;
    private @Nullable Runnable action;

    public CarouselMoveButton(int x, int y, boolean isRight) {
        this(isRight ? Type.RIGHT : Type.LEFT, isRight ? x - 16 : x, y);
    }

    private CarouselMoveButton(Type type, int x, int y) {
        super(x, y, 16, 16, Component.translatable("skinshuffle.carousel." + type.name));
        this.type = type;
    }

    public void setCallback(@Nullable Runnable action) {
        this.action = action;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (this.action != null) {
            try {
                this.action.run();
            } catch (Exception e) {
                throw new RuntimeException("Failed to trigger callback for CarouselMoveButton{x=" + getX() + ", y=" + getY() + "}\n" + e);
            }
        }
    }

    //? if >=26.4 {
    /*@Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        boolean highlighted = this.isFocused() || graphics.containsPointInScissor(graphics.mouseX(), graphics.mouseY()) && this.areCoordinatesInRectangle(graphics.mouseX(), graphics.mouseY());
    *///?} else {
    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        boolean highlighted = this.isHoveredOrFocused();
    //?}
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                ARROW_TEXTURES,
                getX(),
                getY(),
                this.type.u,
                (this.active ? (highlighted ? this.type.height : 0) : this.type.height),
                width,
                height,
                this.type.width,
                this.type.height,
                64,
                64
        );
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }

    public enum Type {
        LEFT("left", 0),
        RIGHT("right", 8),
        UP("up", 16),
        DOWN("down", 24),
        LEFT_RIGHT("left_right", 32, 16, 16),
        UP_DOWN("up_down", 48, 16, 16);

        public final String name;
        public final int u;
        public final int width;
        public final int height;

        Type(String name, int u) {
            this.name = name;
            this.u = u;
            this.width = 8;
            this.height = 8;
        }

        Type(String name, int u, int width, int height) {
            this.name = name;
            this.u = u;
            this.width = width;
            this.height = height;
        }
    }
}
