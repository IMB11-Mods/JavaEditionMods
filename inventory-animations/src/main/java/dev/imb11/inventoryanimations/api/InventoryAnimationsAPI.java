package dev.imb11.inventoryanimations.api;

import dev.imb11.inventoryanimations.render.InventoryAnimator;

public final class InventoryAnimationsAPI {
    public static boolean isAnimating() {
        return InventoryAnimator.isAnimating();
    }

    public static float getProgress() {
        return InventoryAnimator.progress();
    }

    public static boolean isClosing() {
        return InventoryAnimator.isClosing();
    }

    public static void excludeScreen(Class<?> screenClass) {
        InventoryAnimator.excludeScreen(screenClass);
    }
}
