package dev.imb11.sounds.config;

import dev.imb11.mru.LoaderUtils;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.config.utils.ConfigGroup;
import dev.imb11.sounds.dynamic.BlockSoundGroup;
import dev.imb11.sounds.dynamic.SoundsReloadListener;
import dev.imb11.sounds.dynamic.TagPairHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Profiles {
    public static final String MINIMAL = "minimal";
    public static final String RECOMMENDED = "recommended";

    private static final Path ROOT = LoaderUtils.getConfigFolder("sounds").resolve("sounds");
    private static final Path DIRECTORY = ROOT.resolve("profiles");
    private static final Pattern VALID_NAME = Pattern.compile("[\\p{L}\\p{N}_'()-]([\\p{L}\\p{N} _'()-]{0,30}[\\p{L}\\p{N}_'()-])?");

    private static boolean legacy;

    public static void load() {
        ModConfig modConfig = SoundsConfig.getRaw(ModConfig.class);
        modConfig.load(ROOT);

        String profile = modConfig.get().profile;
        legacy = profile.isEmpty() && SoundsConfig.getProfileGroups().stream().anyMatch(group -> Files.exists(group.file(ROOT)));
        if (!profile.isEmpty() && !list().contains(profile)) {
            SoundsClient.LOGGER.warn("Profile '{}' does not exist, using the recommended profile.", profile);
            modConfig.get().profile = RECOMMENDED;
        }

        loadGroups();
        if (legacy && !modConfig.get().promptForProfile) {
            keepLegacy();
        }
    }

    private static void loadGroups() {
        Path directory = directory();
        SoundsConfig.getProfileGroups().forEach(group -> group.load(directory));
        if (active().equals(MINIMAL)) {
            WorldSoundsConfig world = SoundsConfig.getRaw(WorldSoundsConfig.class);
            world.get().disableBlocksEntirely = true;
            world.markSaved();
        }
    }

    public static String active() {
        String profile = SoundsConfig.get(ModConfig.class).profile;
        return profile.isEmpty() ? RECOMMENDED : profile;
    }

    public static boolean isActive(String profile) {
        return !legacy && active().equals(profile);
    }

    public static boolean isPreset(String profile) {
        return profile.equals(MINIMAL) || profile.equals(RECOMMENDED);
    }

    public static boolean isLegacy() {
        return legacy;
    }

    public static boolean shouldPromptOnLaunch() {
        ModConfig modConfig = SoundsConfig.get(ModConfig.class);
        return modConfig.profile.isEmpty() && modConfig.promptForProfile && !legacy;
    }

    public static Component name(String profile) {
        return isPreset(profile) ? Component.translatable("sounds.profile." + profile) : Component.literal(profile);
    }

    public static Component description(String profile) {
        return Component.translatable("sounds.profile." + (isPreset(profile) ? profile : "custom") + ".description");
    }

    public static List<String> list() {
        List<String> profiles = new ArrayList<>(List.of(MINIMAL, RECOMMENDED));
        if (Files.isDirectory(DIRECTORY)) {
            try (Stream<Path> directories = Files.list(DIRECTORY)) {
                directories.filter(Files::isDirectory)
                        .map(path -> path.getFileName().toString())
                        .filter(name -> VALID_NAME.matcher(name).matches())
                        .sorted(String.CASE_INSENSITIVE_ORDER)
                        .forEach(profiles::add);
            } catch (IOException e) {
                SoundsClient.LOGGER.error("Failed to list profiles", e);
            }
        }
        return profiles;
    }

    public static boolean isAvailable(String name) {
        return VALID_NAME.matcher(name).matches() && list().stream().noneMatch(name::equalsIgnoreCase);
    }

    public static String nextName() {
        int number = 1;
        while (!isAvailable("Custom Profile " + number)) {
            number++;
        }
        return "Custom Profile " + number;
    }

    private static @Nullable Path directory() {
        if (legacy) {
            return ROOT;
        }
        return isPreset(active()) ? null : DIRECTORY.resolve(active());
    }

    public static @Nullable Path packDirectory() {
        return legacy ? null : directory();
    }

    public static void use(String profile) {
        legacy = false;
        ModConfig modConfig = SoundsConfig.getRaw(ModConfig.class);
        modConfig.get().profile = profile;
        modConfig.save(ROOT);
        loadGroups();
        reloadBlocks();
    }

    public static void create(String name) {
        Path directory = DIRECTORY.resolve(name);
        Path blocks = packDirectory();
        SoundsConfig.getProfileGroups().forEach(group -> group.save(directory));
        if (blocks != null && Files.isDirectory(blocks.resolve("assets"))) {
            try {
                FileUtils.copyDirectory(blocks.resolve("assets").toFile(), directory.resolve("assets").toFile());
            } catch (IOException e) {
                SoundsClient.LOGGER.error("Failed to copy block sounds to profile '{}'", name, e);
            }
        }
    }

    public static void keepLegacy() {
        String name = nextName();
        create(name);
        legacy = false;
        ModConfig modConfig = SoundsConfig.getRaw(ModConfig.class);
        modConfig.get().profile = name;
        modConfig.save(ROOT);
    }

    public static void delete(String name) {
        if (isPreset(name)) {
            return;
        }
        if (isActive(name)) {
            use(RECOMMENDED);
        }
        try {
            FileUtils.deleteDirectory(DIRECTORY.resolve(name).toFile());
        } catch (IOException e) {
            SoundsClient.LOGGER.error("Failed to delete profile '{}'", name, e);
        }
    }

    public static void save(Collection<BlockSoundGroup> blockGroups) {
        ModConfig modConfig = SoundsConfig.getRaw(ModConfig.class);
        List<BlockSoundGroup> changedBlocks = blockGroups.stream().filter(group -> !group.equals(TagPairHelper.getGroup(group.id()))).toList();
        if (!changedBlocks.isEmpty() || SoundsConfig.getProfileGroups().stream().anyMatch(ConfigGroup::isChanged)) {
            if (isPreset(active())) {
                modConfig.get().profile = nextName();
            }
            Path directory = directory();
            SoundsConfig.getProfileGroups().forEach(group -> group.save(directory));
            changedBlocks.forEach(group -> group.save(directory));
            reloadBlocks();
        }
        modConfig.save(ROOT);
    }

    public static void deleteGroup(BlockSoundGroup group) {
        Path directory = packDirectory();
        if (directory != null) {
            group.delete(directory);
            reloadBlocks();
        }
    }

    public static void saveCurrent() {
        Path directory = directory();
        for (ConfigGroup<?> group : SoundsConfig.getProfileGroups()) {
            if (directory == null) {
                group.markSaved();
            } else if (group.isChanged()) {
                group.save(directory);
            }
        }
        ModConfig modConfig = SoundsConfig.getRaw(ModConfig.class);
        if (modConfig.isChanged()) {
            modConfig.save(ROOT);
        }
    }

    private static void reloadBlocks() {
        SoundsReloadListener.loadBlockSounds(Minecraft.getInstance().getResourceManager());
        TagPairHelper.buildCache();
    }
}
