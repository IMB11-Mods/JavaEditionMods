package dev.imb11.sounds.config;

import dev.imb11.sounds.config.utils.ConfigGroup;
import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import net.minecraft.sounds.SoundEvents;

public class EventSoundsConfig extends ConfigGroup<EventSoundsConfig> {
    // == STATUS EFFECTS == //
    @SerialEntry
    public boolean ignoreSilencedStatusEffects = true;
    @SerialEntry
    public ConfiguredSound positiveStatusEffectGainSoundEffect = new ConfiguredSound("positiveStatusEffectGain", SoundEvents.TRIDENT_THUNDER, true, 2F, 0.1F);
    @SerialEntry
    public ConfiguredSound negativeStatusEffectGainSoundEffect = new ConfiguredSound("negativeStatusEffectGain", SoundEvents.ILLUSIONER_MIRROR_MOVE, true, 0.3F, 0.2F);

    @SerialEntry
    public ConfiguredSound positiveStatusEffectLoseSoundEffect = new ConfiguredSound("positiveStatusEffectLose", SoundEvents.TRIDENT_RIPTIDE_1, true, 0.5F, 0.1F);
    @SerialEntry
    public ConfiguredSound negativeStatusEffectLoseSoundEffect = new ConfiguredSound("negativeStatusEffectLose", SoundEvents.TRIDENT_RIPTIDE_1, true, 0.5F, 0.1F);

    public EventSoundsConfig() {
        super(EventSoundsConfig.class);
    }

    @Override
    public String getID() {
        return "event";
    }
}
