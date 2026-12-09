package dev.imb11.skinshuffle.gametest;

import com.mojang.authlib.properties.Property;
import dev.imb11.skinshuffle.Platform;
import dev.imb11.skinshuffle.SkinShuffle;
import dev.imb11.skinshuffle.gametest.SkinShuffleGameTests.TestDefinition;
import dev.imb11.skinshuffle.networking.HandshakePayload;
import dev.imb11.skinshuffle.networking.ServerSkinHandling;
import dev.imb11.skinshuffle.networking.SetCapePayload;
import dev.imb11.skinshuffle.networking.SkinRefreshPayload;
import dev.imb11.skinshuffle.util.SkinShufflePlayer;
import io.netty.buffer.Unpooled;
import net.minecraft.core.ClientAsset;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;

public class ServerSkinTests {
    public static List<TestDefinition> all() {
        return List.of(
                new TestDefinition("skin_refresh/replaces_textures", ServerSkinTests::replacesTextures),
                new TestDefinition("skin_refresh/resends_player", ServerSkinTests::resendsPlayer),
                new TestDefinition("handshake/skipped_without_client_mod", ServerSkinTests::handshakeSkippedWithoutClientMod),
                new TestDefinition("payload/codecs", ServerSkinTests::payloadCodecs)
        );
    }

    private static void replacesTextures(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Property second = new Property("textures", "second", "signature");
        refresh(helper, player, new Property("textures", "first", "signature"));
        refresh(helper, player, second);
        finish(helper, player, () -> {
            Collection<Property> textures = player.getGameProfile().properties().get("textures");
            helper.assertTrue(textures.size() == 1 && textures.contains(second), "textures not replaced");
        });
    }

    private static void resendsPlayer(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        ((SkinShufflePlayer) player).skinShuffle$refreshSkin();
        finish(helper, player, () -> {
            helper.assertFalse(player.hasDisconnected(), "player disconnected");
            helper.assertTrue(helper.getLevel().getPlayerByUUID(player.getUUID()) == player, "player removed from level");
        });
    }

    private static void handshakeSkippedWithoutClientMod(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        finish(helper, player, () -> {
            helper.assertFalse(Platform.canSend(player, HandshakePayload.PACKET_ID), "handshake sent to a vanilla client");
            helper.assertFalse(ServerSkinHandling.attemptPlayerListEntryRefresh(player, player.getId()), "player list refresh sent to a vanilla client");
        });
    }

    private static void payloadCodecs(GameTestHelper helper) {
        SkinRefreshPayload signed = new SkinRefreshPayload(new Property("textures", "value", "signature"));
        SkinRefreshPayload unsigned = new SkinRefreshPayload(new Property("textures", "value", null));
        SetCapePayload cape = new SetCapePayload(new ClientAsset.DownloadedTexture(SkinShuffle.id("gametest/cape"), "http://textures.minecraft.net/texture/gametest"));
        helper.assertTrue(signed.equals(roundTrip(helper, SkinRefreshPayload.PACKET_CODEC, signed)), "signed skin refresh codec");
        helper.assertTrue(unsigned.equals(roundTrip(helper, SkinRefreshPayload.PACKET_CODEC, unsigned)), "unsigned skin refresh codec");
        helper.assertTrue(cape.equals(roundTrip(helper, SetCapePayload.PACKET_CODEC, cape)), "cape codec");
        helper.succeed();
    }

    private static void refresh(GameTestHelper helper, ServerPlayer player, Property textures) {
        ServerSkinHandling.handleSkinRefreshPacket(new SkinRefreshPayload(textures), helper.getLevel().getServer(), player);
    }

    private static void finish(GameTestHelper helper, ServerPlayer player, Runnable assertions) {
        helper.runAfterDelay(2, () -> {
            try {
                assertions.run();
            } finally {
                helper.getLevel().getServer().getPlayerList().remove(player);
            }
            helper.succeed();
        });
    }

    private static <T> T roundTrip(GameTestHelper helper, StreamCodec<RegistryFriendlyByteBuf, T> codec, T value) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        codec.encode(buffer, value);
        return codec.decode(buffer);
    }
}
