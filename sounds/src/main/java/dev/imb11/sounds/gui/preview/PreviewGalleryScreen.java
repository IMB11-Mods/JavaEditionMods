package dev.imb11.sounds.gui.preview;

import dev.imb11.sounds.dynamic.DynamicSoundHelper.BlockSoundType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
//? if >=26
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class PreviewGalleryScreen extends Screen {
    private static final int COLUMNS = 3;
    private static final int GAP = 6;

    private final @Nullable Screen parent;
    private final List<NamedPreview> previews = new ArrayList<>();
    private int first;
    private boolean enlarged;

    public PreviewGalleryScreen(@Nullable Screen parent) {
        super(Component.literal("Preview gallery"));
        this.parent = parent;
        this.block(BlockSoundType.BREAK, Blocks.STONE_BRICKS);
        this.block(BlockSoundType.STEP, Blocks.SPRUCE_PLANKS);
        this.block(BlockSoundType.PLACE, Blocks.COBBLESTONE);
        this.block(BlockSoundType.HIT, Blocks.IRON_BLOCK);
        this.block(BlockSoundType.FALL, Blocks.HAY_BLOCK);
        this.block(BlockSoundType.PLACE, Blocks.OAK_DOOR);
        this.block(BlockSoundType.BREAK, Blocks.CHEST);
        Previews.ids().forEach(id -> this.add(name(id), Previews.get(id)));
    }

    private void block(BlockSoundType type, Block block) {
        String action = Component.translatable("sounds.config.blocks." + type.name().toLowerCase()).getString();
        this.add(action + ": " + block.getName().getString(), Previews.block(block.defaultBlockState(), type));
    }

    private void add(String name, Preview preview) {
        this.previews.add(new NamedPreview("#" + (this.previews.size() + 1) + " " + name, preview));
    }

    private static String name(String id) {
        for (String key : List.of("sounds.config." + id + ".option", "sounds.config.option." + id)) {
            if (Language.getInstance().has(key)) {
                return Language.getInstance().getOrDefault(key);
            }
        }
        return id.replace("profile", "Profile: ");
    }

    private int perPage() {
        return this.enlarged ? 1 : COLUMNS * Math.max((this.height - 40) / (this.cellHeight() + GAP), 1);
    }

    private int cellWidth() {
        return this.enlarged ? Math.min(this.width - 40, 293) : Math.min((this.width - 20 - GAP * (COLUMNS - 1)) / COLUMNS, 293);
    }

    private int cellHeight() {
        return 12 + Preview.height(this.cellWidth());
    }

    @Override
    protected void init() {
        int perPage = this.perPage();
        this.first -= this.first % perPage;
        int columns = this.enlarged ? 1 : COLUMNS;
        int cellWidth = this.cellWidth();
        int left = (this.width - columns * cellWidth - (columns - 1) * GAP) / 2;
        for (int i = 0; i < perPage && this.first + i < this.previews.size(); i++) {
            int x = left + i % columns * (cellWidth + GAP);
            int y = 6 + i / columns * (this.cellHeight() + GAP);
            this.addRenderableWidget(new Cell(x, y, cellWidth, this.cellHeight(), this.first + i));
        }

        int buttonY = this.height - 26;
        int last = (this.previews.size() - 1) / perPage;
        int page = this.first / perPage;
        this.addRenderableWidget(Button.builder(Component.literal("<"), button -> this.turn(-perPage)).bounds(this.width / 2 - 130, buttonY, 20, 20).build()).active = page > 0;
        this.addRenderableWidget(Button.builder(Component.literal((page + 1) + " / " + (last + 1)), button -> {}).bounds(this.width / 2 - 106, buttonY, 60, 20).build()).active = false;
        this.addRenderableWidget(Button.builder(Component.literal(">"), button -> this.turn(perPage)).bounds(this.width / 2 - 42, buttonY, 20, 20).build()).active = page < last;
        this.addRenderableWidget(Button.builder(this.enlarged ? CommonComponents.GUI_BACK : CommonComponents.GUI_DONE, button -> this.onClose()).bounds(this.width / 2 - 10, buttonY, 140, 20).build());
    }

    private void turn(int amount) {
        boolean muted = this.previews.get(this.first).preview().isMuted();
        this.first = Math.clamp(this.first + amount, 0, this.previews.size() - 1);
        if (this.enlarged && !muted) {
            this.previews.get(this.first).preview().setMuted(false);
        }
        this.rebuildWidgets();
    }

    @Override
    public void onClose() {
        if (this.enlarged) {
            this.enlarged = false;
            this.rebuildWidgets();
        } else {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private record NamedPreview(String name, Preview preview) {
    }

    private class Cell extends AbstractWidget {
        private final int index;

        private Cell(int x, int y, int width, int height, int index) {
            super(x, y, width, height, Component.literal(PreviewGalleryScreen.this.previews.get(index).name()));
            this.index = index;
        }

        @Override
        //? if >=26.4 {
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            float delta = graphics.partialTicks();
        //?} else if >=26 {
        /*protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        *///?} else {
        /*protected void renderWidget(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        *///?}
            graphics.text(PreviewGalleryScreen.this.font, PreviewGalleryScreen.this.font.plainSubstrByWidth(this.getMessage().getString(), this.getWidth()), this.getX(), this.getY(), this.isHovered() ? 0xFFFFFFA0 : -1);
            PreviewGalleryScreen.this.previews.get(this.index).preview().render(graphics, this.getX(), this.getY() + 12, this.getWidth(), delta);
        }

        @Override
        //~ if >=26 'double mouseX, double mouseY' -> 'MouseButtonEvent event, boolean doubleClick'
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            PreviewGalleryScreen screen = PreviewGalleryScreen.this;
            //~ if >=26 'mouseX, mouseY' -> 'event.x(), event.y()'
            if (screen.previews.get(this.index).preview().mouseClicked(event.x(), event.y())) {
                return;
            }
            screen.previews.get(this.index).preview().restart();
            if (!screen.enlarged) {
                screen.enlarged = true;
                screen.first = this.index;
                screen.rebuildWidgets();
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            this.defaultButtonNarrationText(output);
        }
    }
}
