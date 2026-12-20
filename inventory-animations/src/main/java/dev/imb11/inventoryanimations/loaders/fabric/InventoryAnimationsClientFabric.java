/*? if fabric {*/
package dev.imb11.inventoryanimations.loaders.fabric;

import dev.imb11.inventoryanimations.InventoryAnimations;
import net.fabricmc.api.ClientModInitializer;

public class InventoryAnimationsClientFabric implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		InventoryAnimations.initialize();
	}
}
/*?}*/
