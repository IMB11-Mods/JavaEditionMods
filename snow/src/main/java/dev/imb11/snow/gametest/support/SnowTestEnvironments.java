package dev.imb11.snow.gametest.support;

//? if >=26 {
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.imb11.snow.Snow;
//?}
import dev.imb11.snow.config.SnowConfig;
import net.minecraft.server.level.ServerLevel;
//? if >=26 {
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.gamerules.GameRuleMap;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.Map;
//?} else {
/*import net.minecraft.world.level.GameRules;
*///?}

public class SnowTestEnvironments {
    //? if >=26 {
    public static final Identifier CONFIG_TYPE = Snow.id("config");
    public static final ResourceKey<TestEnvironmentDefinition<?>> SNOWFALL = key("snowfall");
    public static final ResourceKey<TestEnvironmentDefinition<?>> SNOWFALL_CAPPED = key("snowfall_capped");
    public static final ResourceKey<TestEnvironmentDefinition<?>> CANOPY_OFF = key("canopy_off");
    public static final ResourceKey<TestEnvironmentDefinition<?>> MELTING = key("melting");
    public static final ResourceKey<TestEnvironmentDefinition<?>> WARM_MELTING = key("warm_melting");
    public static final ResourceKey<TestEnvironmentDefinition<?>> HARVESTING_OFF = key("harvesting_off");
    public static final ResourceKey<TestEnvironmentDefinition<?>> SNOWLOGGING_OFF = key("snowlogging_off");

    public static final Map<ResourceKey<TestEnvironmentDefinition<?>>, TestEnvironmentDefinition<?>> ALL = Map.of(
            SNOWFALL, new TestEnvironmentDefinition.AllOf(rain(), rules(), ConfigEnvironment.DEFAULT),
            SNOWFALL_CAPPED, new TestEnvironmentDefinition.AllOf(rain(), rules(5), ConfigEnvironment.DEFAULT),
            CANOPY_OFF, new TestEnvironmentDefinition.AllOf(rain(), rules(), ConfigEnvironment.DEFAULT.withSnowUnderTrees(false)),
            MELTING, new TestEnvironmentDefinition.AllOf(rules(), ConfigEnvironment.DEFAULT),
            WARM_MELTING, new TestEnvironmentDefinition.AllOf(rules(), ConfigEnvironment.DEFAULT.withMeltInWarmBiomes(true)),
            HARVESTING_OFF, new TestEnvironmentDefinition.AllOf(rules(), ConfigEnvironment.DEFAULT.withShovelHarvesting(false)),
            SNOWLOGGING_OFF, new TestEnvironmentDefinition.AllOf(rules(), ConfigEnvironment.DEFAULT.withSnowlogging(false))
    );

    private static ResourceKey<TestEnvironmentDefinition<?>> key(String name) {
        return ResourceKey.create(Registries.TEST_ENVIRONMENT, Snow.id(name));
    }

    private static TestEnvironmentDefinition<?> rain() {
        return new TestEnvironmentDefinition.Weather(TestEnvironmentDefinition.Weather.Type.RAIN);
    }

    private static TestEnvironmentDefinition<?> rules() {
        return rules(GameRules.MAX_SNOW_ACCUMULATION_HEIGHT.defaultValue());
    }

    private static TestEnvironmentDefinition<?> rules(int maxSnowAccumulationHeight) {
        GameRuleMap rules = GameRuleMap.of();
        rules.set(GameRules.RANDOM_TICK_SPEED, 0);
        rules.set(GameRules.MAX_SNOW_ACCUMULATION_HEIGHT, maxSnowAccumulationHeight);
        return new TestEnvironmentDefinition.SetGameRules(rules);
    }
    //?} else {
    /*public static final TestEnvironment SNOWFALL = new TestEnvironment("snowfall", true, 1, ConfigEnvironment.DEFAULT);
    public static final TestEnvironment SNOWFALL_CAPPED = new TestEnvironment("snowfall_capped", true, 5, ConfigEnvironment.DEFAULT);
    public static final TestEnvironment CANOPY_OFF = new TestEnvironment("canopy_off", true, 1, ConfigEnvironment.DEFAULT.withSnowUnderTrees(false));
    public static final TestEnvironment MELTING = new TestEnvironment("melting", false, 1, ConfigEnvironment.DEFAULT);
    public static final TestEnvironment WARM_MELTING = new TestEnvironment("warm_melting", false, 1, ConfigEnvironment.DEFAULT.withMeltInWarmBiomes(true));
    public static final TestEnvironment HARVESTING_OFF = new TestEnvironment("harvesting_off", false, 1, ConfigEnvironment.DEFAULT.withShovelHarvesting(false));
    public static final TestEnvironment SNOWLOGGING_OFF = new TestEnvironment("snowlogging_off", false, 1, ConfigEnvironment.DEFAULT.withSnowlogging(false));

    public record TestEnvironment(String name, boolean rain, int maxSnowAccumulationHeight, ConfigEnvironment config) {
        public void setup(ServerLevel level) {
            level.setWeatherParameters(this.rain ? 0 : 100000, this.rain ? 100000 : 0, this.rain, false);
            level.getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(0, level.getServer());
            level.getGameRules().getRule(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT).set(this.maxSnowAccumulationHeight, level.getServer());
            this.config.setup(level);
        }
    }
    *///?}

    //~ if >=26 'boolean snowlogging) {'->'boolean snowlogging) implements TestEnvironmentDefinition<ConfigEnvironment> {'
    public record ConfigEnvironment(boolean accumulation, boolean generation, boolean snowUnderTrees, boolean gradualMelting, boolean meltInWarmBiomes, boolean shovelHarvesting, boolean snowlogging) implements TestEnvironmentDefinition<ConfigEnvironment> {
        //? if >=26 {
        public static final MapCodec<ConfigEnvironment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.BOOL.fieldOf("accumulation").forGetter(ConfigEnvironment::accumulation),
                Codec.BOOL.fieldOf("generation").forGetter(ConfigEnvironment::generation),
                Codec.BOOL.fieldOf("snow_under_trees").forGetter(ConfigEnvironment::snowUnderTrees),
                Codec.BOOL.fieldOf("gradual_melting").forGetter(ConfigEnvironment::gradualMelting),
                Codec.BOOL.fieldOf("melt_in_warm_biomes").forGetter(ConfigEnvironment::meltInWarmBiomes),
                Codec.BOOL.fieldOf("shovel_harvesting").forGetter(ConfigEnvironment::shovelHarvesting),
                Codec.BOOL.fieldOf("snowlogging").forGetter(ConfigEnvironment::snowlogging)
        ).apply(instance, ConfigEnvironment::new));
        //?}
        public static final ConfigEnvironment DEFAULT = new ConfigEnvironment(true, true, true, true, false, true, true);

        public ConfigEnvironment withSnowUnderTrees(boolean snowUnderTrees) {
            return new ConfigEnvironment(this.accumulation, this.generation, snowUnderTrees, this.gradualMelting, this.meltInWarmBiomes, this.shovelHarvesting, this.snowlogging);
        }

        public ConfigEnvironment withMeltInWarmBiomes(boolean meltInWarmBiomes) {
            return new ConfigEnvironment(this.accumulation, this.generation, this.snowUnderTrees, this.gradualMelting, meltInWarmBiomes, this.shovelHarvesting, this.snowlogging);
        }

        public ConfigEnvironment withShovelHarvesting(boolean shovelHarvesting) {
            return new ConfigEnvironment(this.accumulation, this.generation, this.snowUnderTrees, this.gradualMelting, this.meltInWarmBiomes, shovelHarvesting, this.snowlogging);
        }

        public ConfigEnvironment withSnowlogging(boolean snowlogging) {
            return new ConfigEnvironment(this.accumulation, this.generation, this.snowUnderTrees, this.gradualMelting, this.meltInWarmBiomes, this.shovelHarvesting, snowlogging);
        }

        //? if >=26
        @Override
        public ConfigEnvironment setup(ServerLevel level) {
            SnowConfig config = SnowConfig.get();
            ConfigEnvironment previous = new ConfigEnvironment(config.accumulation, config.generation, config.snowUnderTrees, config.gradualMelting, config.meltInWarmBiomes, config.shovelHarvesting, config.snowlogging);
            config.accumulation = this.accumulation;
            config.generation = this.generation;
            config.snowUnderTrees = this.snowUnderTrees;
            config.gradualMelting = this.gradualMelting;
            config.meltInWarmBiomes = this.meltInWarmBiomes;
            config.shovelHarvesting = this.shovelHarvesting;
            config.snowlogging = this.snowlogging;
            return previous;
        }

        //? if >=26 {
        @Override
        public void teardown(ServerLevel level, ConfigEnvironment previous) {
            previous.setup(level);
        }

        @Override
        public MapCodec<ConfigEnvironment> codec() {
            return CODEC;
        }
        //?}
    }
}
