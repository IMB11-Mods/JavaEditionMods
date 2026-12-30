package dev.imb11.mru.yacl;

import dev.isxander.yacl3.gui.image.ImageRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
//? if >=26 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.IntConsumer;

public class ChoiceScreen extends Screen {
    private static final int GAP = 8;

    private final Component message;
    private final Component footer;
    private final List<Choice> choices;
    private final IntConsumer onDone;
    private final @Nullable Runnable onCancel;
    private int selected;

    public ChoiceScreen(Component title, Component message, Component footer, List<Choice> choices, int selected, IntConsumer onDone, @Nullable Runnable onCancel) {
        super(title);
        this.message = message;
        this.footer = footer;
        this.choices = choices;
        this.selected = selected;
        this.onDone = onDone;
        this.onCancel = onCancel;
    }

    @Override
    protected void init() {
        this.addCentered(this.title, 12);
        this.addCentered(this.message.copy().withStyle(ChatFormatting.GRAY), 26);

        int cardWidth = Math.min((this.width - 20 - GAP * (this.choices.size() - 1)) / this.choices.size(), 200);
        int cardHeight = 0;
        for (Choice choice : this.choices) {
            cardHeight = Math.max(cardHeight, Card.PADDING * 2 + imageHeight(cardWidth) + 6 + 14 + this.font.split(choice.text(), cardWidth - Card.PADDING * 2).size() * this.font.lineHeight);
        }
        int left = (this.width - cardWidth * this.choices.size() - GAP * (this.choices.size() - 1)) / 2;
        int top = Math.max(42, (this.height - cardHeight) / 2);

        for (int i = 0; i < this.choices.size(); i++) {
            this.addRenderableWidget(new Card(left + i * (cardWidth + GAP), top, cardWidth, cardHeight, this.choices.get(i), i));
        }

        this.addCentered(this.footer.copy().withStyle(ChatFormatting.GRAY), this.height - 44);
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onDone.accept(this.selected))
                .bounds(this.width / 2 - 100, this.height - 28, 200, 20)
                .build());
    }

    private static int imageHeight(int cardWidth) {
        return Math.clamp((cardWidth - Card.PADDING * 2) * 3 / 8, 48, 110);
    }

    private void addCentered(Component text, int y) {
        int textWidth = this.font.width(text);
        this.addRenderableWidget(new StringWidget((this.width - textWidth) / 2, y, textWidth, this.font.lineHeight, text, this.font));
    }

    @Override
    public void tick() {
        this.choices.forEach(choice -> choice.image().tick());
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return this.onCancel != null;
    }

    @Override
    public void onClose() {
        if (this.onCancel != null) {
            this.onCancel.run();
        }
    }

    public record Choice(Component name, Component text, ImageRenderer image) {
    }

    private class Card extends AbstractWidget {
        private static final int PADDING = 6;

        private final Choice choice;
        private final int index;
        private final List<FormattedCharSequence> text;

        private Card(int x, int y, int width, int height, Choice choice, int index) {
            super(x, y, width, height, choice.name());
            this.choice = choice;
            this.index = index;
            this.text = ChoiceScreen.this.font.split(choice.text(), width - PADDING * 2);
        }

        @Override
        //? if >=26.4 {
        protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics) {
            float delta = guiGraphics.partialTicks();
        //?} else if >=26 {
        /*protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        *///?} else {
        /*protected void renderWidget(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        *///?}
            boolean active = ChoiceScreen.this.selected == this.index;
            guiGraphics.fill(this.getX(), this.getY(), this.getRight(), this.getBottom(), 0x80000000);
            int border = active ? 0xFFFFFFFF : this.isHovered() || this.isFocused() ? 0xFFA0A0A0 : 0xFF404040;
            //~ if >=26 '.renderOutline' -> '.outline'
            guiGraphics.outline(this.getX(), this.getY(), this.getWidth(), this.getHeight(), border);

            int left = this.getX() + PADDING;
            int y = this.getY() + PADDING;
            y += this.choice.image().render(guiGraphics, left, y, this.getWidth() - PADDING * 2, delta) + 6;
            guiGraphics.text(ChoiceScreen.this.font, this.choice.name(), left, y, -1);
            y += 14;
            for (FormattedCharSequence line : this.text) {
                guiGraphics.text(ChoiceScreen.this.font, line, left, y, 0xFFA0A0A0);
                y += ChoiceScreen.this.font.lineHeight;
            }
        }

        @Override
        //~ if >=26 'double mouseX, double mouseY' -> 'MouseButtonEvent event, boolean doubleClick'
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            //~ if >=26 'mouseX, mouseY' -> 'event.x(), event.y()'
            if (!(this.choice.image() instanceof ClickableImage image && image.mouseClicked(event.x(), event.y()))) {
                ChoiceScreen.this.selected = this.index;
            }
        }

        @Override
        //? if >=26 {
        public boolean keyPressed(KeyEvent event) {
            if (event.isSelection()) {
        //?} else {
        /*public boolean keyPressed(int key, int scanCode, int modifiers) {
            if (net.minecraft.client.gui.navigation.CommonInputs.selected(key)) {
        *///?}
                ChoiceScreen.this.selected = this.index;
                return true;
            }
            return false;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            this.defaultButtonNarrationText(output);
        }
    }
}
