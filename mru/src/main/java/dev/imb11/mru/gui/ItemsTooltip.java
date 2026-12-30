package dev.imb11.mru.gui;

//? if >=26 {
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.List;

record ItemsTooltip(List<ItemStack> items) implements ClientTooltipComponent {
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/bundle/slot_background");
    private static final int SLOT_SIZE = 24;
    private static final int COLUMNS = 4;
    private static final int MAX_SLOTS = 12;

    private int slots() {
        return Math.min(this.items.size(), MAX_SLOTS);
    }

    @Override
    public int getHeight(Font font) {
        return Mth.positiveCeilDiv(this.slots(), COLUMNS) * SLOT_SIZE;
    }

    @Override
    public int getWidth(Font font) {
        return Math.min(this.slots(), COLUMNS) * SLOT_SIZE;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor guiGraphics) {
        int shown = this.items.size() > MAX_SLOTS ? MAX_SLOTS - 1 : this.items.size();
        for (int slot = 0; slot < this.slots(); slot++) {
            int left = x + slot % COLUMNS * SLOT_SIZE;
            int top = y + slot / COLUMNS * SLOT_SIZE;
            if (slot < shown) {
                guiGraphics.blitSprite(GuiPipeline.TEXTURED, SLOT_SPRITE, left, top, SLOT_SIZE, SLOT_SIZE);
                guiGraphics.fakeItem(this.items.get(slot), left + 4, top + 4);
            } else {
                guiGraphics.centeredText(font, "+" + (this.items.size() - shown), left + SLOT_SIZE / 2, top + 10, -1);
            }
        }
    }
}
//?}
