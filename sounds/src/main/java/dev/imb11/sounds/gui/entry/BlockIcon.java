package dev.imb11.sounds.gui.entry;

import dev.imb11.mru.gui.IconRenderer;
import dev.imb11.sounds.gui.preview.PreviewUtils;
//? if >=26
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public record BlockIcon(Supplier<BlockState> state) implements IconRenderer {
    @Override
    public void draw(GuiGraphicsExtractor graphics, int x, int y) {
        BlockState state = this.state.get();
        Item item = state.getBlock().asItem();
        if (item != Items.AIR) {
            //~ if >=26 '.renderFakeItem(' -> '.fakeItem('
            graphics.fakeItem(PreviewUtils.stack(item), x, y);
            return;
        }

        TextureAtlasSprite sprite = PreviewUtils.particleSprite(state);
        int color = PreviewUtils.blockTint(state);
        //? if >=26 {
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, 16, 16, color);
        //?} else {
        /*graphics.blit(x, y, 0, 16, 16, sprite, (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, 1);
        *///?}
    }
}
