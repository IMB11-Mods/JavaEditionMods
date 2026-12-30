package dev.imb11.sounds.dynamic;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Either;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.api.TagList;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public abstract class SoundGroup {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_-]([A-Za-z0-9 _-]*[A-Za-z0-9_-])?");

    private final String directory;
    private final Identifier id;
    public boolean enabled;
    public List<String> keys;

    protected SoundGroup(String directory, Identifier id, boolean enabled, TagList<?> keys) {
        this.directory = directory;
        this.id = id;
        this.enabled = enabled;
        this.keys = keys.getInternalList().stream()
                //~ if >=26 'key.location()' -> 'key.identifier()'
                .map(either -> either.map(key -> key.identifier().toString(), tag -> "#" + tag.location()))
                .toList();
    }

    protected static boolean isValidName(String name) {
        return VALID_NAME.matcher(name).matches();
    }

    protected static Identifier idOf(String directory, String name) {
        return Identifier.withDefaultNamespace(path(directory) + name.toLowerCase(Locale.ROOT).replace(' ', '_') + ".json");
    }

    private static String path(String directory) {
        return "sounds/" + directory + "/";
    }

    protected static <T> Either<ResourceKey<T>, TagKey<T>> parseKey(ResourceKey<? extends Registry<T>> registry, String key) {
        return key.startsWith("#")
                ? Either.right(TagKey.create(registry, Identifier.parse(key.substring(1))))
                : Either.left(ResourceKey.create(registry, Identifier.parse(key)));
    }

    public abstract @Nullable SoundGroup saved();

    public abstract @Nullable SoundGroup defaults();

    public @Nullable Component resourcePack() {
        return null;
    }

    protected abstract JsonElement toJson();

    public Identifier id() {
        return this.id;
    }

    public String name() {
        return this.id.getPath().substring(path(this.directory).length(), this.id.getPath().length() - ".json".length());
    }

    public boolean isCustom() {
        return this.defaults() == null;
    }

    public boolean isChanged() {
        return !this.equals(this.saved());
    }

    public void save(Path packDirectory) {
        Path file = this.file(packDirectory);
        try {
            if (this.equals(this.defaults())) {
                Files.deleteIfExists(file);
            } else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, GSON.toJson(this.toJson()));
            }
        } catch (IOException e) {
            SoundsClient.LOGGER.error("Failed to save sounds to {}", file, e);
        }
    }

    public void delete(Path packDirectory) {
        Path file = this.file(packDirectory);
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            SoundsClient.LOGGER.error("Failed to delete sounds at {}", file, e);
        }
    }

    private Path file(Path packDirectory) {
        return packDirectory.resolve(PackType.CLIENT_RESOURCES.getDirectory()).resolve(this.id.getNamespace()).resolve(this.id.getPath());
    }
}
