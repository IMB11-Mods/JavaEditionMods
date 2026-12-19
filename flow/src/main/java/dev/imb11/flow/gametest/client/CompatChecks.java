//? fabric {
package dev.imb11.flow.gametest.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.imb11.flow.api.FlowAPI;
import dev.imb11.flow.config.FlowConfig;
import dev.imb11.flow.render.FlowAnimator;
import dev.imb11.flow.gametest.client.FlowTestSupport.Shot;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

import static dev.imb11.flow.gametest.client.FlowTestSupport.DURATION_MS;
import static dev.imb11.flow.gametest.client.FlowTestSupport.advance;
import static dev.imb11.flow.gametest.client.FlowTestSupport.applyPreset;
import static dev.imb11.flow.gametest.client.FlowTestSupport.check;
import static dev.imb11.flow.gametest.client.FlowTestSupport.settle;
import static dev.imb11.flow.gametest.client.FlowTestSupport.shot;

public final class CompatChecks {
    public static Shot checkScreen(ClientGameTestContext context, String name, Runnable open) {
        applyPreset(context);
        lookDown(context);
        Shot before = shot(context, name + "-before");
        Class<?> type = openScreen(context, name, open);
        check(context.computeOnClient(client -> FlowAPI.isAnimating()), name + ": no open animation");

        Shot start = shot(context, name + "-open-0");
        advance(context, DURATION_MS / 2);
        Shot half = shot(context, name + "-open-50");
        advance(context, DURATION_MS / 2);
        Shot rest = shot(context, name + "-open-100");
        start.expectNothingFrom(rest);
        half.expectSlidDown(rest, 0.5);

        escape(context);
        check(context.computeOnClient(client -> FlowAPI.isClosing()), name + ": escape didn't close");
        advance(context, DURATION_MS / 2);
        shot(context, name + "-close-50").expectSlidDown(rest, 0.5);
        expectClosed(context, name);
        shot(context, name + "-after").expectSame(before);

        context.runOnClient(client -> FlowConfig.get().disabledScreens.add(type.getName()));
        openScreen(context, name, open);
        Shot vanilla = shot(context, name + "-without-flow");
        escape(context);
        expectClosed(context, name);

        rest.expectShows(vanilla, background(context, name));
        applyPreset(context);
        return rest;
    }

    public static void checkBackgroundMod(ClientGameTestContext context, String name) {
        applyPreset(context);
        lookDown(context);
        openScreen(context, name, openInventory(context));
        check(context.computeOnClient(client -> FlowAPI.isAnimating()), name + ": no open animation");
        check(!context.computeOnClient(client -> FlowAnimator.ownsBackground(client.gui.screen())), name + ": Flow owns background");
        context.waitTicks(20);
        advance(context, DURATION_MS / 2);
        Shot half = shot(context, name + "-open-50");
        advance(context, DURATION_MS / 2);
        Shot rest = shot(context, name + "-open-100");
        half.expectSameTop(rest, 0.1);
        half.expectPlayerModel(half.guiHeight / 2);
        escape(context);
        expectClosed(context, name);

        context.runOnClient(client -> FlowConfig.get().disabledScreens.add(InventoryScreen.class.getName()));
        openScreen(context, name, openInventory(context));
        context.waitTicks(20);
        Shot vanilla = shot(context, name + "-without-flow");
        escape(context);
        expectClosed(context, name);
        applyPreset(context);
        rest.expectSame(vanilla);
    }

    public static void checkFadingOverlay(ClientGameTestContext context, String name, Runnable open, Consumer<Boolean> showOverlay) {
        applyPreset(context);
        openScreen(context, name, open);
        check(context.computeOnClient(client -> FlowAPI.isAnimating()), name + ": no open animation");

        Shot[] start = overlayShots(context, name + "-open-0", showOverlay);
        advance(context, DURATION_MS / 2);
        Shot[] half = overlayShots(context, name + "-open-50", showOverlay);
        advance(context, DURATION_MS / 2);
        Shot[] rest = overlayShots(context, name + "-open-100", showOverlay);

        boolean[] overlay = rest[0].differences(rest[1]);
        int overlayPixels = 0;
        for (boolean pixel : overlay) if (pixel) overlayPixels++;
        check(overlayPixels > overlay.length / 100, name + ": overlay drew nothing");
        check(start[0].matching(start[1], overlay) >= 0.98, name + ": overlay drawn early");
        start[1].expectNothingFrom(rest[1]);
        half[1].expectSlidDown(rest[1], 0.5);
        expectFading(name + "-open-50", half, rest, overlay);

        escape(context);
        advance(context, DURATION_MS / 2);
        Shot[] closing = overlayShots(context, name + "-close-50", showOverlay);
        closing[1].expectSlidDown(rest[1], 0.5);
        expectFading(name + "-close-50", closing, rest, overlay);
        expectClosed(context, name);
    }

    private static Shot[] overlayShots(ClientGameTestContext context, String name, Consumer<Boolean> showOverlay) {
        Shot with = shot(context, name);
        context.runOnClient(client -> showOverlay.accept(false));
        context.waitTicks(2);
        Shot without = shot(context, name + "-no-overlay");
        context.runOnClient(client -> showOverlay.accept(true));
        context.waitTicks(2);
        return new Shot[]{with, without};
    }

    private static void expectFading(String name, Shot[] frame, Shot[] rest, boolean[] overlay) {
        double shown = frame[0].matching(rest[0], overlay);
        double hidden = frame[0].matching(frame[1], overlay);
        check(shown <= 0.2, String.format("%s: %.1f%% overlay fully drawn", name, 100 * shown));
        check(hidden <= 0.2, String.format("%s: %.1f%% overlay missing", name, 100 * hidden));
    }

    public static Runnable holdAndUse(ClientGameTestContext context, TestSingleplayerContext world, String item) {
        world.getServer().runCommand("clear @a");
        world.getServer().runCommand("give @a " + item);
        context.waitFor(client -> !client.player.getMainHandItem().isEmpty());
        return () -> context.getInput().pressKey(options -> options.keyUse);
    }

    public static void bindKey(ClientGameTestContext context, String mapping, int key) {
        context.runOnClient(client -> {
            //? if >=26.4 {
            /*KeyMapping.get(mapping).setKey(InputConstants.Type.KEYBOARD.getOrCreate(key));
            *///?} else {
            KeyMapping.get(mapping).setKey(InputConstants.Type.KEYSYM.getOrCreate(key));
            //?}
            KeyMapping.resetMapping();
        });
    }

    public static Runnable openInventory(ClientGameTestContext context) {
        return () -> context.getInput().pressKey(options -> options.keyInventory);
    }

    public static BlockPos place(ClientGameTestContext context, TestSingleplayerContext world, String block, int forward, int right) {
        BlockPos pos = context.computeOnClient(client -> {
            Direction facing = client.player.getDirection();
            return client.player.blockPosition().relative(facing, forward).relative(facing.getClockWise(), right);
        });
        world.getServer().runCommand(String.format("setblock %d %d %d %s", pos.getX(), pos.getY(), pos.getZ(), block));
        context.waitFor(client -> !client.level.getBlockState(pos).isAir());
        return pos;
    }

    public static Runnable use(ClientGameTestContext context, BlockPos pos) {
        return () -> {
            context.getInput().lookAt(pos);
            context.waitTick();
            context.getInput().pressKey(options -> options.keyUse);
        };
    }

    public static void lookDown(ClientGameTestContext context) {
        context.getInput().lookAt(0f, 90f);
        context.waitTick();
    }

    public static Class<?> openScreen(ClientGameTestContext context, String name, Runnable open) {
        open.run();
        try {
            context.waitFor(client -> client.gui.screen() != null);
        } catch (AssertionError e) {
            throw new AssertionError(name + ": no screen", e);
        }
        context.getInput().setCursorPos(0, 0);
        lookDown(context);
        context.waitTicks(2);
        return context.computeOnClient(client -> client.gui.screen().getClass());
    }

    public static void escape(ClientGameTestContext context) {
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
    }

    public static void expectClosed(ClientGameTestContext context, String name) {
        settle(context);
        check(context.computeOnClient(client -> client.gui.screen() == null && !FlowAPI.isAnimating()),
                name + ": still open!");
        context.waitTicks(5);
        check(context.computeOnClient(client -> client.gui.screen() == null), name + ": reopened!");
    }

    private static Shot background(ClientGameTestContext context, String name) {
        context.runOnClient(client -> client.gui.setScreen(new Screen(Component.literal("Flow background")) {
            @Override
            public boolean isInGameUi() {
                return true;
            }

            @Override
            public boolean isPauseScreen() {
                return false;
            }
        }));
        context.waitTicks(2);
        Shot background = shot(context, name + "-background");
        context.runOnClient(client -> client.gui.setScreen(null));
        return background;
    }
}
//?}
