package dev.imb11.sounds.gui.entry;

import dev.imb11.mru.gui.IconRenderer;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public record ItemIcon(Supplier<Item> item) implements IconRenderer {
    @Override
    public void draw(GuiGraphicsExtractor graphics, int x, int y) {
        //~ if >=26 '.renderFakeItem(' -> '.fakeItem('
        graphics.fakeItem(PreviewUtils.stack(this.item.get()), x, y);
    }
}
