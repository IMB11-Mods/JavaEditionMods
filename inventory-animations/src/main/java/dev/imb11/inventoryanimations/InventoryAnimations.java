package dev.imb11.inventoryanimations;

import dev.imb11.inventoryanimations.compat.InventoryAnimationsCompat;
import dev.imb11.inventoryanimations.config.InventoryAnimationsConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InventoryAnimations {
	public static final String MOD_ID = "inventory_animations";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static boolean areBackgroundModsPresent() {
		return InventoryAnimationsCompat.isLoaded("inventoryblur") || InventoryAnimationsCompat.isLoaded("blurplus");
	}

	public static void initialize() {
		InventoryAnimationsConfig.load();
	}
}
