package dev.imb11.sounds.config;

import dev.imb11.sounds.config.utils.ConfigGroup;
import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.imb11.sounds.sound.CustomSounds;
import dev.isxander.yacl3.config.v2.api.SerialEntry;

public class EventSoundsConfig extends ConfigGroup<EventSoundsConfig> {
    // == STATUS EFFECTS == //
    @SerialEntry
    public boolean ignoreSilencedStatusEffects = true;
    @SerialEntry
    public ConfiguredSound positiveStatusEffectGainSoundEffect = new ConfiguredSound("positiveStatusEffectGain", CustomSounds.POSITIVE_STATUS_EFFECT_GAIN, true, 2F, 0.1F);
    @SerialEntry
    public ConfiguredSound negativeStatusEffectGainSoundEffect = new ConfiguredSound("negativeStatusEffectGain", CustomSounds.NEGATIVE_STATUS_EFFECT_GAIN, true, 0.3F, 0.2F);

    @SerialEntry
    public ConfiguredSound positiveStatusEffectLoseSoundEffect = new ConfiguredSound("positiveStatusEffectLose", CustomSounds.STATUS_EFFECT_LOSE, true, 0.5F, 0.1F);
    @SerialEntry
    public ConfiguredSound negativeStatusEffectLoseSoundEffect = new ConfiguredSound("negativeStatusEffectLose", CustomSounds.STATUS_EFFECT_LOSE, true, 0.5F, 0.1F);

    public EventSoundsConfig() {
        super(EventSoundsConfig.class);
    }

    @Override
    public String getID() {
        return "event";
    }
}
