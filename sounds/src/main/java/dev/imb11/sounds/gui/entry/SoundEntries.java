package dev.imb11.sounds.gui.entry;

import dev.imb11.mru.gui.PickerScreen;
import dev.imb11.mru.yacl.entry.Entry;
import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.imb11.sounds.api.config.DynamicConfiguredSound;
import dev.imb11.sounds.gui.SoundsConfigScreen;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewSounds;
import dev.imb11.sounds.gui.preview.Previews;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class SoundEntries {
    public static Entry sound(ConfiguredSound sound, ConfiguredSound defaults, OptionGroup... groups) {
        Component name = Component.translatable("sounds.config." + sound.id + ".option");
        Component description = Component.translatable("sounds.config." + sound.id + ".option.description");
        Preview preview = preview(sound.id);

        Option<Float> volume = SoundOptions.volume(defaults.volume, () -> sound.volume, value -> sound.volume = value);
        Option<Float> pitch = SoundOptions.pitch(defaults.pitch, () -> sound.pitch, value -> sound.pitch = value);
        Consumer<Identifier> onSelect = event -> {
            PreviewSounds.play(event, volume.pendingValue(), pitch.pendingValue());
            preview.restartAtCue();
        };
        Option<Identifier> event = SoundOptions.sound(
                Component.translatable("sounds.config.event.name"),
                OptionDescription.of(Component.translatable("sounds.config.event.description")),
                Component.translatable("sounds.config.event.picker", name),
                defaults.soundEvent, () -> sound.soundEvent, value -> sound.soundEvent = value,
                onSelect
        );

        List<Option<?>> settings = new ArrayList<>(List.of(volume, pitch, event));
        Option<Boolean> dynamicSounds = !(sound instanceof DynamicConfiguredSound<?, ?> dynamic) ? null : SoundOptions.toggle(
                Component.translatable("sounds.config.dynamic.option"),
                OptionDescription.of(Component.translatable("sounds.config.dynamic.option.description")),
                ((DynamicConfiguredSound<?, ?>) defaults).enableDynamicSounds, () -> dynamic.enableDynamicSounds, value -> dynamic.enableDynamicSounds = value
        );
        if (dynamicSounds != null) {
            settings.add(dynamicSounds);
        }

        Option<Boolean> enabled = enabled(defaults.enabled, () -> sound.enabled, value -> sound.enabled = value, settings);
        preview.speaker(subject -> {
            if (enabled.pendingValue()) {
                PreviewSounds.play(sound, event.pendingValue(), volume.pendingValue(), pitch.pendingValue(), dynamicSounds != null && dynamicSounds.pendingValue(), subject);
            }
        });
        List<Option<?>> options = new ArrayList<>(List.of(enabled));
        options.addAll(settings);

        Entry.Builder entry = Entry.builder(name)
                .description(OptionDescription.createBuilder().text(description).customImage(preview).build())
                .toggle(enabled)
                .options(options)
                .note(() -> SoundOptions.percentage(volume.pendingValue()))
                .preview(() -> onSelect.accept(event.pendingValue()));
        for (OptionGroup group : groups) {
            entry.group(group);
        }
        return entry.build();
    }

    public static Entry toggle(String id, boolean defaultValue, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        Component name = Component.translatable("sounds.config.option." + id);
        OptionDescription description = description(id);
        Option<Boolean> toggle = SoundOptions.toggle(name, description, defaultValue, getter, setter);
        return Entry.builder(name).description(description).toggle(toggle).options(List.of(toggle)).build();
    }

    public static Entry list(String id, OptionDescription description, Function<List<String>, Component> count, Supplier<List<String>> getter, Consumer<List<String>> setter, Supplier<List<PickerScreen.Choice>> choices) {
        Component name = Component.translatable("sounds.config.option." + id);
        Option<List<String>> option = SoundOptions.list(name, description, count, List.of(), getter, setter, name, null, choices, Option::requestSet);
        return Entry.builder(name)
                .description(description)
                .options(List.of(option))
                .note(() -> count.apply(option.pendingValue()))
                .build();
    }

    public static Entry cooldown(String id, Option<Boolean> enabled, Option<Float> cooldown) {
        return Entry.builder(Component.translatable("sounds.config.option." + id))
                .description(description(id))
                .toggle(enabled)
                .options(List.of(enabled, cooldown))
                .build();
    }

    public static Option<Boolean> enabled(boolean defaultValue, Supplier<Boolean> getter, Consumer<Boolean> setter, List<Option<?>> settings) {
        Option<Boolean> enabled = SoundOptions.toggle(
                Component.translatable("sounds.config.shouldPlay.option"),
                OptionDescription.of(Component.translatable("sounds.config.shouldPlay.option.description")),
                defaultValue, getter, setter
        );
        settings.forEach(option -> option.setAvailable(enabled.pendingValue()));
        enabled.addListener((option, value) -> settings.forEach(setting -> setting.setAvailable(option.pendingValue())));
        return enabled;
    }

    private static Preview preview(String id) {
        return Previews.get(id).channel(SoundsConfigScreen.class);
    }

    public static OptionDescription description(String id) {
        return OptionDescription.createBuilder()
                .text(Component.translatable("sounds.config.option.description." + id))
                .customImage(preview(id))
                .build();
    }
}
