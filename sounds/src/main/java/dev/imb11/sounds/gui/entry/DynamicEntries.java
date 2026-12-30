package dev.imb11.sounds.gui.entry;

import dev.imb11.mru.gui.IconRenderer;
import dev.imb11.mru.yacl.entry.Entry;
import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.imb11.sounds.dynamic.DynamicSoundGroup;
import dev.imb11.sounds.dynamic.DynamicSounds;
import dev.imb11.sounds.dynamic.SoundGroup;
import dev.imb11.sounds.gui.SoundsConfigScreen;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewSounds;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class DynamicEntries<T> extends GroupEntries<DynamicSoundGroup<T>> {
    private final DynamicSounds<T> sounds;
    private final ConfiguredSound fallback;

    protected DynamicEntries(DynamicSounds<T> sounds, List<DynamicSoundGroup<T>> groups, List<Section> sections, ConfiguredSound fallback, Consumer<@Nullable SoundGroup> reopen) {
        super(sounds.directory(), groups, sections, reopen);
        this.sounds = sounds;
        this.fallback = fallback;
    }

    protected abstract IconRenderer icon(DynamicSoundGroup<T> group, Supplier<List<String>> keys);

    protected @Nullable Preview preview(Supplier<List<String>> keys) {
        return null;
    }

    @Override
    protected boolean isAvailable(String name) {
        return this.sounds.isAvailable(name);
    }

    @Override
    protected DynamicSoundGroup<T> create(String name) {
        return this.sounds.create(name, this.fallback.soundEvent);
    }

    @Override
    protected Entry.Builder entry(DynamicSoundGroup<T> group) {
        DynamicSoundGroup<T> defaults = Objects.requireNonNullElseGet(group.defaults(), group::saved);
        Component name = this.groupName(group);

        Option<Float> volume = SoundOptions.optional("volume", defaults.volume, () -> group.volume, value -> group.volume = value);
        Option<Float> pitch = SoundOptions.optional("pitch", defaults.pitch, () -> group.pitch, value -> group.pitch = value);
        Option<List<String>> keys = this.keys(group, defaults.keys);
        Preview preview = this.preview(keys::pendingValue);
        Consumer<Identifier> play = sound -> PreviewSounds.play(sound, orElse(volume, this.fallback.volume), orElse(pitch, this.fallback.pitch));
        Consumer<Identifier> onSelect = sound -> {
            play.accept(sound);
            if (preview != null) {
                preview.restartAtCue();
            }
        };
        Option<Identifier> sound = SoundOptions.sound(
                Component.translatable("sounds.config.event.name"),
                OptionDescription.of(Component.translatable("sounds.config.event.description")),
                Component.translatable("sounds.config.event.picker", name),
                defaults.sound, () -> group.sound, value -> group.sound = value,
                onSelect
        );

        List<Option<?>> settings = List.of(sound, volume, pitch, keys);
        Option<Boolean> enabled = SoundEntries.enabled(defaults.enabled, () -> group.enabled, value -> group.enabled = value, settings);
        List<Option<?>> options = new ArrayList<>(List.of(enabled));
        options.addAll(settings);
        Component resourcePack = group.resourcePack();
        Component lock = resourcePack == null ? null : Component.translatable("sounds.config.group.locked", resourcePack);
        if (lock != null) {
            options.forEach(option -> option.setAvailable(false));
        }

        OptionDescription.Builder description = OptionDescription.createBuilder().text(this.text("description"));
        if (preview != null) {
            preview.channel(SoundsConfigScreen.class).speaker(subject -> {
                if (enabled.pendingValue()) {
                    play.accept(sound.pendingValue());
                }
            });
            description.customImage(preview);
        }
        return Entry.builder(name)
                .description(description.build())
                .toggle(enabled)
                .lock(lock)
                .options(options)
                .icon(this.icon(group, keys::pendingValue))
                .note(() -> this.count(keys.pendingValue()))
                .preview(() -> onSelect.accept(sound.pendingValue()));
    }

    private static float orElse(Option<Float> option, float fallback) {
        return option.pendingValue().isNaN() ? fallback : option.pendingValue();
    }
}
