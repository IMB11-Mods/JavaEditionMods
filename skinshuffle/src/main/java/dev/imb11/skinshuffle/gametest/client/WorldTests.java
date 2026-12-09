//? fabric {
package dev.imb11.skinshuffle.gametest.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.imb11.skinshuffle.api.data.SkinQueryResult;
import dev.imb11.skinshuffle.client.config.SkinPresetManager;
import dev.imb11.skinshuffle.client.preset.SkinPreset;
import dev.imb11.skinshuffle.client.util.KeybindManager;
import dev.imb11.skinshuffle.networking.ClientSkinHandling;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.server.level.ServerPlayer;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.SETTLE_TICKS;
import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.check;
import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.clickButton;
import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.clickPresetButton;
import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.openCarousel;
import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.texturesValue;

class WorldTests {
    static void run(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            refreshRoundTrip(context, world.getConnection(), world.getServer());
            pauseMenu(context);
            presetKeybind(context);
            context.takeScreenshot("singleplayer");
        }

        try (TestDedicatedServerContext server = context.worldBuilder().createServer();
             TestDedicatedServerConnection connection = server.connect()) {
            connection.waitForChunksRender();
            refreshRoundTrip(context, connection, server);
            context.takeScreenshot("dedicated-server");
        }
    }

    private static void refreshRoundTrip(ClientGameTestContext context, TestServerConnection connection, TestServerContext server) {
        String value = Base64.getEncoder().encodeToString("{\"textures\":{}}".getBytes(StandardCharsets.UTF_8));
        UUID id = context.computeOnClient(client -> client.player.getUUID());

        context.waitFor(client -> ClientSkinHandling.isInstalledOnServer());
        context.runOnClient(client -> ClientSkinHandling.sendRefresh(new SkinQueryResult(false, null, "classic", null, value, null), Optional.empty()));
        connection.waitForServerboundPackets();
        server.waitFor(minecraftServer -> {
            ServerPlayer player = minecraftServer.getPlayerList().getPlayer(id);
            return player != null && value.equals(texturesValue(player.getGameProfile()));
        });

        connection.waitForClientboundPackets();
        context.waitFor(client -> {
            PlayerInfo info = client.getConnection().getPlayerInfo(id);
            return info != null && value.equals(texturesValue(info.getProfile()));
        });
    }

    private static void pauseMenu(ClientGameTestContext context) {
        SkinPreset target = unchosenPreset(context);

        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitForScreen(PauseScreen.class);
        context.waitTicks(SETTLE_TICKS);
        context.takeScreenshot("pause-menu");

        openCarousel(context);
        context.takeScreenshot("carousel-in-world");
        clickPresetButton(context, target, "skinshuffle.carousel.preset_widget.select");
        check(context.computeOnClient(client -> SkinPresetManager.getChosenPreset() == target), "selected preset not chosen");

        clickButton(context, "gui.done");
        context.waitForScreen(PauseScreen.class);
        check(!context.computeOnClient(client -> ClientSkinHandling.isReconnectRequired()), "reconnect required on a modded server");

        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitForScreen(null);
    }

    private static void presetKeybind(ClientGameTestContext context) {
        SkinPreset target = unchosenPreset(context);
        context.runOnClient(client -> {
            target.setKeybindId(1);
            //? if >=26.3 {
            /*KeybindManager.presetKeybindings[0].setKey(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_F9));
            *///?} else {
            KeybindManager.presetKeybindings[0].setKey(InputConstants.Type.KEYSYM.getOrCreate(InputConstants.KEY_F9));
            //?}
            KeyMapping.resetMapping();
        });

        context.getInput().pressKey(InputConstants.KEY_F9);
        context.waitFor(client -> SkinPresetManager.getChosenPreset() == target);
    }

    private static SkinPreset unchosenPreset(ClientGameTestContext context) {
        return context.computeOnClient(client -> SkinPresetManager.getLoadedPresets().stream()
                .filter(preset -> preset != SkinPresetManager.getChosenPreset())
                .findFirst()
                .orElseThrow());
    }
}
//?}
