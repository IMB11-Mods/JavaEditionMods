package dev.imb11.sounds.config;

import dev.imb11.sounds.config.utils.ConfigGroup;

import java.util.List;

public class SoundsConfig {
    private static final ModConfig MOD = new ModConfig();
    private static final List<ConfigGroup<?>> PROFILE_GROUPS = List.of(new WorldSoundsConfig(), new ChatSoundsConfig(), new EventSoundsConfig(), new UISoundsConfig());

    public static List<ConfigGroup<?>> getProfileGroups() {
        return PROFILE_GROUPS;
    }

    @SuppressWarnings("unchecked")
    public static <T extends ConfigGroup<T>> T getRaw(Class<T> clazz) {
        if (clazz == ModConfig.class) {
            return (T) MOD;
        }
        for (ConfigGroup<?> group : PROFILE_GROUPS) {
            if (group.getClass() == clazz) {
                return (T) group;
            }
        }
        throw new IllegalArgumentException("No config group found for class " + clazz.getName());
    }

    public static <T extends ConfigGroup<T>> T get(Class<T> clazz) {
        return getRaw(clazz).get();
    }

    public static <T extends ConfigGroup<T>> T getDefaults(Class<T> clazz) {
        return getRaw(clazz).getDefaults();
    }
}
