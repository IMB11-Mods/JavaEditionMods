//? neoforge {
/*package dev.imb11.skinshuffle.neoforge;

import dev.imb11.skinshuffle.Platform;
import dev.imb11.skinshuffle.networking.*;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import static dev.imb11.skinshuffle.SkinShuffle.MOD_ID;
import static dev.imb11.skinshuffle.networking.ServerSkinHandling.handleSkinRefreshPacket;

@EventBusSubscriber(modid = MOD_ID)
public class SkinShuffleNeoForge {
	public static final AttachmentType<ClientAsset.DownloadedTexture> CAPE_ATTACHMENT = AttachmentType.<ClientAsset.DownloadedTexture>builder(() -> {
		throw new IllegalStateException("Capes have no default value");
	}).sync(SetCapePayload.TEXTURE_CODEC).build();

	@SubscribeEvent
	public static void registerAttachments(RegisterEvent event) {
		event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Identifier.fromNamespaceAndPath(MOD_ID, "cape"), () -> CAPE_ATTACHMENT);
	}

	@SubscribeEvent
	public static void registerPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("1").optional();
		registrar.playToServer(SkinRefreshPayload.PACKET_ID, SkinRefreshPayload.PACKET_CODEC, (payload, context) -> handleSkinRefreshPacket(payload, context.player().level().getServer(), (ServerPlayer) context.player()));
		registrar.playToServer(SetCapePayload.PACKET_ID, SetCapePayload.PACKET_CODEC, (payload, context) -> Platform.setCape((ServerPlayer) context.player(), payload.cape()));
		registrar.playToClient(HandshakePayload.PACKET_ID, HandshakePayload.PACKET_CODEC, (payload, context) -> ClientSkinHandling.handshake());
		registrar.playToClient(RefreshPlayerListEntryPayload.PACKET_ID, RefreshPlayerListEntryPayload.PACKET_CODEC, (payload, context) -> ClientSkinHandling.receive(payload));
	}

	@SubscribeEvent
	public static void registerPayloads(PlayerEvent.PlayerLoggedInEvent event) {
		ServerSkinHandling.handleHandshakePacket((ServerPlayer) event.getEntity());
	}
}
*///?}