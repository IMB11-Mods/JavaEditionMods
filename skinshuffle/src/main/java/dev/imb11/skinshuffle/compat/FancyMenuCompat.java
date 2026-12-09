package dev.imb11.skinshuffle.compat;

import de.keksuccino.fancymenu.customization.ScreenCustomization;

public class FancyMenuCompat {
    public static void blacklistScreens() {
        ScreenCustomization.addScreenBlacklistRule(screen -> screen.startsWith("dev.imb11.skinshuffle."));
    }
}
