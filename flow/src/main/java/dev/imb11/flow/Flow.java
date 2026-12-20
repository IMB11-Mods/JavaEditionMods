package dev.imb11.flow;

import dev.imb11.flow.compat.FlowCompat;
import dev.imb11.flow.config.FlowConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Flow {
	public static final String MOD_ID = "flow";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static boolean areBackgroundModsPresent() {
		return FlowCompat.isLoaded("inventoryblur") || FlowCompat.isLoaded("blurplus");
	}

	public static void initialize() {
		FlowConfig.load();
	}
}
