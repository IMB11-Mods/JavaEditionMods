package dev.imb11.mru.yacl.entry;

import com.google.common.collect.ImmutableList;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.CustomTabProvider;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.tab.TabExt;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class EntryCategory implements ConfigCategory, CustomTabProvider {
    private final Component name;
    private final List<EntrySection> sections;
    private final ImmutableList<OptionGroup> groups;
    private final @Nullable FooterButton footerButton;
    Entry selected;
    String search = "";

    public EntryCategory(Component name, List<EntrySection> sections, @Nullable FooterButton footerButton) {
        this.name = name;
        this.sections = List.copyOf(sections);
        this.groups = sections.stream()
                .flatMap(section -> section.entries().stream())
                .flatMap(entry -> entry.groups().stream())
                .collect(ImmutableList.toImmutableList());
        this.footerButton = footerButton;
        this.selected = sections.get(0).entries().get(0);
    }

    public void select(Entry entry) {
        this.selected = entry;
    }

    @Override
    public Component name() {
        return this.name;
    }

    @Override
    public ImmutableList<OptionGroup> groups() {
        return this.groups;
    }

    @Override
    public Component tooltip() {
        return CommonComponents.EMPTY;
    }

    @Override
    public TabExt createTab(YACLScreen screen, ScreenRectangle tabArea) {
        return new EntryTab(screen, this, tabArea);
    }

    List<EntrySection> sections() {
        return this.sections;
    }

    @Nullable FooterButton footerButton() {
        return this.footerButton;
    }

    public record FooterButton(Supplier<Component> name, Consumer<YACLScreen> onPress) {
    }
}
