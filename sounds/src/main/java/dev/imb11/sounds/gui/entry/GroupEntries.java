package dev.imb11.sounds.gui.entry;

import dev.imb11.mru.gui.CreateScreen;
import dev.imb11.mru.gui.PickerScreen;
import dev.imb11.mru.yacl.entry.Entry;
import dev.imb11.mru.yacl.entry.EntrySection;
import dev.imb11.sounds.config.Profiles;
import dev.imb11.sounds.dynamic.SoundGroup;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Pattern;

public abstract class GroupEntries<G extends SoundGroup> {
    private final String type;
    private final List<G> groups;
    private final List<Section> sections;
    private final Consumer<@Nullable SoundGroup> reopen;
    private final Map<G, Option<List<String>>> keyOptions = new IdentityHashMap<>();
    private final Map<Identifier, Entry> entries = new HashMap<>();

    protected GroupEntries(String type, List<G> groups, List<Section> sections, Consumer<@Nullable SoundGroup> reopen) {
        this.type = type;
        this.groups = groups;
        this.sections = sections;
        this.reopen = reopen;
    }

    protected abstract Entry.Builder entry(G group);

    protected abstract List<PickerScreen.Choice> choices(List<String> selected, Map<String, Component> notes);

    protected abstract boolean isAvailable(String name);

    protected abstract G create(String name);

    protected List<Entry> extraEntries() {
        return List.of();
    }

    protected boolean isHidden(G group) {
        return false;
    }

    protected String displayName(G group) {
        return group.name();
    }

    protected Component count(List<String> keys) {
        return this.count(keys.size());
    }

    protected Component count(int count) {
        return this.text(count == 1 ? "count.one" : "count", count);
    }

    public List<EntrySection> sections() {
        Map<Section, List<Entry>> entries = new HashMap<>();
        List<Entry> other = new ArrayList<>();
        for (G group : this.groups) {
            if (this.isHidden(group)) {
                continue;
            }
            Entry.Builder builder = this.entry(group);
            if (group.isCustom()) {
                builder.onDelete(screen -> this.confirmDelete(screen, group));
            }
            Entry entry = builder.build();
            this.entries.put(group.id(), entry);
            (group.isCustom() ? other : entries.computeIfAbsent(this.section(group.name()), section -> new ArrayList<>())).add(entry);
        }

        Comparator<Entry> byName = Comparator.comparing(entry -> entry.name().getString());
        List<EntrySection> result = new ArrayList<>();
        for (Section section : this.sections) {
            if (entries.containsKey(section)) {
                result.add(new EntrySection(this.text(section.id()), entries.get(section).stream().sorted(byName).toList(), true));
            }
        }
        other.sort(byName);
        other.addAll(this.extraEntries());
        other.add(this.createGroup());
        result.add(new EntrySection(Component.translatable("sounds.config.group.other"), other, false));
        return result;
    }

    public @Nullable Entry entry(Identifier group) {
        return this.entries.get(group);
    }

    protected Component text(String key, Object... arguments) {
        return Component.translatable("sounds.config." + this.type + "." + key, arguments);
    }

    protected Component groupName(G group) {
        return Component.translatableWithFallback("sounds." + this.type + "." + group.name(), humanize(this.displayName(group)));
    }

    protected static String humanize(String name) {
        return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1).replace('_', ' ');
    }

    protected static boolean isTag(String key) {
        return key.startsWith("#");
    }

    protected Option<List<String>> keys(G group, List<String> defaults) {
        Component name = this.groupName(group);
        Option<List<String>> option = SoundOptions.list(
                this.text("edit"),
                OptionDescription.of(this.text("edit.description")),
                this::count,
                defaults, () -> group.keys, value -> group.keys = value,
                this.text("picker", name),
                this.text("picker.hint"),
                () -> this.selectableChoices(group),
                this::setKeys
        );
        this.keyOptions.put(group, option);
        return option;
    }

    protected Map<String, Component> notes(@Nullable G group) {
        Map<String, Component> notes = new HashMap<>();
        this.keyOptions.forEach((other, option) -> {
            if (other != group) {
                option.pendingValue().forEach(key -> notes.put(key, this.groupName(other)));
            }
        });
        return notes;
    }

    private List<PickerScreen.Choice> selectableChoices(G group) {
        List<String> selected = this.keyOptions.get(group).pendingValue();
        Set<String> locked = new HashSet<>();
        this.keyOptions.forEach((other, option) -> {
            if (other.resourcePack() != null) {
                locked.addAll(option.pendingValue());
            }
        });
        selected.forEach(locked::remove);
        return this.choices(selected, this.notes(group)).stream().filter(choice -> !locked.contains(choice.value())).toList();
    }

    private void setKeys(Option<List<String>> option, List<String> keys) {
        List<String> added = keys.stream().filter(key -> !option.pendingValue().contains(key)).toList();
        option.requestSet(keys);
        this.keyOptions.forEach((group, other) -> {
            if (other != option && group.resourcePack() == null && other.pendingValue().stream().anyMatch(added::contains)) {
                other.requestSet(other.pendingValue().stream().filter(key -> !added.contains(key)).toList());
            }
        });
    }

    private Section section(String name) {
        return this.sections.stream()
                .filter(section -> section.pattern() != null && section.pattern().matcher(name).find())
                .findFirst()
                .orElseGet(() -> this.sections.stream().filter(section -> section.pattern() == null).findFirst().orElseThrow());
    }

    private Entry createGroup() {
        Minecraft minecraft = Minecraft.getInstance();
        Component name = Component.translatable("sounds.config.group.create");
        return Entry.builder(name)
                .description(OptionDescription.of(this.text("create.description")))
                .action(screen -> minecraft.gui.setScreen(new CreateScreen(
                        screen,
                        name,
                        Component.translatable("sounds.config.group.create.name"),
                        Component.translatable("sounds.config.group.create.hint"),
                        "",
                        this::isAvailable,
                        groupName -> {
                            savePending(screen);
                            G group = this.create(groupName);
                            Profiles.save(List.of(group));
                            this.reopen.accept(group);
                        }
                )))
                .build();
    }

    private void confirmDelete(YACLScreen screen, G group) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.gui.setScreen(new ConfirmScreen(
                confirmed -> {
                    if (confirmed) {
                        savePending(screen);
                        Profiles.deleteGroup(group);
                        this.reopen.accept(null);
                    } else {
                        minecraft.gui.setScreen(screen);
                    }
                },
                Component.translatable("sounds.config.group.delete.title"),
                Component.translatable("selectWorld.deleteWarning", this.groupName(group)),
                Component.translatable("selectWorld.deleteButton"),
                CommonComponents.GUI_CANCEL
        ));
    }

    private static void savePending(YACLScreen screen) {
        if (screen.pendingChanges()) {
            screen.finishOrSave();
        }
    }

    protected record Section(String id, @Nullable Pattern pattern) {
        protected static Section of(String id, String pattern) {
            return new Section(id, Pattern.compile(pattern));
        }

        protected static Section fallback(String id) {
            return new Section(id, null);
        }
    }
}
