package dev.imb11.mru.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

public class HeaderRow extends RowList.Row {
    private final Component name;
    private final @Nullable Supplier<Component> action;
    private final Runnable onAction;

    public HeaderRow(Component name, @Nullable Supplier<Component> action, Runnable onAction) {
        this.name = name;
        this.action = action;
        this.onAction = onAction;
    }

    @Override
    protected void draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        int actionWidth = this.action == null ? 0 : this.font.width(this.action.get());
        this.drawText(guiGraphics, this.name.copy().withStyle(ChatFormatting.YELLOW), this.x + 2, this.width - actionWidth - 8, -1);
        if (this.action != null) {
            int left = this.x + this.width - actionWidth;
            boolean hovered = this.inside(mouseX, mouseY, left, actionWidth);
            Component text = this.action.get().copy().withStyle(hovered ? ChatFormatting.WHITE : ChatFormatting.GRAY, ChatFormatting.UNDERLINE);
            this.drawText(guiGraphics, text, left, actionWidth, -1);
        }
    }

    @Override
    protected void click(double mouseX, double mouseY) {
        if (this.action != null) {
            int actionWidth = this.font.width(this.action.get());
            if (this.inside(mouseX, mouseY, this.x + this.width - actionWidth, actionWidth)) {
                RowList.playClickSound();
                this.onAction.run();
            }
        }
    }

    @Override
    public boolean selectable() {
        return false;
    }

    @Override
    public Component getNarration() {
        return this.name;
    }
}
