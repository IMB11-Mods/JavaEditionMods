package dev.imb11.mru.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26 {
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class RowList extends ObjectSelectionList<RowList.Row> {
    public static final String PLAY = "▶";
    public static final String DELETE = "×";

    private final Consumer<Row> onSelect;

    public RowList(Minecraft minecraft, int x, int y, int width, int height, Consumer<Row> onSelect) {
        super(minecraft, width, height, y, 22);
        this.onSelect = onSelect;
        this.setX(x);
    }

    public void setRows(Collection<? extends Row> rows) {
        this.clearEntries();
        rows.forEach(this::addEntry);
        this.setScrollAmount(0);
    }

    public void showRow(Row row) {
        this.centerScrollOn(row);
    }

    @Override
    public int getRowWidth() {
        return this.width - 16;
    }

    @Override
    public int getRowLeft() {
        return this.getX() + 4;
    }

    //? if >=26 {
    @Override
    protected int scrollBarX() {
        return this.getRight() - 7;
    }

    @Override
    protected void extractSelection(GuiGraphicsExtractor guiGraphics, Row row, int outlineColor) {
        if (row.selectable()) {
            super.extractSelection(guiGraphics, row, outlineColor);
        }
    }
    //?} else {
    /*@Override
    protected int getScrollbarPosition() {
        return this.getRight() - 7;
    }
    *///?}

    @Override
    public void setSelected(@Nullable Row row) {
        Row previous = this.getSelected();
        super.setSelected(row);
        if (row != null && row != previous) {
            this.onSelect.accept(row);
        }
    }

    @Override
    protected @Nullable Row nextEntry(ScreenDirection direction, Predicate<Row> filter, @Nullable Row from) {
        return super.nextEntry(direction, row -> row.selectable() && filter.test(row), from);
    }

    public abstract static class Row extends ObjectSelectionList.Entry<Row> {
        protected static final int BUTTON_SIZE = 14;
        protected static final int CHECKBOX_SIZE = 17;

        protected final Font font = Minecraft.getInstance().font;
        protected int x;
        protected int y;
        protected int width;
        protected int height;

        protected abstract void draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY);

        protected abstract void click(double mouseX, double mouseY);

        protected void activate() {
        }

        public boolean selectable() {
            return true;
        }

        protected boolean inside(double mouseX, double mouseY, int left, int size) {
            return mouseX >= left && mouseX < left + size && mouseY >= this.y && mouseY < this.y + this.height;
        }

        protected void drawText(GuiGraphicsExtractor guiGraphics, Component text, int left, int maxWidth, int color) {
            if (maxWidth <= 0) {
                return;
            }
            int textY = this.y + (this.height - this.font.lineHeight) / 2 + 1;
            if (this.font.width(text) > maxWidth) {
                String cut = this.font.plainSubstrByWidth(text.getString(), maxWidth - this.font.width("..."));
                guiGraphics.text(this.font, Component.literal(cut + "...").withStyle(text.getStyle()), left, textY, color);
            } else {
                guiGraphics.text(this.font, text, left, textY, color);
            }
        }

        protected void drawCheckbox(GuiGraphicsExtractor guiGraphics, int left, boolean selected, boolean highlighted) {
            String sprite = selected ? "widget/checkbox_selected" : "widget/checkbox";
            drawSprite(guiGraphics, sprite, highlighted, left, this.y + (this.height - CHECKBOX_SIZE) / 2, CHECKBOX_SIZE, CHECKBOX_SIZE);
        }

        protected void drawLock(GuiGraphicsExtractor guiGraphics, int left) {
            drawSprite(guiGraphics, "container/cartography_table/locked", false, left + (CHECKBOX_SIZE - 10) / 2, this.y + (this.height - 14) / 2, 10, 14);
        }

        protected void drawTooltip(GuiGraphicsExtractor guiGraphics, Component text, int mouseX, int mouseY) {
            Minecraft minecraft = Minecraft.getInstance();
            //? if >=26 {
            guiGraphics.setTooltipForNextFrame(this.font, Tooltip.splitTooltip(minecraft, text), mouseX, mouseY);
            //?} else {
            /*minecraft.screen.setTooltipForNextRenderPass(Tooltip.splitTooltip(minecraft, text));
            *///?}
        }

        protected void drawButton(GuiGraphicsExtractor guiGraphics, String label, int left, boolean highlighted) {
            int top = this.y + (this.height - BUTTON_SIZE) / 2;
            drawSprite(guiGraphics, "widget/button", highlighted, left, top, BUTTON_SIZE, BUTTON_SIZE);
            guiGraphics.text(this.font, label, left + (BUTTON_SIZE - this.font.width(label)) / 2 + 1, top + 3, -1);
        }

        @Override
        //? if >=26.4 {
        public void extractContent(GuiGraphicsExtractor guiGraphics, boolean hovered) {
            this.place(this.getContentX(), this.getContentY(), this.getContentWidth(), this.getContentHeight());
            this.draw(guiGraphics, guiGraphics.mouseX(), guiGraphics.mouseY());
        }
        //?} else if >=26 {
        /*public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean hovered, float delta) {
            this.place(this.getContentX(), this.getContentY(), this.getContentWidth(), this.getContentHeight());
            this.draw(guiGraphics, mouseX, mouseY);
        }
        *///?} else {
        /*public void render(GuiGraphicsExtractor guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            this.place(left, top, width - 4, height);
            this.draw(guiGraphics, mouseX, mouseY);
        }
        *///?}

        private void place(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        @Override
        //? if >=26 {
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
                return false;
            }
            this.click(event.x(), event.y());
        //?} else {
        /*public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) {
                return false;
            }
            this.click(mouseX, mouseY);
        *///?}
            return this.selectable();
        }

        @Override
        //? if >=26 {
        public boolean keyPressed(KeyEvent event) {
            if (event.isSelection()) {
        //?} else {
        /*public boolean keyPressed(int key, int scanCode, int modifiers) {
            if (net.minecraft.client.gui.navigation.CommonInputs.selected(key)) {
        *///?}
                this.activate();
                return true;
            }
            return false;
        }
    }

    public static void playClickSound() {
        //~ if >=26.4 'UI_BUTTON_CLICK, 1.0F' -> 'UI_BUTTON_CLICK'
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
    }

    private static void drawSprite(GuiGraphicsExtractor guiGraphics, String sprite, boolean highlighted, int x, int y, int width, int height) {
        guiGraphics.blitSprite(
                //? if >=26
                GuiPipeline.TEXTURED,
                Identifier.withDefaultNamespace(highlighted ? sprite + "_highlighted" : sprite), x, y, width, height);
    }
}
