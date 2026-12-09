package dev.imb11.skinshuffle.client.gui.carousels;

import dev.imb11.skinshuffle.SkinShuffle;
import dev.imb11.skinshuffle.client.config.CarouselView;
import dev.imb11.skinshuffle.client.gui.widgets.buttons.SkinShuffleIconButton;
import dev.imb11.skinshuffle.client.gui.widgets.presets.AbstractCardWidget;
import dev.imb11.skinshuffle.client.gui.widgets.presets.CompactPresetWidget;
import dev.imb11.skinshuffle.client.preset.SkinPreset;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class CompactCarouselScreen extends CarouselScreen {
    private static final Component SHUFFLE_BUTTON_TOOLTIP_ENABLE = Component.translatable("skinshuffle.carousel.shuffle_button.tooltip.enable");
    private static final Component SHUFFLE_BUTTON_TOOLTIP_DISABLE = Component.translatable("skinshuffle.carousel.shuffle_button.tooltip.disable");

    private boolean editMode;
    private SkinShuffleIconButton shuffleButton;

    public CompactCarouselScreen(Screen parent) {
        super(parent, CarouselView.COMPACT, CarouselView.LARGE);
    }

    @Override
    protected void init() {
        super.init();

        this.shuffleButton = this.addRenderableWidget(new SkinShuffleIconButton(46, 2, SHUFFLE_BUTTON_TOOLTIP_ENABLE,
                (btn) -> setEditMode(!isEditMode()), (btn) -> SkinShuffle.id("textures/gui/shuffle-mode-" + (isEditMode() ? "on" : "off") + ".png")));

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            this.handleCloseBehaviour();
        }).bounds(this.width / 2 - 64, this.height - 23, 128, 20).build());

        //? if >=26.4 {
        /*this.cancelButton.setVisible(false);
        this.selectButton.setVisible(false);
        *///?} else {
        this.cancelButton.visible = false;
        this.selectButton.visible = false;
        //?}

        this.setEditMode(false);
    }

    public boolean isEditMode() {
        return editMode;
    }

    private void setEditMode(boolean editMode) {
        this.editMode = editMode;
        this.shuffleButton.setTooltipMessage(editMode ? SHUFFLE_BUTTON_TOOLTIP_DISABLE : SHUFFLE_BUTTON_TOOLTIP_ENABLE);
    }

    @Override
    public int getRows() {
        return height / 120;
    }

    public int getCardHeight() {
        return (this.height - 80 - getCardGap() * (getRows() - 1)) / getRows();
    }

    @Override
    protected boolean supportsDragging() {
        return isEditMode();
    }

    @Override
    protected AbstractCardWidget widgetFromPreset(SkinPreset preset) {
        return new CompactPresetWidget(this, preset);
    }
}
