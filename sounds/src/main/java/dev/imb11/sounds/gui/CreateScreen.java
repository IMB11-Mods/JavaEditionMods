package dev.imb11.sounds.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class CreateScreen extends Screen {
    private final Screen parent;
    private final Component nameHint;
    private final Component note;
    private final Predicate<String> available;
    private final Consumer<String> onCreate;
    private String name;

    public CreateScreen(Screen parent, Component title, Component nameHint, Component note, String name, Predicate<String> available, Consumer<String> onCreate) {
        super(title);
        this.parent = parent;
        this.nameHint = nameHint;
        this.note = note;
        this.name = name;
        this.available = available;
        this.onCreate = onCreate;
    }

    @Override
    protected void init() {
        int top = this.height / 2 - 40;
        this.addCentered(this.title, top - 24);

        Button createButton = Button.builder(Component.translatable("sounds.create.confirm"), button -> this.onCreate.accept(this.name))
                .bounds(this.width / 2 - 154, top + 50, 150, 20)
                .build();
        createButton.active = this.available.test(this.name);

        EditBox nameBox = new EditBox(this.font, this.width / 2 - 100, top, 200, 20, this.nameHint);
        nameBox.setHint(this.nameHint);
        nameBox.setMaxLength(32);
        nameBox.setValue(this.name);
        nameBox.setResponder(value -> {
            this.name = value.trim();
            createButton.active = this.available.test(this.name);
        });
        this.addRenderableWidget(nameBox);
        this.addCentered(this.note.copy().withStyle(ChatFormatting.GRAY), top + 28);
        this.addRenderableWidget(createButton);
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).bounds(this.width / 2 + 4, top + 50, 150, 20).build());
        this.setInitialFocus(nameBox);
    }

    private void addCentered(Component text, int y) {
        int textWidth = this.font.width(text);
        this.addRenderableWidget(new StringWidget((this.width - textWidth) / 2, y, textWidth, this.font.lineHeight, text, this.font));
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
