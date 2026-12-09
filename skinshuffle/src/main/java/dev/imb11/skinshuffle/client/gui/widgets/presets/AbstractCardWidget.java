package dev.imb11.skinshuffle.client.gui.widgets.presets;

import com.mojang.blaze3d.Blaze3D;
import dev.imb11.skinshuffle.client.gui.carousels.CarouselScreen;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.util.Mth;

public abstract class AbstractCardWidget<S extends CarouselScreen> extends AbstractContainerWidget {
    protected final Minecraft client = Minecraft.getInstance();
    protected final S parent;
    public double lastX;
    public double lastY;
    public double lastPositionTime = Double.MIN_VALUE;
    private final List<AbstractWidget> children = new ArrayList<>();
    private final Map<AbstractWidget, ScreenPosition> childOffsets = new HashMap<>();
    private int layoutX;
    private int layoutY;

    private boolean cardDragging;
    private double dragStartX;
    private double dragStartY;

    public AbstractCardWidget(int width, int height, S parent) {
        super(0, 0, width, height, CommonComponents.EMPTY);
        this.parent = parent;
    }

    public int getDeltaX(int x) {
        var deltaTime = (Blaze3D.getTime() - lastPositionTime) * 5;
        deltaTime = Math.clamp(deltaTime, 0, 1);
        deltaTime = Math.sin(deltaTime * Math.PI / 2);
        return (int) Mth.lerp(deltaTime, lastX, x);
    }

    public int getDeltaY(int y) {
        var deltaTime = (Blaze3D.getTime() - lastPositionTime) * 5;
        deltaTime = Math.clamp(deltaTime, 0, 1);
        deltaTime = Math.sin(deltaTime * Math.PI / 2);
        return (int) Mth.lerp(deltaTime, lastY, y);
    }

    public void refreshLastPosition() {
        this.lastX = getDeltaX(layoutX);
        this.lastY = getDeltaY(layoutY);
        this.lastPositionTime = Blaze3D.getTime();
    }

    public abstract boolean isMovable();

    public void refreshState() {
    }

    public void updateVisibility(int index) {
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void place(int layoutX, int layoutY, int offsetX) {
        this.layoutX = layoutX;
        this.layoutY = layoutY;
        this.setPosition(layoutX + offsetX, layoutY);
        this.layoutChildren();
    }

    protected <T extends AbstractWidget> T addChild(T child) {
        this.children.add(child);
        this.childOffsets.put(child, new ScreenPosition(child.getX(), child.getY()));
        return child;
    }

    protected void setChildOffset(AbstractWidget child, int x, int y) {
        this.childOffsets.put(child, new ScreenPosition(x, y));
    }

    private void layoutChildren() {
        for (AbstractWidget child : this.children) {
            ScreenPosition offset = this.childOffsets.get(child);
            child.setPosition(this.getX() + offset.x(), this.getY() + offset.y());
        }
    }

    @Override
    public List<AbstractWidget> children() {
        return this.children;
    }

    @Override
    protected int contentHeight() {
        return this.height;
    }

    //? if >=26.4 {
    /*@Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        this.extractCard(graphics, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks());
    }
    *///?} else {
    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        this.extractCard(graphics, mouseX, mouseY, delta);
    }
    //?}

    protected void extractCard(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        this.layoutChildren();
        this.extractBackground(graphics, mouseX, mouseY, delta);
        for (AbstractWidget child : this.children) {
            //? if >=26.4 {
            /*child.extractRenderState(graphics);
            *///?} else {
            child.extractRenderState(graphics, mouseX, mouseY, delta);
            //?}
        }
    }

    protected void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }

    public void setDragStart(double x, double y) {
        this.dragStartX = x;
        this.dragStartY = y;
    }

    public boolean isCardDragging() {
        return cardDragging;
    }

    public void setCardDragging(boolean cardDragging) {
        this.cardDragging = cardDragging;
    }

    public double getDragStartX() {
        return dragStartX;
    }

    public double getDragStartY() {
        return dragStartY;
    }

    public int getIndex() {
        return this.parent.carouselWidgets.indexOf(this);
    }
}
