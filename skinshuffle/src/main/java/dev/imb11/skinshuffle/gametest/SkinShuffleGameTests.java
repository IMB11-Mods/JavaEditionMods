package dev.imb11.skinshuffle.gametest;

import dev.imb11.skinshuffle.SkinShuffle;
import dev.yumi.mc.core.api.YumiMods;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
//? if >=26.3
/*import net.minecraft.world.level.Level;*/
import net.minecraft.world.level.block.Rotation;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public class SkinShuffleGameTests {
    private static final Identifier PLATFORM = SkinShuffle.id("gametest/platform");
    private static final ResourceKey<TestEnvironmentDefinition<?>> ENVIRONMENT = ResourceKey.create(Registries.TEST_ENVIRONMENT, SkinShuffle.id("default"));
    private static final int MAX_TICKS = 40;
    private static final int PADDING = 4;

    public static boolean enabled() {
        return YumiMods.get().isDevelopmentEnvironment();
    }

    public static List<TestDefinition> all() {
        return ServerSkinTests.all();
    }

    public static void registerInstances(BiFunction<ResourceKey<TestEnvironmentDefinition<?>>, TestEnvironmentDefinition<?>, Holder<TestEnvironmentDefinition<?>>> environments, BiConsumer<Identifier, GameTestInstance> instances) {
        Holder<TestEnvironmentDefinition<?>> environment = environments.apply(ENVIRONMENT, new TestEnvironmentDefinition.AllOf(List.of()));
        all().forEach(test -> {
            //? if >=26.3 {
            /*TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, Level.OVERWORLD, PLATFORM, MAX_TICKS, 0, true, Rotation.NONE, false, 1, 1, true, PADDING);
            *///?} else {
            TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, PLATFORM, MAX_TICKS, 0, true, Rotation.NONE, false, 1, 1, true, PADDING);
            //?}
            instances.accept(test.id(), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, test.id()), data));
        });
    }

    public record TestDefinition(String name, Consumer<GameTestHelper> function) {
        public Identifier id() {
            return SkinShuffle.id(this.name);
        }
    }
}
