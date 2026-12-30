package dev.imb11.sounds.dynamic;

import com.google.gson.JsonElement;
import dev.imb11.sounds.api.SoundDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class DynamicSoundGroup<T> extends SoundGroup {
    private final DynamicSounds<T> sounds;
    public Identifier sound;
    public Optional<Float> volume;
    public Optional<Float> pitch;

    DynamicSoundGroup(DynamicSounds<T> sounds, Identifier id, SoundDefinition<T> definition) {
        super(sounds.directory(), id, definition.isEnabled(), definition.getKeys());
        this.sounds = sounds;
        this.sound = definition.getSoundEvent();
        this.volume = definition.getVolume();
        this.pitch = definition.getPitch();
    }

    @Override
    public @Nullable Component resourcePack() {
        return this.sounds.getResourcePack(this.id());
    }

    @Override
    public @Nullable DynamicSoundGroup<T> saved() {
        return this.sounds.getGroup(this.id());
    }

    @Override
    public @Nullable DynamicSoundGroup<T> defaults() {
        return this.sounds.getDefaultGroup(this.id());
    }

    @Override
    protected JsonElement toJson() {
        SoundDefinition.Builder<T> builder = new SoundDefinition.Builder<>(this.sound, this.sounds.registry()).enabled(this.enabled);
        this.volume.ifPresent(builder::setVolume);
        this.pitch.ifPresent(builder::setPitch);
        this.keys.forEach(key -> builder.addKey(parseKey(this.sounds.registry().key(), key)));
        return this.sounds.encode(builder.build());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof DynamicSoundGroup<?> group
                && this.id().equals(group.id())
                && this.enabled == group.enabled
                && this.sound.equals(group.sound)
                && this.volume.equals(group.volume)
                && this.pitch.equals(group.pitch)
                && this.keys.equals(group.keys);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id(), this.enabled, this.sound, this.volume, this.pitch, this.keys);
    }
}
