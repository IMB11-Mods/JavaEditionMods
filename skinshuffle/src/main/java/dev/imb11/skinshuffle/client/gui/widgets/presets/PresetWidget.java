package dev.imb11.skinshuffle.client.gui.widgets.presets;

import dev.imb11.skinshuffle.client.config.SkinPresetManager;
import dev.imb11.skinshuffle.client.config.SkinShuffleConfig;
import dev.imb11.skinshuffle.client.gui.PresetEditScreen;
import dev.imb11.skinshuffle.client.gui.carousels.CarouselScreen;
import dev.imb11.skinshuffle.client.gui.renderer.SkinPreviewRenderer;
import dev.imb11.skinshuffle.client.preset.SkinPreset;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.Component;

public abstract class PresetWidget<S extends CarouselScreen> extends AbstractCardWidget<S> {
    protected final SkinPreset skinPreset;
    private final boolean showButtons;
    private final SkinPreviewRenderer renderer;
    protected Button editButton;
    protected Button copyButton;
    protected Button deleteButton;
    protected double scaleFactor;

    public PresetWidget(S parent, SkinPreset skinPreset) {
        super(parent.getCardWidth(), parent.getCardHeight(), parent);

        this.skinPreset = skinPreset;
        this.skinPreset.getSkin().getTexture();
        this.renderer = new SkinPreviewRenderer(client);

        this.showButtons = true;

        if (showButtons) {
            this.editButton = Button.builder(
                    Component.translatable("skinshuffle.carousel.preset_widget.edit"),
                    button -> client.gui.setScreen(new PresetEditScreen(this, this.parent, this.skinPreset))
            ).size(0, 0).build();

            this.copyButton = Button.builder(
                    Component.translatable("skinshuffle.carousel.preset_widget.copy"),
                    button -> {
                        SkinPreset presetCopy = this.skinPreset.copy();
                        presetCopy.setName(this.skinPreset.getName() + " (Copy)");
                        SkinPresetManager.addPreset(presetCopy);
                        this.parent.refresh();
                    }
            ).size(0, 0).build();

            this.deleteButton = Button.builder(
                    Component.translatable("skinshuffle.carousel.preset_widget.delete"),
                    button -> {
                        ConfirmScreen confirmScreen = new ConfirmScreen(result -> {
                            if (result) {
                                SkinPresetManager.deletePreset(this.skinPreset);
                            }
                            this.parent.refresh();
                            this.client.gui.setScreen(this.parent);
                        }, Component.translatable("skinshuffle.carousel.confirmations.delete_preset.title"), Component.translatable("skinshuffle.carousel.confirmations.delete_preset.message"));
                        this.client.gui.setScreen(confirmScreen);
                    }
            ).size(0, 0).build();

            if (SkinPresetManager.getLoadedPresets().size() < 2) this.deleteButton.active = false;

            addChild(deleteButton);
            addChild(editButton);
            addChild(copyButton);
        }
    }

    @Override
    public void setActive(boolean active) {
        super.setActive(active);

        for (AbstractWidget child : this.children()) {
            if (child.equals(this.deleteButton) && SkinPresetManager.getLoadedPresets().size() < 2) continue;
            child.active = active;
        }
    }

    @Override
    protected void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int borderColour = this.active ? 0xDF000000 : 0x5F000000;

        if (SkinPresetManager.getChosenPreset().equals(this.skinPreset)) {
            borderColour = this.active ? 0xDF0096FF : 0x5F0096FF;
        } else if (SkinPresetManager.getApiPreset() != null) {
            if (SkinPresetManager.getApiPreset().equals(this.skinPreset)) {
                borderColour = this.active ? 0xDF00FF00 : 0x5F00FF00;
            }
        }

        this.drawBorder(graphics, getX(), getY(), getWidth(), getHeight(), borderColour);
        graphics.fill(getX() + 1, getY() + 1, getX() + getWidth() - 1, getY() + getHeight() - 1, this.active ? 0x7F000000 : 0x0D000000);
    }

    public void drawBorder(GuiGraphicsExtractor context, int x, int y, int width, int height, int color) {
        context.fill(x, y, x + width, y + 1, color);
        context.fill(x, y + height - 1, x + width, y + height, color);
        context.fill(x, y + 1, x + 1, y + height - 1, color);
        context.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, delta);

        // Render name
        var margin = this.client.font.lineHeight / 2;
        var name = this.skinPreset.getName() != null ? this.skinPreset.getName() : "Unnamed Preset";
        var nameWidth = this.client.font.width(name);
        var halfWidth = this.width / 2;
        var halfNameWidth = nameWidth / 2;
        graphics.text(this.client.font,
                Component.nullToEmpty(name),
                getX() + halfWidth - Math.min(halfWidth - margin, halfNameWidth), getY() + margin,
                this.active ? 0xFFFFFFFF : 0xFF808080); // Get render style
        SkinShuffleConfig.SkinRenderStyle renderStyle =
                SkinShuffleConfig.get().carouselSkinRenderStyle;

        // Get the preview bounds from the subclass
        int[] bounds = getPreviewBounds();
        int x1 = bounds[0];
        int y1 = bounds[1];
        int x2 = bounds[2];
        int y2 = bounds[3];

        renderer.renderSkinPreview(
                graphics,
                this.skinPreset,
                mouseX, mouseY,
                x1, y1, x2, y2,
                getPreviewScaling(),
                renderStyle,
                false
        );
    }

    protected abstract float getPreviewScaling();

    /**
     * Get the rectangular area where the skin preview should be rendered.
     * Subclasses should override this to define their preview area.
     *
     * @return array of [x1, y1, x2, y2] representing the preview bounds
     */
    protected abstract int[] getPreviewBounds();

    public void setScaleFactor(double scaleFactor) {
        this.scaleFactor = scaleFactor;
    }

    public SkinPreset getPreset() {
        return this.skinPreset;
    }

    @Override
    public ScreenRectangle getRectangle() {
        return super.getRectangle();
    }

    @Override
    public void refreshState() {
        super.refreshState();
    }

    @Override
    public boolean isMovable() {
        return true;
    }
}