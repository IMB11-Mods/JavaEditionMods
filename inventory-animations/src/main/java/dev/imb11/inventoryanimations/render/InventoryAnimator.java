package dev.imb11.inventoryanimations.render;

import dev.imb11.inventoryanimations.InventoryAnimations;
import dev.imb11.inventoryanimations.api.animation.AnimationType;
import dev.imb11.inventoryanimations.api.animation.Easings;
import dev.imb11.inventoryanimations.config.InventoryAnimationsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2fc;

import java.awt.Color;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

public final class InventoryAnimator {
    public static LongSupplier clock = Util::getMillis;

    private static final Set<Class<?>> EXCLUDED_SCREENS = ConcurrentHashMap.newKeySet();
    private static final Map<PictureInPictureRenderState, Matrix3x2fc> PICTURE_OFFSETS = new IdentityHashMap<>();

    private static @Nullable Screen screen;
    private static boolean closing;
    private static long start;
    private static boolean finishing;
    private static @Nullable Matrix3x2fc pictureOffset;
    private static @Nullable Matrix3x2fc unshifted;

    public static boolean isAnimating() {
        return screen != null;
    }

    public static boolean isAnimating(Object candidate) {
        return screen == candidate;
    }

    public static boolean isClosing() {
        return closing;
    }

    public static boolean isClosing(Object candidate) {
        return closing && screen == candidate;
    }

    public static float progress() {
        if (screen == null) return -1f;
        float durationMs = 1000f * (closing ? InventoryAnimationsConfig.get().easeOutDuration : InventoryAnimationsConfig.get().easeInDuration);
        return Math.clamp((clock.getAsLong() - start) / Math.max(1f, durationMs), 0f, 1f);
    }

    public static float fade() {
        return screen == null ? 1f : Math.clamp(easing().eval(position()), 0f, 1f);
    }

    public static void excludeScreen(Class<?> screenClass) {
        EXCLUDED_SCREENS.add(screenClass);
    }

    public static boolean onSetScreen(@Nullable Screen current, @Nullable Screen next) {
        if (finishing) return false;

        if (closing) {
            if (next == null && current == screen) return true;
            reset();
            current = null;
        }

        if (next == null && current instanceof AbstractContainerScreen<?> && canEaseOut(current)) {
            begin(current, true);
            // The screen stays open while it eases out, so vanilla would keep the cursor
            // released and ignore mouse movement. Grab it now so the player can look around
            // during the animation; grabMouse's own setScreen(null) is swallowed above.
            Minecraft.getInstance().mouseHandler.grabMouse();
            return true;
        }

        if (next instanceof AbstractContainerScreen<?> && canEaseIn(current, next)) {
            begin(next, false);
        } else {
            reset();
        }
        return false;
    }

    public static boolean beforeExtract(Screen current) {
        if (screen == null) return true;
        if (screen == current && progress() < 1f) return true;

        boolean finishClose = closing && screen == current;
        reset();
        if (finishClose) {
            finishing = true;
            try {
                Minecraft.getInstance().gui.setScreen(null);
            } finally {
                finishing = false;
            }
        }
        return !finishClose;
    }

    public static boolean ownsBackground(Object candidate) {
        return candidate instanceof AbstractContainerScreen<?> containerScreen
                && !isDisabled(containerScreen)
                && !InventoryAnimationsConfig.get().disableAllBackgroundModifications
                && !InventoryAnimations.areBackgroundModsPresent();
    }

    public static void extractTint(GuiGraphicsExtractor graphics, Screen target) {
        if (!ownsBackground(target) || InventoryAnimationsConfig.get().disableBgTint) return;

        Color tint = InventoryAnimationsConfig.get().bgColorTint;
        float fade = isAnimating(target) ? fade() : 1f;
        int alpha = Math.round(tint.getAlpha() * fade);
        if (alpha > 0) {
            graphics.fill(0, 0, target.width, target.height, (alpha << 24) | (tint.getRGB() & 0xFFFFFF));
        }
    }

    public static void pushOffset(Matrix3x2fStack pose, Screen target) {
        Matrix3x2fStack offset = new Matrix3x2fStack(1);
        AnimationType.getAnimationType(closing)
                .calculateOffset(target.width, target.height, position(), easing())
                .apply(offset);
        PICTURE_OFFSETS.clear();
        pictureOffset = offset;
        unshifted = new Matrix3x2f(pose);
        pose.pushMatrix();
        pose.mul(offset);
    }

    public static void popOffset(Matrix3x2fStack pose) {
        pose.popMatrix();
        pictureOffset = null;
        unshifted = null;
    }

    public static void removeOffset(Matrix3x2fStack pose) {
        if (unshifted != null) pose.set(unshifted);
    }

    public static void reapplyOffset(Matrix3x2fStack pose) {
        if (pictureOffset != null) pose.mul(pictureOffset);
    }

    public static void trackPicture(PictureInPictureRenderState state) {
        if (pictureOffset != null && state.pose() == PictureInPictureRenderState.IDENTITY_POSE) {
            PICTURE_OFFSETS.put(state, pictureOffset);
        }
    }

    public static Matrix3x2fc picturePose(PictureInPictureRenderState state, Matrix3x2fc pose) {
        return PICTURE_OFFSETS.getOrDefault(state, pose);
    }

    private static boolean isDisabled(Screen candidate) {
        return InventoryAnimationsConfig.get().disabledScreens.contains(candidate.getClass().getName())
                || EXCLUDED_SCREENS.stream().anyMatch(excluded -> excluded.isInstance(candidate));
    }

    private static boolean canEaseOut(Screen current) {
        return !InventoryAnimationsConfig.get().disableEaseOut && !isDisabled(current) && Minecraft.getInstance().level != null;
    }

    private static boolean canEaseIn(@Nullable Screen current, Screen next) {
        if (InventoryAnimationsConfig.get().disableEaseIn || isDisabled(next)) return false;
        boolean crossInventory = current instanceof AbstractContainerScreen<?>
                && !(current instanceof InventoryScreen && next instanceof CreativeModeInventoryScreen);
        return !crossInventory || !InventoryAnimationsConfig.get().disableCrossInventoryAnimations;
    }

    private static float position() {
        return closing ? 1f - progress() : progress();
    }

    private static Easings easing() {
        return closing ? InventoryAnimationsConfig.get().easeOutType : InventoryAnimationsConfig.get().easeInType;
    }

    private static void begin(Screen target, boolean isClosing) {
        screen = target;
        closing = isClosing;
        start = clock.getAsLong();
    }

    private static void reset() {
        screen = null;
        closing = false;
        PICTURE_OFFSETS.clear();
    }
}
