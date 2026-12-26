//? fabric {
package cc.cassian.mru.client.fabric;

import cc.cassian.mru.client.events.ClientRegisterEvent;
import dev.imb11.mru.sync.client.SyncClientNetworking;
//? if >=26
import dev.imb11.mru.worldconfigs.ScenePicture;
import dev.imb11.mru.worldconfigs.SceneSession;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;

public class FabricClientEvents implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SyncClientNetworking.init();
		ClientTickEvents.END_CLIENT_TICK.register(client -> SceneSession.tick());
		//? if >=26
		PictureInPictureRendererRegistry.register(context -> new ScenePicture.Renderer());
		FabricLoader.getInstance().invokeEntrypoints("mru_client", ClientRegisterEvent.class, ClientRegisterEvent::onInitializeClient);
	}
}
//?}