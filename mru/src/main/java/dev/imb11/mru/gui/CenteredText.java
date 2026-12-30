package dev.imb11.mru.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.network.chat.Component;

public class CenteredText extends StringWidget {
    public CenteredText(Font font, Component text, int screenWidth, int y) {
        super((screenWidth - font.width(text)) / 2, y, font.width(text), font.lineHeight, text, font);
    }
}
