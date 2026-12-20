//? fabric {
package dev.imb11.inventoryanimations.gametest.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import dev.imb11.inventoryanimations.api.animation.AnimationType;
import dev.imb11.inventoryanimations.api.animation.Easings;
import dev.imb11.inventoryanimations.config.InventoryAnimationsConfig;
import dev.imb11.inventoryanimations.render.InventoryAnimator;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Player;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;

public final class InventoryAnimationsTestSupport {
    public static final int DURATION_MS = 1000;
    private static final int TINT = 0xFF00FF;
    private static final int PANEL_WIDTH = 176;
    private static final int PANEL_HEIGHT = 166;

    private static long now;

    public static void installClock() {
        InventoryAnimator.clock = () -> now;
    }

    public static void advance(ClientGameTestContext context, long millis) {
        context.runOnClient(client -> now += millis);
    }

    public static void settle(ClientGameTestContext context) {
        advance(context, DURATION_MS * 2L);
        context.waitTicks(2);
    }

    public static void applyPreset(ClientGameTestContext context) {
        context.runOnClient(client -> {
            InventoryAnimationsConfig config = InventoryAnimationsConfig.get();
            config.easeInType = Easings.linear;
            config.easeOutType = Easings.linear;
            config.easeInAnimationType = AnimationType.slideUp;
            config.easeOutAnimationType = AnimationType.slideUp;
            config.easeInDuration = DURATION_MS / 1000f;
            config.easeOutDuration = DURATION_MS / 1000f;
            config.disableEaseIn = false;
            config.disableEaseOut = false;
            config.disableAllBackgroundModifications = false;
            config.disableBgTint = false;
            config.bgColorTint = new Color(0xFF000000 | TINT, true);
            config.disabledScreens = new ArrayList<>();
            config.disableCrossInventoryAnimations = true;
        });
    }

    public static void hideHud(ClientGameTestContext context) {
        if (!context.computeOnClient(client -> client.gui.hud.isHidden())) {
            context.getInput().pressKey(InputConstants.KEY_F1);
        }
        check(context.computeOnClient(client -> client.gui.hud.isHidden()), "HUD visible");
    }

    public static CountingInventoryScreen open(ClientGameTestContext context) {
        return context.computeOnClient(client -> {
            CountingInventoryScreen screen = new CountingInventoryScreen(client.player);
            client.gui.setScreen(screen);
            return screen;
        });
    }

    public static void close(ClientGameTestContext context) {
        context.runOnClient(client -> client.gui.screen().onClose());
    }

    public static void clickPanel(ClientGameTestContext context, int panelX, int panelY) {
        hoverPanel(context, panelX, panelY);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTick();
    }

    public static void hoverPanel(ClientGameTestContext context, int panelX, int panelY) {
        double[] cursor = context.computeOnClient(client -> {
            Window window = client.getWindow();
            double scale = (double) window.getScreenWidth() / window.getGuiScaledWidth();
            return new double[]{
                    ((window.getGuiScaledWidth() - PANEL_WIDTH) / 2 + panelX) * scale,
                    ((window.getGuiScaledHeight() - PANEL_HEIGHT) / 2 + panelY) * scale
            };
        });
        context.getInput().setCursorPos(cursor[0], cursor[1]);
    }

    public static Shot shot(ClientGameTestContext context, String name) {
        Path path = context.takeScreenshot(name);
        int[] gui = context.computeOnClient(client -> new int[]{
                client.getWindow().getGuiScaledWidth(), client.getWindow().getGuiScaledHeight()});
        try (InputStream in = Files.newInputStream(path); NativeImage image = NativeImage.read(in)) {
            return new Shot(name, image, gui[0], gui[1]);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static final class Shot {
        public final int guiHeight;
        private final String name;
        private final int[] pixels;
        private final int width;
        private final double scale;
        private final int panelLeft;
        private final int panelTop;

        private Shot(String name, NativeImage image, int guiWidth, int guiHeight) {
            this.name = name;
            this.pixels = image.getPixels();
            this.width = image.getWidth();
            this.scale = (double) image.getWidth() / guiWidth;
            this.guiHeight = guiHeight;
            this.panelLeft = (guiWidth - PANEL_WIDTH) / 2;
            this.panelTop = (guiHeight - PANEL_HEIGHT) / 2;
        }

        public void expectPanel(int offsetY, boolean present) {
            expect(panelLeft + 166, panelTop + 12 + offsetY, 0xC6C6C6, present, "panel +" + offsetY);
        }

        public void expectPlayerModel(int offsetY) {
            expect(panelLeft + 50, panelTop + 40 + offsetY, 0x000000, false, "player model +" + offsetY);
        }

        public void expectCornerTinted(boolean tinted) {
            expect(1, 1, TINT, tinted, "corner");
        }

        public void expectSlidDown(Shot rest, double fraction) {
            int shift = (int) Math.round(rest.guiHeight * fraction * scale) * width;
            int drawn = 0, compared = 0, matched = 0;
            for (int i = 0; i < pixels.length; i++) {
                if (near(rest.pixels[i], TINT)) continue;
                drawn++;
                if (i + shift >= pixels.length) continue;
                compared++;
                if (near(pixels[i + shift], rest.pixels[i])) matched++;
            }
            check(drawn > pixels.length / 20, rest.name + ": drew nothing");
            check(compared > drawn / 4, name + ": too little visible");
            check(matched >= compared * 0.95, String.format("%s: %.1f%% in place", name, 100.0 * matched / compared));
        }

        public boolean[] differences(Shot other) {
            boolean[] mask = new boolean[pixels.length];
            for (int i = 0; i < pixels.length; i++) {
                mask[i] = !near(pixels[i], other.pixels[i]);
            }
            return mask;
        }

        public double matching(Shot other, boolean[] mask) {
            int total = 0, matched = 0;
            for (int i = 0; i < pixels.length; i++) {
                if (!mask[i]) continue;
                total++;
                if (near(pixels[i], other.pixels[i])) matched++;
            }
            return total == 0 ? 1 : (double) matched / total;
        }

        public void expectSame(Shot other) {
            boolean[] all = new boolean[pixels.length];
            Arrays.fill(all, true);
            double matched = matching(other, all);
            check(matched >= 0.98, String.format("%s: %.1f%% match %s", name, 100 * matched, other.name));
        }

        public void expectSameTop(Shot other, double fraction) {
            int end = (int) (pixels.length / width * fraction) * width, matched = 0;
            for (int i = 0; i < end; i++) {
                if (near(pixels[i], other.pixels[i])) matched++;
            }
            check(matched >= end * 0.98, String.format("%s: background %.1f%% match %s", name, 100.0 * matched / end, other.name));
        }

        public void expectShows(Shot vanilla, Shot background) {
            int tile = 16, columns = (width + tile - 1) / tile, rows = (pixels.length / width + tile - 1) / tile;
            int[] content = new int[columns * rows], shown = new int[columns * rows];
            for (int i = 0; i < pixels.length; i++) {
                if (near(vanilla.pixels[i], background.pixels[i])) continue;
                int cell = (i / width / tile) * columns + (i % width) / tile;
                content[cell]++;
                if (!near(pixels[i], TINT)) shown[cell]++;
            }
            int drawn = 0;
            for (int cell = 0; cell < content.length; cell++) {
                if (content[cell] < tile * tile / 4) continue;
                drawn++;
                int x = cell % columns * tile, y = cell / columns * tile;
                check(shown[cell] >= content[cell] / 2, String.format("%s: missing %s at (%d, %d)", name, vanilla.name, x, y));
            }
            check(drawn > 0, vanilla.name + ": drew nothing");
        }

        public void expectNothingFrom(Shot rest) {
            int drawn = 0, matched = 0;
            for (int i = 0; i < pixels.length; i++) {
                if (near(rest.pixels[i], TINT)) continue;
                drawn++;
                if (near(pixels[i], rest.pixels[i])) matched++;
            }
            check(matched <= drawn * 0.1, String.format("%s: %.1f%% drawn early", name, 100.0 * matched / drawn));
        }

        private void expect(int guiX, int guiY, int colour, boolean equal, String what) {
            int actual = pixels[(int) ((guiY + 0.5) * scale) * width + (int) ((guiX + 0.5) * scale)] & 0xFFFFFF;
            check(near(actual, colour) == equal, String.format("%s: %s #%06X, want %s#%06X", name, what, actual, equal ? "" : "not ", colour));
        }

        private static boolean near(int a, int b) {
            for (int shift = 0; shift <= 16; shift += 8) {
                if (Math.abs(((a >> shift) & 0xFF) - ((b >> shift) & 0xFF)) > 8) return false;
            }
            return true;
        }
    }

    public static final class CountingInventoryScreen extends InventoryScreen {
        public int removedCount;

        public CountingInventoryScreen(Player player) {
            super(player);
        }

        @Override
        public void removed() {
            removedCount++;
            super.removed();
        }
    }
}
//?}
