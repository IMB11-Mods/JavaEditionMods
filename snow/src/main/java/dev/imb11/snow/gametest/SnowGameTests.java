package dev.imb11.snow.gametest;

import cc.cassian.mru.Platform;
import dev.imb11.snow.Snow;
import dev.imb11.snow.compat.SeasonCompat;
import dev.imb11.snow.gametest.support.SnowTestEnvironments;
//? if >=26 {
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
//?} else {
/*import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
*///?}
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Rotation;
//? if >=26.3 {
import net.minecraft.world.level.Level;
//?}

//? if >=26 {
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
//?} else {
/*import java.util.Collection;
*///?}
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class SnowGameTests {
    //? if >=26
    private static final int PADDING = 4;
    private static final List<TestDefinition> TESTS = Stream.of(AccumulationTests.all(), GenerationTests.all(), CanopyTests.all(), MeltingTests.all(), HarvestingTests.all(), SnowloggingTests.all(), SeasonCompat.LOADED ? SeasonTests.all() : List.<TestDefinition>of())
            .flatMap(List::stream)
            .toList();

    public static boolean enabled() {
        return Platform.INSTANCE.isDeveloperEnvironment();
    }

    public static List<TestDefinition> all() {
        return TESTS;
    }

    //? if >=26 {
    public static void registerInstances(BiFunction<ResourceKey<TestEnvironmentDefinition<?>>, TestEnvironmentDefinition<?>, Holder<TestEnvironmentDefinition<?>>> environments, BiConsumer<Identifier, GameTestInstance> instances) {
        Map<ResourceKey<TestEnvironmentDefinition<?>>, Holder<TestEnvironmentDefinition<?>>> holders = new HashMap<>();
        SnowTestEnvironments.ALL.forEach((key, environment) -> holders.put(key, environments.apply(key, environment)));
        TESTS.forEach(test -> instances.accept(test.id(), test.instance(holders.get(test.environment()))));
    }
    //?} else {
    /*@GameTestGenerator
    public static Collection<TestFunction> functions() {
        return TESTS.stream().map(TestDefinition::testFunction).toList();
    }
    *///?}

    //~ if >=26 'SnowTestEnvironments.TestEnvironment environment'->'ResourceKey<TestEnvironmentDefinition<?>> environment'
    public record TestDefinition(Identifier id, ResourceKey<TestEnvironmentDefinition<?>> environment, Identifier structure, int maxTicks, Consumer<GameTestHelper> function) {
        //~ if >=26 'SnowTestEnvironments.TestEnvironment environment'->'ResourceKey<TestEnvironmentDefinition<?>> environment'
        public TestDefinition(String name, ResourceKey<TestEnvironmentDefinition<?>> environment, Identifier structure, int maxTicks, Consumer<GameTestHelper> function) {
            this(Snow.id(name), environment, structure, maxTicks, function);
        }

        //? if >=26 {
        public GameTestInstance instance(Holder<TestEnvironmentDefinition<?>> environment) {
            //? if >=26.3 {
            TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, Level.OVERWORLD, this.structure, this.maxTicks, 0, true, Rotation.NONE, false, 1, 1, true, PADDING);
            //?} else {
            /*TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, this.structure, this.maxTicks, 0, true, Rotation.NONE, false, 1, 1, true, PADDING);
            *///?}
            return new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, this.id), data);
        }
        //?} else {
        /*public TestFunction testFunction() {
            return new TestFunction(this.environment.name(), this.id.toString(), this.structure.toString(), Rotation.NONE, this.maxTicks, 0, true, false, 1, 1, true, helper -> {
                this.environment.setup(helper.getLevel());
                this.function.accept(helper);
            });
        }
        *///?}
    }
}
