package dev.imb11.sounds.api.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.imb11.mru.LoaderUtils;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.sound.RemovedSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class ConfiguredSound {
    public static final Codec<ConfiguredSound> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("id").forGetter(ConfiguredSound::getId),
                    RemovedSounds.CODEC.fieldOf("soundEvent").forGetter(sound -> sound.soundEvent),
                    Codec.BOOL.fieldOf("shouldPlay").forGetter(ConfiguredSound::shouldPlay),
                    Codec.FLOAT.fieldOf("pitch").forGetter(ConfiguredSound::getPitch),
                    Codec.FLOAT.fieldOf("volume").forGetter(ConfiguredSound::getVolume)
            ).apply(instance, ConfiguredSound::new));
    public final String id;
    public boolean enabled;
    public Identifier soundEvent;
    public float pitch = 1f;
    public float volume = 1f;

    public ConfiguredSound(String id, Identifier soundEvent, boolean enabled, float pitch, float volume) {
        this.enabled = enabled;
        this.soundEvent = soundEvent;
        this.pitch = pitch;
        this.volume = volume;

        this.id = id;
//        this.client = Minecraft.getInstance();
    }

    public ConfiguredSound(String id, Holder.Reference<SoundEvent> soundEvent, boolean enabled, float pitch, float volume) {
        //~ if >=26 'location()' -> 'identifier()'
        this(id, soundEvent.key().identifier(), enabled, pitch, volume);
    }

    public ConfiguredSound(String id, SoundEvent soundEvent, boolean enabled, float pitch, float volume) {
        //~ if >=26 'getLocation()' -> 'location()'
        this(id, soundEvent.location(), enabled, pitch, volume);
    }

    public ConfiguredSound(String id, Holder<SoundEvent> soundEvent, boolean enabled, float pitch, float volume) {
        this(id, soundEvent.value(), enabled, pitch, volume);
    }

    public final SoundEvent fetchSoundEvent(Identifier location) {
        return SoundEvent.createVariableRangeEvent(location);
    }

    protected static long lastShownToast = -1L;

    public void playSound() {
        playSound(false);
    }

    public void playSound(boolean subtitle) {
        if (this.enabled) {
            try {
                this.playSound(this.soundEvent, this.pitch, this.volume, subtitle);
            } catch (Exception ignored) {
                // Prevent toast spam:
                ignored.printStackTrace();
                if (System.currentTimeMillis() > lastShownToast + 5000) {
                    lastShownToast = System.currentTimeMillis();
                    Minecraft client = Minecraft.getInstance();

                    var toastManager = client.gui.toastManager();

                    toastManager.addToast(new SystemToast(
                            SystemToast.SystemToastId.WORLD_ACCESS_FAILURE,
                            Component.translatable("sounds.config.play.error.title"),
                            Component.translatable("sounds.config.play.error.description", this.getId())));
                }
            }
        }
    }

    private void playSound(Identifier soundEvent, float pitch, float volume, boolean subtitle) {
        playSound(soundEvent, pitch, volume, BlockPos.ZERO, subtitle);
    }

    private void playSound(Identifier soundEvent, float pitch, float volume, BlockPos pos, boolean subtitle) {
        var attenuation = SoundInstance.Attenuation.LINEAR;
        if (LoaderUtils.isModInstalled("sound_physics_perfected") && Minecraft.getInstance().player != null) {
            attenuation = SoundInstance.Attenuation.NONE;  // Disable Attenuation when using SPP
        }
        //~ if >=26 'SoundSource.MASTER' -> 'SoundSource.UI'
        Minecraft.getInstance().getSoundManager().play(new ConfiguredSimpleSoundInstance(soundEvent, SoundSource.UI, volume, pitch, SoundsClient.RANDOM, false, 0, attenuation, pos.getX(), pos.getY(), pos.getZ(), true, subtitle));
    }

    public @Nullable ConfiguredSimpleSoundInstance getSoundInstance() {
        if (this.enabled) {
            try {
                return ConfiguredSimpleSoundInstance.forUI(this.soundEvent, pitch, volume);
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }

    public void playSound(ConfiguredSimpleSoundInstance soundInstance) {
        if (this.enabled) {
            Minecraft.getInstance().getSoundManager().play(soundInstance);
        }
    }

    public void stopSound(ConfiguredSimpleSoundInstance soundInstance) {
        if (this.enabled) {
            Minecraft.getInstance().getSoundManager().stop(soundInstance);
        }
    }

    public boolean shouldPlay() {
        return enabled;
    }

    public Identifier getSoundEvent() {
        return this.soundEvent;
    }

    public float getPitch() {
        return pitch;
    }

    public float getVolume() {
        return volume;
    }

    public String getId() {
        return id;
    }
}
