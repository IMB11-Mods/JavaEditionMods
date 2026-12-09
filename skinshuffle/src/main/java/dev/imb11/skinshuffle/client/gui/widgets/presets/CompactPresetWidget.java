package dev.imb11.skinshuffle.client.gui.widgets.presets;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.InputConstants;
import dev.imb11.skinshuffle.client.config.SkinPresetManager;
import dev.imb11.skinshuffle.client.gui.carousels.CompactCarouselScreen;
import dev.imb11.skinshuffle.client.preset.SkinPreset;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Matrix3x2fStack;

public class CompactPresetWidget extends PresetWidget<CompactCarouselScreen> {
    private static final RandomSource WIGGLE_RANDOM = RandomSource.create();
    private final float wiggleAmount = (WIGGLE_RANDOM.nextFloat() + 1f) * Mth.DEG_TO_RAD;
    private final float wiggleSpeed = WIGGLE_RANDOM.nextFloat() * 4f + 16f;
    protected Button selectButton;

    public CompactPresetWidget(CompactCarouselScreen parent, SkinPreset skinPreset) {
        super(parent, skinPreset);

        setChildOffset(editButton, (getWidth() / 2) + 4, getHeight() - 48);
        editButton.setSize(getWidth() / 2 - (4 * 2), 20);

        selectButton = addChild(Button.builder(
                Component.translatable("skinshuffle.carousel.preset_widget.select"),
                button -> {
                    SkinPresetManager.setChosenPreset(getPreset(), parent.hasEditedPreset);
                    SkinPresetManager.savePresets();
                }
        ).bounds((getWidth() / 2) + 4, getHeight() - 24, getWidth() / 2 - (4 * 2), 20).build());

        setChildOffset(copyButton, (getWidth() / 2) + 4, getHeight() - 48);
        copyButton.setSize(getWidth() / 2 - (4 * 2), 20);
        //? if >=26.4 {
        /*copyButton.setVisible(false);
        *///?} else {
        copyButton.visible = false;
        //?}

        setChildOffset(deleteButton, (getWidth() / 2) + 4, getHeight() - 24);
        deleteButton.setSize(getWidth() / 2 - (4 * 2), 20);
        deleteButton.setMessage(Component.translatable("skinshuffle.carousel.preset_widget.delete").withStyle(ChatFormatting.RED));
        //? if >=26.4 {
        /*deleteButton.setVisible(false);
        *///?} else {
        deleteButton.visible = false;
        //?}
    }

    @Override
    public void updateVisibility(int index) {
        var editMode = parent.isEditMode();

        //? if >=26.4 {
        /*selectButton.setVisible(!editMode);
        editButton.setVisible(!editMode);
        copyButton.setVisible(editMode);
        deleteButton.setVisible(editMode);
        *///?} else {
        selectButton.visible = !editMode;
        editButton.visible = !editMode;
        copyButton.visible = editMode;
        deleteButton.visible = editMode;
        //?}
    }

    @Override
    protected void extractCard(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        Matrix3x2fStack matrices = graphics.pose();
        matrices.pushMatrix();

        // Wiggle effect when in edit mode and draggable
        if (parent.isEditMode() && isMovable()) {
            float cx = getX() + getWidth() * 0.5f;
            float cy = getY() + getHeight() * 0.5f;
            matrices.translate(cx, cy);

            float angle = (float) Math.sin(Blaze3D.getTime() * wiggleSpeed) * wiggleAmount;
            matrices.rotate(angle);

            matrices.translate(-cx, -cy);
        }

        super.extractCard(graphics, mouseX, mouseY, delta);
        matrices.popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }

        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && this.isMouseOver(event.x(), event.y())) {
            this.setCardDragging(true);
            this.setDragStart(event.x() - getX(), event.y() - getY());
            return true;
        }

        return false;
    }

    @Override
    protected float getPreviewScaling() {
        return 0.5f;
    }

    @Override
    protected int[] getPreviewBounds() {
        int margin = 5;

        int x1 = getX() + margin;
        int y1 = getY() + margin + this.client.font.lineHeight + 1; // Below the title
        int x2 = x1 + getWidth() / 2;
        int y2 = y1 + (int) (getHeight() / 1.5f);

        return new int[]{x1, y1, x2, y2};
    }
}
