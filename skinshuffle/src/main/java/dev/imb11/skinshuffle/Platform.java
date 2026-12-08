package dev.imb11.skinshuffle;

import dev.imb11.skinshuffle.networking.RefreshPlayerListEntryPayload;
//? fabric {
import dev.yumi.mc.core.api.YumiMods;
import dev.yumi.mc.core.impl.YumiModsImpl;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
//?}
import net.minecraft.core.ClientAsset;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
//? neoforge {
/*import dev.imb11.skinshuffle.neoforge.SkinShuffleNeoForge;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforge.network.PacketDistributor;
*///?}

import java.nio.file.Path;

public class Platform {

	public static boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> packetId) {
		//? fabric
		return ServerPlayNetworking.canSend(player, packetId);
		//? neoforge
		/*return player.connection.hasChannel(packetId);*/
	}

	public static void send(ServerPlayer player, CustomPacketPayload payload) {
		//? fabric
		ServerPlayNetworking.send(player, payload);
		//? neoforge
		/*PacketDistributor.sendToPlayer(player, payload);*/
	}

	public static void setCape(ServerPlayer player, ClientAsset.DownloadedTexture cape) {
		//? fabric
		player.setAttached(SkinShuffle.CAPE_ATTACHMENT, cape);
		//? neoforge
		/*player.setData(SkinShuffleNeoForge.CAPE_ATTACHMENT, cape);*/
	}

	@Nullable
	public static ClientAsset.DownloadedTexture getCape(Player player) {
		//? fabric
		return player.getAttached(SkinShuffle.CAPE_ATTACHMENT);
		//? neoforge
		/*return player.getExistingDataOrNull(SkinShuffleNeoForge.CAPE_ATTACHMENT);*/
	}
}
