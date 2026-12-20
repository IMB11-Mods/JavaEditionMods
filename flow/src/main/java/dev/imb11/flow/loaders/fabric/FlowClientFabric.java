/*? if fabric {*/
package dev.imb11.flow.loaders.fabric;

import dev.imb11.flow.Flow;
import net.fabricmc.api.ClientModInitializer;

public class FlowClientFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		Flow.initialize();
	}
}
/*?}*/
