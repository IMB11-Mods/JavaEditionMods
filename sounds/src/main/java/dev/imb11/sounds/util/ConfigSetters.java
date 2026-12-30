package dev.imb11.sounds.util;

import dev.imb11.mru.LoaderUtils;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.config.ChatSoundsConfig;
import dev.imb11.sounds.config.ModConfig;
import dev.imb11.sounds.config.Profiles;
import dev.imb11.sounds.config.SoundsConfig;
import net.minecraft.client.Minecraft;

public class ConfigSetters {
    public static void init() {
        if (LoaderUtils.isModInstalled("rsls")) {
            SoundsClient.LOGGER.warn("Raise Sound Limits Simplified was detected, hideSoundsButtonInSoundMenu = true has been set and saved to prevent collision of buttons on the sound mixer menu.");
            SoundsConfig.get(ModConfig.class).hideSoundsButtonInSoundMenu = true;
        }

        // Add username to mentionKeywords if it's not already there
        String mention = "@" + Minecraft.getInstance().getUser().getName();
        ChatSoundsConfig chatSoundsConfig = SoundsConfig.get(ChatSoundsConfig.class);
        if (!chatSoundsConfig.mentionKeywords.contains(mention)) {
            chatSoundsConfig.mentionKeywords.add(mention);
        }

        Profiles.saveCurrent();
    }
}
