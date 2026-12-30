package dev.imb11.sounds.config;

import dev.imb11.sounds.config.utils.ConfigGroup;
import dev.isxander.yacl3.config.v2.api.SerialEntry;

public class ModConfig extends ConfigGroup<ModConfig> {
    @SerialEntry
    public String profile = "";
    @SerialEntry
    public boolean promptForProfile = true;
    @SerialEntry
    public boolean hideSoundsButtonInSoundMenu = false;
    @SerialEntry
    public float globalVolume = 1;

    public ModConfig() {
        super(ModConfig.class);
    }

    @Override
    public String getID() {
        return "mod_utils";
    }
}
