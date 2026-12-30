package dev.imb11.mru.yacl;

import com.mojang.blaze3d.platform.InputConstants;
import dev.imb11.mru.gui.RowList;
import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ControllerWidget;
import dev.isxander.yacl3.gui.utils.GuiUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
//? if >=26 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public record PickerController<T>(
        Option<T> option,
        Function<T, Component> formatter,
        @Nullable Runnable preview,
        Function<YACLScreen, Screen> picker
) implements Controller<T> {
    @Override
    public Component formatValue() {
        return this.formatter.apply(this.option.pendingValue());
    }

    @Override
    public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> dimension) {
        return new Widget(this, screen, dimension);
    }

    private static class Widget extends ControllerWidget<PickerController<?>> {
        private Widget(PickerController<?> controller, YACLScreen screen, Dimension<Integer> dimension) {
            super(controller, screen, dimension);
        }

        private int previewWidth() {
            return this.control.preview() == null ? 0 : 16;
        }

        private boolean overPreview(double mouseX) {
            return mouseX >= this.getDimension().xLimit() - this.previewWidth() - 2;
        }

        @Override
        protected Component getValueText() {
            int maxWidth = this.getDimension().width() - this.textRenderer.width(this.control.option().name()) - this.previewWidth() - this.getXPadding() * 2 - 10;
            return Component.literal(GuiUtils.shortenString(this.control.formatValue().getString(), this.textRenderer, maxWidth, "..."));
        }

        @Override
        //? if >=26.4 {
        protected void extractValueText(GuiGraphicsExtractor guiGraphics) {
            int mouseX = guiGraphics.mouseX();
        //?} else if >=26 {
        /*protected void extractValueText(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        *///?} else {
        /*protected void drawValueText(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        *///?}
            Component value = this.getValueText();
            int right = this.getDimension().xLimit() - this.getXPadding();
            guiGraphics.text(this.textRenderer, value, right - this.previewWidth() - this.textRenderer.width(value), this.getTextY(), this.getValueColor(), true);
            if (this.control.preview() != null) {
                boolean highlighted = this.hovered && this.overPreview(mouseX);
                guiGraphics.text(this.textRenderer, RowList.PLAY, right - this.textRenderer.width(RowList.PLAY), this.getTextY(), highlighted ? 0xFFFFFFA0 : this.getValueColor(), true);
            }
        }

        @Override
        protected int getUnhoveredControlWidth() {
            return super.getUnhoveredControlWidth() + this.previewWidth();
        }

        @Override
        protected int getHoveredControlWidth() {
            return this.getUnhoveredControlWidth();
        }

        private boolean click(double mouseX, double mouseY, int button) {
            if (button != InputConstants.MOUSE_BUTTON_LEFT || !this.isMouseOver(mouseX, mouseY) || !this.isAvailable()) {
                return false;
            }
            if (this.control.preview() != null && this.overPreview(mouseX)) {
                this.control.preview().run();
            } else {
                this.open();
            }
            return true;
        }

        private void open() {
            this.playDownSound();
            //~ if >=26 'getInstance().setScreen' -> 'getInstance().gui.setScreen'
            Minecraft.getInstance().gui.setScreen(this.control.picker().apply(this.screen));
        }

        @Override
        //? if >=26 {
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            return this.click(event.x(), event.y(), event.button());
        }
        //?} else {
        /*public boolean onMouseClicked(double mouseX, double mouseY, int button) {
            return this.click(mouseX, mouseY, button);
        }
        *///?}

        @Override
        //? if >=26 {
        public boolean keyPressed(KeyEvent event) {
            if (this.focused && this.isAvailable() && event.isSelection()) {
        //?} else {
        /*public boolean onKeyPressed(int key, int scanCode, int modifiers) {
            if (this.focused && this.isAvailable() && net.minecraft.client.gui.navigation.CommonInputs.selected(key)) {
        *///?}
                this.open();
                return true;
            }
            return false;
        }
    }
}
