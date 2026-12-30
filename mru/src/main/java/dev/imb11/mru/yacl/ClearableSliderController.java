package dev.imb11.mru.yacl;

import dev.imb11.mru.gui.RowList;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.controller.ValueFormatter;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.slider.ISliderController;
import dev.isxander.yacl3.gui.controllers.slider.SliderControllerElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
//? if >=26
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public record ClearableSliderController(
        Option<Float> option,
        double min,
        double max,
        double interval,
        ValueFormatter<Float> formatter
) implements ISliderController<Float> {
    public static final float UNSET = Float.NaN;

    private boolean isUnset() {
        return this.option.pendingValue().isNaN();
    }

    @Override
    public void setPendingValue(double value) {
        this.option.requestSet((float) value);
    }

    @Override
    public double pendingValue() {
        return this.isUnset() ? 1 : this.option.pendingValue();
    }

    @Override
    public Component formatValue() {
        return this.isUnset() ? Component.translatable("mru.config.unset") : this.formatter.format(this.option.pendingValue());
    }

    @Override
    public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> dimension) {
        return new Widget(this, screen, dimension);
    }

    private static class Widget extends SliderControllerElement {
        private static final int BUTTON_SIZE = 20;

        private final ClearableSliderController controller;
        private final Button clearButton;

        private Widget(ClearableSliderController controller, YACLScreen screen, Dimension<Integer> dimension) {
            super(controller, screen, dimension.expanded(-BUTTON_SIZE, 0), controller.min(), controller.max(), controller.interval());
            this.controller = controller;
            this.clearButton = Button.builder(Component.literal(RowList.DELETE), button -> controller.option().requestSet(UNSET))
                    .size(BUTTON_SIZE, BUTTON_SIZE)
                    .tooltip(Tooltip.create(Component.translatable("mru.config.clear")))
                    .build();
        }

        @Override
        //? if >=26.4 {
        public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
            super.extractRenderState(guiGraphics);
            this.placeClearButton();
            this.clearButton.extractRenderState(guiGraphics);
        }
        //?} else if >=26 {
        /*public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
            super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
            this.placeClearButton();
            this.clearButton.extractRenderState(guiGraphics, mouseX, mouseY, delta);
        }
        *///?} else {
        /*public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
            super.render(guiGraphics, mouseX, mouseY, delta);
            this.placeClearButton();
            this.clearButton.render(guiGraphics, mouseX, mouseY, delta);
        }
        *///?}

        private void placeClearButton() {
            this.clearButton.setX(this.getDimension().xLimit() + BUTTON_SIZE);
            this.clearButton.setY(this.getDimension().y());
            this.clearButton.active = this.isAvailable() && !this.controller.isUnset();
        }

        @Override
        public boolean isHovered() {
            return super.isHovered() && !this.clearButton.isHovered();
        }

        @Override
        public boolean isMouseOver(double mouseX, double mouseY) {
            return super.isMouseOver(mouseX, mouseY) || this.clearButton.isMouseOver(mouseX, mouseY);
        }

        @Override
        //? if >=26 {
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            return this.clearButton.mouseClicked(event, doubleClick) || super.mouseClicked(event, doubleClick);
        }
        //?} else {
        /*public boolean onMouseClicked(double mouseX, double mouseY, int button) {
            return this.clearButton.mouseClicked(mouseX, mouseY, button) || super.onMouseClicked(mouseX, mouseY, button);
        }
        *///?}
    }
}
