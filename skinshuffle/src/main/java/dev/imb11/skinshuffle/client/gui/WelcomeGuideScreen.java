package dev.imb11.skinshuffle.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractTextAreaWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;

//? if >=26.3
/*import java.net.URI;*/
import java.util.ArrayList;
import java.util.List;

public class WelcomeGuideScreen extends Screen {
    private final Screen parent;

    public WelcomeGuideScreen(Screen parent) {
        super(Component.translatable("skinshuffle.welcome.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        this.addRenderableWidget(new ScrollableTextContainer(
                this.font,
                0, 20,
                this.width - AbstractScrollArea.SCROLLBAR_WIDTH,
                this.height - 60
        ));

        this.addRenderableWidget(Button.builder(
                CommonComponents.GUI_CONTINUE,
                button -> this.minecraft.gui.setScreen(parent)
        ).bounds(this.width / 2 - 128 - 5, this.height - 23, 128, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("skinshuffle.welcome.more_info"),
                button -> this.minecraft.gui.setScreen(
                        new ConfirmLinkScreen(
                                ignored -> onClose(),
                                //? if >=26.3 {
                                /*URI.create("https://youtu.be/CNMASU7GQBs"),
                                *///?} else {
                                "https://youtu.be/CNMASU7GQBs",
                                //?}
                                true
                        )
                )
        ).bounds(this.width / 2 + 5, this.height - 23, 128, 20).build());
    }

    //? if >=26.4 {
    /*@Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
    *///?} else {
    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    //?}

        graphics.text(
                this.minecraft.font,
                this.title,
                this.width / 2 - this.minecraft.font.width(this.title) / 2,
                10,
                0xFFFFFFFF
        );
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }

    private static class ScrollableTextContainer extends AbstractTextAreaWidget {
        private static final Component[] LINES = {
                Component.translatable("screen.skinshuffle.thankyou"),
                Component.translatable("screen.skinshuffle.read_info"),
                Component.translatable("screen.skinshuffle.blank"),
                Component.translatable("screen.skinshuffle.carousel_heading"),
                Component.translatable("screen.skinshuffle.carousel_desc1"),
                Component.translatable("screen.skinshuffle.carousel_desc2"),
                Component.translatable("screen.skinshuffle.carousel_desc3"),
                Component.translatable("screen.skinshuffle.carousel_desc4"),
                Component.translatable("screen.skinshuffle.blank"),
                Component.translatable("screen.skinshuffle.preset_edit_heading"),
                Component.translatable("screen.skinshuffle.preset_edit_desc1"),
                Component.translatable("screen.skinshuffle.preset_edit_desc2"),
                Component.translatable("screen.skinshuffle.blank"),
                Component.translatable("screen.skinshuffle.config_heading"),
                Component.translatable("screen.skinshuffle.config_desc"),
                Component.translatable("screen.skinshuffle.blank"),
                Component.translatable("screen.skinshuffle.hotswapping_heading"),
                Component.translatable("screen.skinshuffle.hotswapping_desc1"),
                Component.translatable("screen.skinshuffle.hotswapping_desc2")
        };
        private final Font font;
        private final int lineHeight;
        private final List<FormattedCharSequence> wrappedLines = new ArrayList<>();

        public ScrollableTextContainer(Font font, int x, int y, int width, int height) {
            super(x, y, width, height, CommonComponents.EMPTY, AbstractScrollArea.defaultSettings(10), false, false);
            this.font = font;
            this.lineHeight = font.lineHeight + 5;
            for (Component line : LINES) {
                if (line.getString().isEmpty()) {
                    this.wrappedLines.add(FormattedCharSequence.EMPTY);
                } else {
                    this.wrappedLines.addAll(font.split(line, width - 14));
                }
            }
        }

        @Override
        protected int innerPadding() {
            return 5;
        }

        @Override
        protected int getInnerHeight() {
            return this.wrappedLines.size() * this.lineHeight;
        }

        //? if >=26.4 {
        /*@Override
        protected void extractContents(GuiGraphicsExtractor graphics) {
        *///?} else {
        @Override
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        //?}
            int currentY = this.getInnerTop();
            for (FormattedCharSequence line : this.wrappedLines) {
                graphics.text(this.font, line, this.getX() + 10, currentY, 0xFFFFFFFF);
                currentY += this.lineHeight;
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }
    }
}
