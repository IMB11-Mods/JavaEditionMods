package dev.imb11.sounds.gui.profile;

import dev.imb11.sounds.config.Profiles;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class CreateProfileScreen extends Screen {
    private final ProfilesScreen parent;
    private String name = Profiles.nextName();

    public CreateProfileScreen(ProfilesScreen parent) {
        super(Component.translatable("sounds.profiles.create"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int top = this.height / 2 - 40;
        this.addCentered(this.title, top - 24);

        Button createButton = Button.builder(Component.translatable("sounds.profiles.create.confirm"), button -> {
            Profiles.create(this.name);
            this.minecraft.gui.setScreen(this.parent);
            this.parent.use(this.name);
        }).bounds(this.width / 2 - 154, top + 50, 150, 20).build();

        EditBox nameBox = new EditBox(this.font, this.width / 2 - 100, top, 200, 20, Component.translatable("sounds.profiles.name"));
        nameBox.setHint(Component.translatable("sounds.profiles.name"));
        nameBox.setMaxLength(32);
        nameBox.setValue(this.name);
        nameBox.setResponder(value -> {
            this.name = value.trim();
            createButton.active = Profiles.isAvailable(this.name);
        });
        this.addRenderableWidget(nameBox);
        this.addCentered(Component.translatable("sounds.profiles.create.copies", Profiles.name(Profiles.active())).withStyle(ChatFormatting.GRAY), top + 28);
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
