//? fabric {
package dev.imb11.skinshuffle.gametest.client;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.platform.InputConstants;
import dev.imb11.skinshuffle.SkinShuffle;
import dev.imb11.skinshuffle.api.MojangSkinAPI;
import dev.imb11.skinshuffle.client.config.SkinPresetManager;
import dev.imb11.skinshuffle.client.preset.SkinPreset;
import dev.imb11.skinshuffle.client.skin.ResourceSkin;
import dev.imb11.skinshuffle.networking.ClientSkinHandling;
import dev.imb11.skinshuffle.util.NetworkingUtil;
import dev.imb11.skinshuffle.util.SkinCacheRegistry;
import kong.unirest.HttpResponse;
import kong.unirest.Unirest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;

import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.check;
import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.clickPresetButton;
import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.clickButton;
import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.openCarousel;
import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.texturesProperty;
import static dev.imb11.skinshuffle.gametest.client.ClientTestSupport.texturesValue;

class AuthenticatedSkinTests {
    private static final String PROFILE_URL = "https://api.minecraftservices.com/minecraft/profile";
    private static final Identifier FIRST_SKIN = Identifier.parse("minecraft:textures/entity/player/slim/sunny.png");
    private static final Identifier SECOND_SKIN = Identifier.parse("minecraft:textures/entity/player/wide/zuri.png");
    private static final int PROPAGATION_TIMEOUT = 60 * 20;
    private static final int RENDER_TICKS = 3 * 20;
    private static final Gson GSON = new Gson();

    static void run(ClientGameTestContext context) {
        context.waitForScreen(TitleScreen.class);
        check(context.computeOnClient(client -> NetworkingUtil.isLoggedIn()), "not logged in");

        String token = context.computeOnClient(client -> client.getUser().getAccessToken());
        ActiveSkin original = activeSkin(token);
        SkinShuffle.LOGGER.info("Original skin: {}", original);

        try {
            changeSkins(context, token);
        } finally {
            restore(original, token);
        }
    }

    private static void changeSkins(ClientGameTestContext context, String token) {
        SkinPreset first = addPreset(context, FIRST_SKIN, "slim", "Gametest Slim");
        SkinPreset second = addPreset(context, SECOND_SKIN, "classic", "Gametest Classic");

        openCarousel(context);
        clickPresetButton(context, first, "skinshuffle.carousel.preset_widget.select");
        String firstTexture = assertUploaded(context, token, first, "slim");
        context.takeScreenshot("auth-title-carousel");
        clickButton(context, "gui.done");
        context.waitForScreen(TitleScreen.class);

        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerConnection connection = world.getConnection();
            connection.waitForChunksRender();
            context.waitFor(client -> ClientSkinHandling.isInstalledOnServer());
            UUID id = context.computeOnClient(client -> client.player.getUUID());

            awaitTexture(context, connection, world.getServer(), id, firstTexture);
            context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            context.waitTicks(RENDER_TICKS);
            context.takeScreenshot("auth-first-skin");

            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitForScreen(PauseScreen.class);
            openCarousel(context);
            clickPresetButton(context, second, "skinshuffle.carousel.preset_widget.select");
            String secondTexture = assertUploaded(context, token, second, "classic");
            check(!secondTexture.equals(firstTexture), "both skins share a texture");
            clickButton(context, "gui.done");
            context.waitForScreen(PauseScreen.class);
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitForScreen(null);

            awaitTexture(context, connection, world.getServer(), id, secondTexture);
            context.waitTicks(RENDER_TICKS);
            context.takeScreenshot("auth-second-skin");
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        }
    }

    private static SkinPreset addPreset(ClientGameTestContext context, Identifier texture, String model, String name) {
        return context.computeOnClient(client -> {
            SkinPreset preset = new SkinPreset(new ResourceSkin(texture, model), name);
            SkinPresetManager.addPreset(preset);
            return preset;
        });
    }

    private static String assertUploaded(ClientGameTestContext context, String token, SkinPreset preset, String variant) {
        check(context.computeOnClient(client -> SkinPresetManager.getApiPreset() == preset), "'" + preset.getName() + "' not marked as uploaded");

        String uploaded = context.computeOnClient(client -> {
            try {
                return SkinCacheRegistry.getCachedUploadedSkin(preset.getSkin().saveToConfig().getFile().toFile());
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        });
        check(uploaded != null, "no uploaded texture for '" + preset.getName() + "'");

        ActiveSkin active = activeSkin(token);
        check(active != null && textureId(uploaded).equals(textureId(active.url())) && variant.equals(active.variant()), "active skin is " + active + ", expected " + uploaded + " (" + variant + ")");
        return textureId(uploaded);
    }

    private static void awaitTexture(ClientGameTestContext context, TestServerConnection connection, TestServerContext server, UUID id, String texture) {
        server.waitFor(minecraftServer -> {
            ServerPlayer player = minecraftServer.getPlayerList().getPlayer(id);
            return player != null && texture.equals(skinTextureId(player.getGameProfile()));
        }, PROPAGATION_TIMEOUT);

        check(server.computeOnServer(minecraftServer -> {
            Property property = texturesProperty(minecraftServer.getPlayerList().getPlayer(id).getGameProfile());
            return property != null && property.hasSignature();
        }), "server textures are unsigned");

        connection.waitForClientboundPackets();
        context.waitFor(client -> {
            PlayerInfo info = client.getConnection().getPlayerInfo(id);
            return info != null && texture.equals(skinTextureId(info.getProfile()));
        });
    }

    private static void restore(@Nullable ActiveSkin original, String token) {
        boolean restored = original == null
                ? Unirest.delete(PROFILE_URL + "/skins/active").header("Authorization", "Bearer " + token).asEmpty().isSuccess()
                : MojangSkinAPI.setSkinTexture(original.url(), original.variant());
        check(restored, "could not restore the original skin, restore it manually: " + original);
    }

    @Nullable
    private static ActiveSkin activeSkin(String token) {
        HttpResponse<String> response = Unirest.get(PROFILE_URL).header("Authorization", "Bearer " + token).asString();
        check(response.getStatus() == 200, "profile request returned " + response.getStatus());

        JsonObject profile = GSON.fromJson(response.getBody(), JsonObject.class);
        if (profile.has("skins")) {
            for (JsonElement element : profile.getAsJsonArray("skins")) {
                JsonObject skin = element.getAsJsonObject();
                if ("ACTIVE".equals(skin.get("state").getAsString())) {
                    return new ActiveSkin(skin.get("url").getAsString(), skin.get("variant").getAsString().toLowerCase(Locale.ROOT));
                }
            }
        }
        return null;
    }

    @Nullable
    private static String skinTextureId(GameProfile profile) {
        String value = texturesValue(profile);
        if (value == null) {
            return null;
        }

        JsonObject textures = GSON.fromJson(new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8), JsonObject.class).getAsJsonObject("textures");
        return textures.has("SKIN") ? textureId(textures.getAsJsonObject("SKIN").get("url").getAsString()) : null;
    }

    private static String textureId(String url) {
        return url.substring(url.lastIndexOf('/') + 1);
    }

    private record ActiveSkin(String url, String variant) {
    }
}
//?}
