//? neoforge {
/*package dev.imb11.skinshuffle.gametest.neoforge;

import dev.imb11.skinshuffle.SkinShuffle;
import dev.imb11.skinshuffle.gametest.SkinShuffleGameTests;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = SkinShuffle.MOD_ID)
public class NeoForgeGameTestRegistration {
	@SubscribeEvent
	public static void registerFunctions(RegisterEvent event) {
		if (!SkinShuffleGameTests.enabled()) return;
		event.register(Registries.TEST_FUNCTION, helper -> SkinShuffleGameTests.all().forEach(test -> helper.register(test.id(), test.function())));
	}

	@SubscribeEvent
	public static void registerTests(RegisterGameTestsEvent event) {
		if (!SkinShuffleGameTests.enabled()) return;
		SkinShuffleGameTests.registerInstances((key, environment) -> event.registerEnvironment(key.identifier(), environment), (id, instance) -> event.registerTest(id, instance));
	}
}
*///?}
