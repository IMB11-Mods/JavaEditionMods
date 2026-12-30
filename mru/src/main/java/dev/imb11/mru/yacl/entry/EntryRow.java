package dev.imb11.mru.yacl.entry;

import dev.imb11.mru.gui.RowList;
import dev.isxander.yacl3.api.Option;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

class EntryRow extends RowList.Row {
    final Entry entry;

    EntryRow(Entry entry) {
        this.entry = entry;
    }

    @Override
    protected void draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        Option<Boolean> toggle = this.entry.toggle();
        boolean enabled = toggle == null || toggle.available() && toggle.pendingValue();
        int left = this.x + 2;
        int right = this.x + this.width;

        if (toggle != null) {
            this.drawCheckbox(guiGraphics, left, toggle.pendingValue(), toggle.available() && this.inside(mouseX, mouseY, left, CHECKBOX_SIZE));
        }
        left += CHECKBOX_SIZE + 4;

        if (this.entry.icon() != null) {
            this.entry.icon().draw(guiGraphics, left, this.y + (this.height - 16) / 2);
            left += 20;
        }

        if (this.entry.preview() != null) {
            right -= BUTTON_SIZE;
            this.drawPlayButton(guiGraphics, right, this.inside(mouseX, mouseY, right, BUTTON_SIZE));
            right -= 4;
        }

        Component note = this.entry.note().get();
        int noteWidth = this.font.width(note);
        int nameWidth = this.font.width(this.entry.name());
        if (noteWidth > 0 && nameWidth + noteWidth + 6 <= right - left) {
            this.drawText(guiGraphics, note.copy().withStyle(ChatFormatting.DARK_GRAY), right - noteWidth, noteWidth, -1);
            right -= noteWidth + 6;
        }

        Component name = this.entry.changed() ? this.entry.name().copy().withStyle(ChatFormatting.ITALIC) : this.entry.name();
        this.drawText(guiGraphics, name, left, right - left, enabled ? 0xFFFFFFFF : 0xFFA0A0A0);
    }

    @Override
    protected void click(double mouseX, double mouseY) {
        if (this.entry.toggle() != null && this.inside(mouseX, mouseY, this.x + 2, CHECKBOX_SIZE)) {
            this.activate();
        } else if (this.entry.preview() != null && this.inside(mouseX, mouseY, this.x + this.width - BUTTON_SIZE, BUTTON_SIZE)) {
            this.entry.preview().run();
        }
    }

    @Override
    protected void activate() {
        Option<Boolean> toggle = this.entry.toggle();
        if (toggle != null && toggle.available()) {
            RowList.playClickSound();
            toggle.requestSet(!toggle.pendingValue());
        }
    }

    @Override
    public Component getNarration() {
        return this.entry.name();
    }
}
