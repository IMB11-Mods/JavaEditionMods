package dev.imb11.sounds.api;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dev.imb11.mru.RegistryUtils;
import dev.imb11.sounds.sound.RemovedSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;

public class SoundDefinition<T> {
    private final Identifier soundEvent;
    private final TagList<T> keys;
    private final Optional<Float> volume;
    private final Optional<Float> pitch;
    private final boolean enabled;

    protected SoundDefinition(Identifier soundEvent, TagList<T> keys, Optional<Float> volume, Optional<Float> pitch, boolean enabled) {
        this.soundEvent = soundEvent;
        this.keys = keys;
        this.volume = volume;
        this.pitch = pitch;
        this.enabled = enabled;
    }

    public static <T> Codec<SoundDefinition<T>> getCodec(ResourceKey<? extends Registry<T>> registryKey) {
        return RecordCodecBuilder.create(builder -> builder.group(
                RemovedSounds.CODEC.fieldOf("soundEvent").forGetter(i -> i.soundEvent),
                TagList.getCodec(registryKey).fieldOf("keys").forGetter(SoundDefinition<T>::getKeys),
                ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("volume").forGetter(SoundDefinition<T>::getVolume),
                ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("pitch").forGetter(SoundDefinition<T>::getPitch),
                Codec.BOOL.optionalFieldOf("enabled", true).forGetter(SoundDefinition<T>::isEnabled)
        ).apply(builder, SoundDefinition<T>::new));
    }

    public Identifier getSoundEvent() {
        return this.soundEvent;
    }

    public TagList<T> getKeys() {
        return keys;
    }

    public Optional<Float> getPitch() {
        return pitch;
    }

    public Optional<Float> getVolume() {
        return volume;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public static class Builder<T> {
        private final Identifier soundEvent;
        private final TagList<T> keys = new TagList<>(new ArrayList<>());
        private final Registry<T> registry;
        private Optional<Float> volume = Optional.empty();
        private Optional<Float> pitch = Optional.empty();
        private boolean enabled = true;

        public Builder(Identifier soundEvent, Registry<T> registry) {
            this.soundEvent = soundEvent;
            this.registry = registry;
        }

        public Builder<T> addKey(T key) {
            keys.add(Either.left(registry.getResourceKey(key).orElseThrow(() -> new RuntimeException("SoundDefinition.Builder: Could not find RegistryKey for " + key.toString()))));
            return this;
        }

        @SafeVarargs
        public final Builder<T> addMultipleKeys(T... keys) {
            for (T key : keys) {
                addKey(key);
            }
            return this;
        }

        public final Builder<T> addMultipleKeys(List<T> keys) {
            for (T key : keys) {
                addKey(key);
            }
            return this;
        }

        @SafeVarargs
        public final Builder<T> addMultipleKeys(TagKey<T>... keys) {
            for (TagKey<T> key : keys) {
                addKey(key);
            }
            return this;
        }

        public Builder<T> addKey(TagKey<T> key) {
            keys.add(Either.right(key));
            return this;
        }

        public Builder<T> addKey(Either<ResourceKey<T>, TagKey<T>> key) {
            keys.add(key);
            return this;
        }

        public Builder<T> enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public Builder<T> setVolume(float volume) {
            this.volume = Optional.of(volume);
            return this;
        }

        public Builder<T> setPitch(float pitch) {
            this.pitch = Optional.of(pitch);
            return this;
        }

        public SoundDefinition<T> build() {
            return new SoundDefinition<>(soundEvent, keys, volume, pitch, enabled);
        }
    }
}
