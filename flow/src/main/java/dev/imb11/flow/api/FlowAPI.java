package dev.imb11.flow.api;

import dev.imb11.flow.render.FlowAnimator;

public final class FlowAPI {
    public static boolean isAnimating() {
        return FlowAnimator.isAnimating();
    }

    public static float getProgress() {
        return FlowAnimator.progress();
    }

    public static boolean isClosing() {
        return FlowAnimator.isClosing();
    }

    public static void excludeScreen(Class<?> screenClass) {
        FlowAnimator.excludeScreen(screenClass);
    }
}
