package dev.imb11.mru.yacl.entry;

import dev.imb11.mru.gui.RowList;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

class EntryRow extends RowList.Row {
    final Entry entry;
    private final YACLScreen screen;

    EntryRow(Entry entry, YACLScreen screen) {
        this.entry = entry;
        this.screen = screen;
    }

    @Override
    protected void draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        Option<Boolean> toggle = this.entry.toggle();
        boolean enabled = toggle == null || toggle.available() && toggle.pendingValue();
        int left = this.x + 2;
        int right = this.x + this.width;

        Component lock = this.entry.lock();
        if (lock != null) {
            this.drawLock(guiGraphics, left);
            if (this.inside(mouseX, mouseY, left, CHECKBOX_SIZE)) {
                this.drawTooltip(guiGraphics, lock, mouseX, mouseY);
            }
        } else if (toggle != null) {
            this.drawCheckbox(guiGraphics, left, toggle.pendingValue(), toggle.available() && this.inside(mouseX, mouseY, left, CHECKBOX_SIZE));
        } else if (this.entry.action() != null) {
            this.drawText(guiGraphics, Component.literal("+"), left + (CHECKBOX_SIZE - this.font.width("+")) / 2, CHECKBOX_SIZE, -1);
        }
        left += CHECKBOX_SIZE + 4;

        if (this.entry.icon() != null) {
            this.entry.icon().draw(guiGraphics, left, this.y + (this.height - 16) / 2);
            left += 20;
        }

        if (this.entry.onDelete() != null) {
            right -= BUTTON_SIZE;
            this.drawButton(guiGraphics, RowList.DELETE, right, this.inside(mouseX, mouseY, right, BUTTON_SIZE));
            right -= 4;
        }

        if (this.entry.preview() != null) {
            right -= BUTTON_SIZE;
            this.drawButton(guiGraphics, RowList.PLAY, right, this.inside(mouseX, mouseY, right, BUTTON_SIZE));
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
        int deleteLeft = this.x + this.width - BUTTON_SIZE;
        int previewLeft = this.entry.onDelete() == null ? deleteLeft : deleteLeft - BUTTON_SIZE - 4;
        if (this.entry.action() != null || this.entry.toggle() != null && this.inside(mouseX, mouseY, this.x + 2, CHECKBOX_SIZE)) {
            this.activate();
        } else if (this.entry.onDelete() != null && this.inside(mouseX, mouseY, deleteLeft, BUTTON_SIZE)) {
            RowList.playClickSound();
            this.entry.onDelete().accept(this.screen);
        } else if (this.entry.preview() != null && this.inside(mouseX, mouseY, previewLeft, BUTTON_SIZE)) {
            this.entry.preview().run();
        }
    }

    @Override
    protected void activate() {
        Option<Boolean> toggle = this.entry.toggle();
        if (this.entry.action() != null) {
            RowList.playClickSound();
            this.entry.action().accept(this.screen);
        } else if (this.entry.canToggle()) {
            RowList.playClickSound();
            toggle.requestSet(!toggle.pendingValue());
        }
    }

    @Override
    public Component getNarration() {
        return this.entry.name();
    }
}
