//? fabric {
package dev.imb11.skinshuffle.gametest.fabric;

import dev.imb11.skinshuffle.gametest.SkinShuffleGameTests;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;

public class FabricGameTestRegistration {
    public static void register() {
        SkinShuffleGameTests.all().forEach(test -> Registry.register(BuiltInRegistries.TEST_FUNCTION, test.id(), test.function()));

        DynamicRegistrySetupCallback.EVENT.register(view -> view.<GameTestInstance>getOptional(Registries.TEST_INSTANCE).ifPresent(instances -> {
            Registry<TestEnvironmentDefinition<?>> environments = view.<TestEnvironmentDefinition<?>>getOptional(Registries.TEST_ENVIRONMENT).orElseThrow();
            SkinShuffleGameTests.registerInstances((key, environment) -> Registry.registerForHolder(environments, key, environment), (id, instance) -> Registry.register(instances, id, instance));
        }));
    }
}
//?}
