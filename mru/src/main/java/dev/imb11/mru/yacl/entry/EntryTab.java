package dev.imb11.mru.yacl.entry;

import com.google.common.collect.ImmutableList;
import dev.imb11.mru.gui.HeaderRow;
import dev.imb11.mru.gui.RowList;
import dev.imb11.mru.yacl.ClickableImage;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.gui.DescriptionWithName;
import dev.isxander.yacl3.gui.OptionDescriptionWidget;
import dev.isxander.yacl3.gui.OptionListWidget;
import dev.isxander.yacl3.gui.WidgetAndType;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.YACLSelectionList;
import dev.isxander.yacl3.gui.image.ImageRenderer;
import dev.isxander.yacl3.gui.tab.TabExt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

class EntryTab implements TabExt {
    private static final int PADDING = 4;

    private final YACLScreen screen;
    private final EntryCategory category;
    private final Minecraft minecraft = Minecraft.getInstance();

    private final EditBox searchBox;
    private final RowList entryList;
    private final OptionDescriptionWidget descriptionWidget;
    private final WidgetAndType<OptionListWidget> optionList;
    private final int imageWidth;
    private final @Nullable Button footerButton;
    private final Button undoButton;
    private final Button cancelButton;
    private final Button saveButton;

    private @Nullable Component shownName;
    private @Nullable ImageRenderer shownImage;
    private boolean pendingChanges;
    private int saveMessageTime;

    EntryTab(YACLScreen screen, EntryCategory category, ScreenRectangle area) {
        this.screen = screen;
        this.category = category;

        int listWidth = Math.clamp(area.width() * 2 / 5, 150, 260);
        int paneLeft = area.left() + listWidth + PADDING;
        int paneWidth = area.right() - paneLeft - PADDING;
        int top = area.top() + 1;
        int bottom = area.bottom() - 28;
        int textHeight = this.minecraft.font.lineHeight * 4 + 10;
        int descriptionHeight = Math.min(Math.clamp(paneWidth * 3 / 8, 48, 110) + textHeight, (bottom - top) * 3 / 5);
        this.imageWidth = Math.min(paneWidth - PADDING * 2, Math.max(descriptionHeight - textHeight, 48) * 8 / 3);

        this.searchBox = new EditBox(this.minecraft.font, area.left() + PADDING, top + PADDING, listWidth - PADDING * 2, 18, Component.translatable("gui.recipebook.search_hint"));
        this.searchBox.setHint(Component.translatable("gui.recipebook.search_hint"));
        this.searchBox.setValue(category.search);
        this.searchBox.setResponder(this::search);

        int listTop = top + 18 + PADDING * 2;
        this.entryList = new RowList(this.minecraft, area.left(), listTop, listWidth, bottom - listTop, row -> this.select(((EntryRow) row).entry));

        ScreenRectangle descriptionArea = new ScreenRectangle(paneLeft + PADDING, top + PADDING, paneWidth - PADDING * 2, descriptionHeight);
        this.descriptionWidget = new OptionDescriptionWidget(() -> descriptionArea, null) {
            @Override
            protected boolean onMouseClicked(double mouseX, double mouseY) {
                return this.isMouseOver(mouseX, mouseY) && EntryTab.this.shownImage instanceof ClickableImage image && image.mouseClicked(mouseX, mouseY);
            }

            @Override
            public void setFocused(boolean focused) {
            }
        };

        int optionsTop = descriptionArea.bottom() + PADDING;
        OptionListWidget options = new OptionListWidget(screen, new SelectedCategory(), this.minecraft, paneLeft, optionsTop, paneWidth, bottom - optionsTop, this::describeOption);
        options.setX(paneLeft);
        options.setY(optionsTop);
        options.refreshOptions();
        this.optionList = YACLSelectionList.asWidget(options);
        for (OptionGroup group : category.groups()) {
            if (group instanceof ListOption<?> listOption && !category.selected.groups().contains(group)) {
                listOption.addRefreshListener(() -> {
                    if (this.category.selected.groups().contains(listOption)) {
                        options.refreshOptions();
                    }
                });
            }
        }

        int buttonY = bottom + PADDING;
        EntryCategory.FooterButton footer = category.footerButton();
        this.footerButton = footer == null ? null : Button.builder(footer.name().get(), button -> footer.onPress().accept(screen))
                .bounds(area.left() + PADDING, buttonY, listWidth - PADDING * 2, 20)
                .build();

        int buttonWidth = Math.min((paneWidth - PADDING * 2) / 3, 120);
        int saveLeft = area.right() - PADDING - buttonWidth;
        this.saveButton = Button.builder(CommonComponents.GUI_DONE, button -> screen.finishOrSave()).bounds(saveLeft, buttonY, buttonWidth, 20).build();
        this.cancelButton = Button.builder(CommonComponents.GUI_CANCEL, button -> screen.cancelOrReset()).bounds(saveLeft - buttonWidth - PADDING, buttonY, buttonWidth, 20).build();
        this.undoButton = Button.builder(Component.translatable("yacl.gui.undo"), button -> screen.undo()).bounds(saveLeft - (buttonWidth + PADDING) * 2, buttonY, buttonWidth, 20)
                .tooltip(Tooltip.create(Component.translatable("yacl.gui.undo.tooltip")))
                .build();

        this.updateButtons();
        this.describe(category.selected.name(), category.selected.description());
        this.fillList();
    }

    private void search(String query) {
        this.category.search = query;
        this.fillList();
    }

    private void fillList() {
        String query = this.category.search.toLowerCase(Locale.ROOT).trim();
        List<RowList.Row> rows = new ArrayList<>();
        EntryRow selected = null;
        for (EntrySection section : this.category.sections()) {
            List<Entry> entries = section.name().getString().toLowerCase(Locale.ROOT).contains(query)
                    ? section.entries()
                    : section.entries().stream().filter(entry -> entry.name().getString().toLowerCase(Locale.ROOT).contains(query)).toList();
            if (entries.isEmpty()) {
                continue;
            }
            rows.add(section.toggleAll()
                    ? new HeaderRow(section.name(), () -> Component.translatable(allEnabled(entries) ? "mru.config.disable_all" : "mru.config.enable_all"), () -> toggleAll(entries))
                    : new HeaderRow(section.name(), null, () -> {}));
            for (Entry entry : entries) {
                EntryRow row = new EntryRow(entry, this.screen);
                rows.add(row);
                if (entry == this.category.selected) {
                    selected = row;
                }
            }
        }
        this.entryList.setRows(rows);
        if (selected != null) {
            this.entryList.setSelected(selected);
            this.entryList.showRow(selected);
        }
    }

    private static boolean allEnabled(List<Entry> entries) {
        return entries.stream().map(Entry::toggle).allMatch(toggle -> toggle == null || toggle.pendingValue());
    }

    private static void toggleAll(List<Entry> entries) {
        boolean enable = !allEnabled(entries);
        for (Entry entry : entries) {
            if (entry.toggle() != null && entry.toggle().available()) {
                entry.toggle().requestSet(enable);
            }
        }
    }

    private void select(Entry entry) {
        if (entry != this.category.selected) {
            this.category.selected = entry;
            this.optionList.getType().refreshOptions();
            this.describe(entry.name(), entry.description());
        }
    }

    private void describeOption(DescriptionWithName hovered) {
        Entry entry = this.category.selected;
        OptionDescription description = hovered.description();
        boolean hasText = !description.text().getString().isEmpty();
        boolean hasImage = description.image().getNow(Optional.empty()).isPresent();
        if (!hasText && !hasImage) {
            this.describe(entry.name(), entry.description());
        } else {
            this.describe(hovered.name(), new Description(
                    hasText ? description.text() : entry.description().text(),
                    hasImage ? description.image() : entry.description().image()
            ));
        }
    }

    private void describe(Component name, OptionDescription description) {
        if (!name.equals(this.shownName)) {
            this.shownName = name;
            this.shownImage = description.image().getNow(Optional.empty()).orElse(null);
            this.descriptionWidget.setOptionDescription(DescriptionWithName.of(name, new Description(
                    description.text(),
                    description.image().thenApply(image -> image.map(renderer -> new FittedImage(renderer, this.imageWidth)))
            )));
        }
    }

    private void updateButtons() {
        this.pendingChanges = this.screen.pendingChanges();
        this.undoButton.active = this.pendingChanges;
        this.saveButton.setMessage(this.pendingChanges ? Component.translatable("yacl.gui.save") : CommonComponents.GUI_DONE);
        this.saveButton.setTooltip(Tooltip.create(Component.translatable(this.pendingChanges ? "yacl.gui.save.tooltip" : "yacl.gui.finished.tooltip")));
        this.cancelButton.setMessage(this.pendingChanges ? CommonComponents.GUI_CANCEL : Component.translatable("controls.reset"));
        this.cancelButton.setTooltip(Tooltip.create(Component.translatable(this.pendingChanges ? "yacl.gui.cancel.tooltip" : "yacl.gui.reset.tooltip")));
        if (this.footerButton != null) {
            this.footerButton.active = !this.pendingChanges;
            this.footerButton.setMessage(this.category.footerButton().name().get());
        }
    }

    @Override
    public void tick() {
        this.descriptionWidget.tick();
        if (this.screen.saveButtonMessage != null) {
            this.saveButton.setMessage(this.screen.saveButtonMessage);
            this.saveButton.setTooltip(this.screen.saveButtonTooltipMessage);
            if (++this.saveMessageTime > 140) {
                this.screen.saveButtonMessage = null;
                this.saveMessageTime = 0;
                this.updateButtons();
            }
        } else if (this.pendingChanges != this.screen.pendingChanges()) {
            this.updateButtons();
        }
    }

    @Override
    public Component getTabTitle() {
        return this.category.name();
    }

    @Override
    public @Nullable Tooltip getTooltip() {
        return null;
    }

    @Override
    public void visitChildren(Consumer<AbstractWidget> consumer) {
        consumer.accept(this.searchBox);
        consumer.accept(this.entryList);
        consumer.accept(this.descriptionWidget);
        consumer.accept(this.optionList.getWidget());
        if (this.footerButton != null) {
            consumer.accept(this.footerButton);
        }
        consumer.accept(this.undoButton);
        consumer.accept(this.cancelButton);
        consumer.accept(this.saveButton);
    }

    @Override
    public void doLayout(ScreenRectangle area) {
    }

    private record Description(Component text, CompletableFuture<Optional<ImageRenderer>> image) implements OptionDescription {
    }

    private record FittedImage(ImageRenderer image, int maxWidth) implements ImageRenderer {
        @Override
        public int render(GuiGraphicsExtractor guiGraphics, int x, int y, int width, float delta) {
            int fittedWidth = Math.min(width, this.maxWidth);
            return this.image.render(guiGraphics, x + (width - fittedWidth) / 2, y, fittedWidth, delta);
        }

        @Override
        public void tick() {
            this.image.tick();
        }

        @Override
        public void close() {
            this.image.close();
        }
    }

    private class SelectedCategory implements ConfigCategory {
        @Override
        public Component name() {
            return EntryTab.this.category.name();
        }

        @Override
        public ImmutableList<OptionGroup> groups() {
            return ImmutableList.copyOf(EntryTab.this.category.selected.groups());
        }

        @Override
        public Component tooltip() {
            return CommonComponents.EMPTY;
        }
    }
}
