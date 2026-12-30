package dev.imb11.mru.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
//? if >=26 {
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
//?}
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
//? if <26 {
/*import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.item.component.BundleContents;
*///?}
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
//? if <26
//import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class PickerScreen extends Screen {
    private final Screen parent;
    private final @Nullable Component hint;
    private final List<Choice> choices;
    private final Set<String> selected;
    private final boolean multiple;
    private final @Nullable Consumer<String> preview;
    private final Consumer<List<String>> onDone;

    private String search = "";
    private RowList list;
    private Button doneButton;
    private @Nullable Choice hovered;

    public PickerScreen(Screen parent, Component title, @Nullable Component hint, Collection<Choice> choices, Collection<String> selected, boolean multiple, @Nullable Consumer<String> preview, Consumer<List<String>> onDone) {
        super(title);
        this.parent = parent;
        this.hint = hint;
        this.selected = new LinkedHashSet<>(selected);
        this.multiple = multiple;
        this.preview = preview;
        this.onDone = onDone;
        this.choices = new ArrayList<>(choices);
        this.choices.sort((a, b) -> Boolean.compare(this.selected.contains(b.value()), this.selected.contains(a.value())));
    }

    @Override
    protected void init() {
        int columnWidth = Math.min(this.width - 20, 320);
        int left = (this.width - columnWidth) / 2;

        this.addCentered(this.title, 8);
        int top = 22;
        if (this.hint != null) {
            this.addCentered(this.hint.copy().withStyle(ChatFormatting.GRAY), top);
            top += 14;
        }

        EditBox searchBox = new EditBox(this.font, left, top, columnWidth, 18, Component.translatable("gui.recipebook.search_hint"));
        searchBox.setHint(Component.translatable("gui.recipebook.search_hint"));
        searchBox.setMaxLength(128);
        searchBox.setValue(this.search);
        searchBox.setResponder(query -> {
            this.search = query;
            this.fillList();
        });
        this.addRenderableWidget(searchBox);

        this.list = this.addRenderableWidget(new RowList(this.minecraft, left, top + 22, columnWidth, this.height - top - 22 - 28, row -> this.selectSingle(((ChoiceRow) row).choice)));

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).bounds(this.width / 2 - 154, this.height - 24, 150, 20).build());
        this.doneButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            this.onDone.accept(List.copyOf(this.selected));
            this.onClose();
        }).bounds(this.width / 2 + 4, this.height - 24, 150, 20).build());

        this.fillList();
        this.setInitialFocus(searchBox);
    }

    private void addCentered(Component text, int y) {
        int textWidth = this.font.width(text);
        this.addRenderableWidget(new StringWidget((this.width - textWidth) / 2, y, textWidth, this.font.lineHeight, text, this.font));
    }

    private void fillList() {
        String query = this.search.toLowerCase(Locale.ROOT).trim();
        List<ChoiceRow> rows = this.choices.stream()
                .filter(choice -> choice.value().contains(query) || choice.name().getString().toLowerCase(Locale.ROOT).contains(query))
                .map(ChoiceRow::new)
                .toList();
        this.list.setRows(rows);
        if (!this.multiple) {
            rows.stream().filter(row -> this.selected.contains(row.choice.value())).findFirst().ifPresent(this.list::setSelected);
        }
        this.updateDoneButton();
    }

    private void selectSingle(Choice choice) {
        if (!this.multiple) {
            this.selected.clear();
            this.selected.add(choice.value());
            this.updateDoneButton();
        }
    }

    private void toggle(Choice choice) {
        RowList.playClickSound();
        if (!this.selected.remove(choice.value())) {
            this.selected.add(choice.value());
        }
        this.updateDoneButton();
    }

    private void updateDoneButton() {
        this.doneButton.active = this.multiple || !this.selected.isEmpty();
    }

    @Override
    //? if >=26.4 {
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        int mouseX = guiGraphics.mouseX();
        int mouseY = guiGraphics.mouseY();
        this.hovered = null;
        super.extractRenderState(guiGraphics);
    //?} else if >=26 {
    /*public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        this.hovered = null;
        super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
    *///?} else {
    /*public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        this.hovered = null;
        super.render(guiGraphics, mouseX, mouseY, delta);
    *///?}
        if (this.hovered != null && this.hovered.contents() != null && this.list.isMouseOver(mouseX, mouseY)) {
            this.drawContents(guiGraphics, this.hovered.name(), this.hovered.contents().get(), mouseX, mouseY);
        }
    }

    private void drawContents(GuiGraphicsExtractor guiGraphics, Component name, List<ItemStack> contents, int mouseX, int mouseY) {
        //? if >=26 {
        List<ClientTooltipComponent> lines = List.of(ClientTooltipComponent.create(name.getVisualOrderText()), new ItemsTooltip(contents));
        guiGraphics.nextStratum();
        guiGraphics.tooltip(this.font, lines, mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null/*? if >=26.4 {*/, 1/*?}*/);
        //?} else {
        /*guiGraphics.renderTooltip(this.font, List.of(name), Optional.of(new BundleTooltip(new BundleContents(contents))), mouseX, mouseY);
        *///?}
    }

    @Override
    public void onClose() {
        //~ if >=26 'minecraft.setScreen' -> 'minecraft.gui.setScreen'
        this.minecraft.gui.setScreen(this.parent);
    }

    public record Choice(String value, Component name, @Nullable Component note, @Nullable IconRenderer icon, @Nullable Supplier<List<ItemStack>> contents) {
        public Choice(String value, Component name, @Nullable Component note, @Nullable IconRenderer icon) {
            this(value, name, note, icon, null);
        }
    }

    private class ChoiceRow extends RowList.Row {
        private final Choice choice;

        private ChoiceRow(Choice choice) {
            this.choice = choice;
        }

        @Override
        protected void draw(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
            int left = this.x + 2;
            int right = this.x + this.width;
            if (this.inside(mouseX, mouseY, this.x, this.width)) {
                PickerScreen.this.hovered = this.choice;
            }
            if (PickerScreen.this.multiple) {
                this.drawCheckbox(guiGraphics, left, PickerScreen.this.selected.contains(this.choice.value()), this.inside(mouseX, mouseY, this.x, this.width));
                left += CHECKBOX_SIZE + 4;
            }
            if (this.choice.icon() != null) {
                this.choice.icon().draw(guiGraphics, left, this.y + (this.height - 16) / 2);
                left += 20;
            }
            if (PickerScreen.this.preview != null) {
                right -= BUTTON_SIZE;
                this.drawButton(guiGraphics, RowList.PLAY, right, this.inside(mouseX, mouseY, right, BUTTON_SIZE));
                right -= 4;
            }
            if (this.choice.note() != null) {
                int noteWidth = Math.min(this.font.width(this.choice.note()), (right - left) / 2);
                this.drawText(guiGraphics, this.choice.note().copy().withStyle(ChatFormatting.DARK_GRAY), right - noteWidth, noteWidth, -1);
                right -= noteWidth + 6;
            }
            this.drawText(guiGraphics, this.choice.name(), left, right - left, -1);
        }

        @Override
        protected void click(double mouseX, double mouseY) {
            if (PickerScreen.this.preview != null && this.inside(mouseX, mouseY, this.x + this.width - BUTTON_SIZE, BUTTON_SIZE)) {
                PickerScreen.this.preview.accept(this.choice.value());
            } else {
                this.activate();
            }
        }

        @Override
        protected void activate() {
            if (PickerScreen.this.multiple) {
                PickerScreen.this.toggle(this.choice);
            }
        }

        @Override
        public Component getNarration() {
            return this.choice.name();
        }
    }
}
