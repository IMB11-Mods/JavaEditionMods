package dev.imb11.sounds.gui.profile;

import dev.imb11.mru.gui.RowList;
import dev.imb11.sounds.config.Profiles;
import dev.imb11.sounds.gui.CreateScreen;
import dev.imb11.sounds.gui.SoundsConfigScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ProfilesScreen extends Screen {
    private final @Nullable Screen parent;
    private String selected = Profiles.active();
    private Button useButton;
    private Button deleteButton;

    public ProfilesScreen(@Nullable Screen parent) {
        super(Component.translatable("sounds.config.profiles"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int titleWidth = this.font.width(this.title);
        this.addRenderableWidget(new StringWidget((this.width - titleWidth) / 2, 10, titleWidth, this.font.lineHeight, this.title, this.font));

        int listWidth = Math.min(this.width - 20, 308);
        RowList list = this.addRenderableWidget(new RowList(this.minecraft, (this.width - listWidth) / 2, 28, listWidth, this.height - 28 - 56, row -> this.select(((ProfileRow) row).profile)));

        int left = this.width / 2 - 154;
        int right = this.width / 2 + 4;
        int top = this.height - 50;
        this.useButton = this.addRenderableWidget(Button.builder(Component.translatable("sounds.profiles.use"), button -> this.use(this.selected)).bounds(left, top, 150, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("sounds.profiles.create"), button -> this.openCreateScreen()).bounds(right, top, 150, 20).build());
        this.deleteButton = this.addRenderableWidget(Button.builder(Component.translatable("selectWorld.delete"), button -> this.confirmDelete()).bounds(left, top + 24, 150, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(right, top + 24, 150, 20).build());

        List<ProfileRow> rows = Profiles.list().stream().map(ProfileRow::new).toList();
        list.setRows(rows);
        rows.stream().filter(row -> row.profile.equals(this.selected)).findFirst().ifPresent(row -> {
            list.setSelected(row);
            list.showRow(row);
        });
        this.select(this.selected);
    }

    private void select(String profile) {
        this.selected = profile;
        this.useButton.active = !Profiles.isActive(profile);
        this.useButton.setTooltip(Tooltip.create(Profiles.description(profile)));
        this.deleteButton.active = !Profiles.isPreset(profile);
    }

    public void use(String profile) {
        Profiles.use(profile);
        this.selected = profile;
        this.rebuildWidgets();
    }

    private void openCreateScreen() {
        this.minecraft.gui.setScreen(new CreateScreen(
                this,
                Component.translatable("sounds.profiles.create"),
                Component.translatable("sounds.profiles.name"),
                Component.translatable("sounds.profiles.create.copies", Profiles.name(Profiles.active())),
                Profiles.nextName(),
                Profiles::isAvailable,
                name -> {
                    Profiles.create(name);
                    this.minecraft.gui.setScreen(this);
                    this.use(name);
                }
        ));
    }

    private void confirmDelete() {
        String profile = this.selected;
        this.minecraft.gui.setScreen(new ConfirmScreen(
                confirmed -> {
                    if (confirmed) {
                        Profiles.delete(profile);
                        this.selected = Profiles.active();
                    }
                    this.minecraft.gui.setScreen(this);
                },
                Component.translatable("sounds.profiles.delete.title"),
                Component.translatable("selectWorld.deleteWarning", Profiles.name(profile)),
                Component.translatable("selectWorld.deleteButton"),
                CommonComponents.GUI_CANCEL
        ));
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(SoundsConfigScreen.create(this.parent));
    }

    private class ProfileRow extends RowList.Row {
        private final String profile;

        private ProfileRow(String profile) {
            this.profile = profile;
        }

        @Override
        protected void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            int right = this.x + this.width - 4;
            if (Profiles.isActive(this.profile)) {
                Component active = Component.translatable("sounds.profiles.active").withStyle(ChatFormatting.GREEN);
                int activeWidth = this.font.width(active);
                right -= activeWidth;
                this.drawText(graphics, active, right, activeWidth, -1);
                right -= 6;
            }
            this.drawText(graphics, Profiles.name(this.profile), this.x + 4, right - this.x - 4, -1);
        }

        @Override
        protected void click(double mouseX, double mouseY) {
        }

        @Override
        protected void activate() {
            if (!Profiles.isActive(this.profile)) {
                RowList.playClickSound();
                ProfilesScreen.this.use(this.profile);
            }
        }

        @Override
        public Component getNarration() {
            return Profiles.name(this.profile);
        }
    }
}
