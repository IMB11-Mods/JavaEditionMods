package dev.imb11.sounds.config.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.imb11.sounds.api.config.DynamicConfiguredSound;
import dev.imb11.sounds.api.config.adapters.ConfiguredSoundTypeAdapter;
import dev.imb11.sounds.api.config.adapters.DynamicConfiguredSoundTypeAdapter;
import dev.imb11.sounds.config.adapters.HotbarConfiguredSoundTypeAdapter;
import dev.imb11.sounds.config.adapters.InventoryConfiguredSoundTypeAdapter;
import dev.imb11.sounds.sound.HotbarDynamicConfiguredSound;
import dev.imb11.sounds.sound.InventoryDynamicConfiguredSound;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.ConfigField;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class ConfigGroup<T extends ConfigGroup<T>> {
    private static final Gson GSON = registerAdapters(new GsonBuilder().setPrettyPrinting().disableHtmlEscaping()).create();

    private final Class<T> clazz;
    private volatile ConfigClassHandler<T> handler;
    private JsonObject saved;

    protected ConfigGroup(Class<T> clazz) {
        this.clazz = clazz;
    }

    private static GsonBuilder registerAdapters(GsonBuilder gson) {
        return gson
                .registerTypeAdapter(ConfiguredSound.class, new ConfiguredSoundTypeAdapter())
                .registerTypeAdapter(DynamicConfiguredSound.class, new DynamicConfiguredSoundTypeAdapter())
                .registerTypeAdapter(HotbarDynamicConfiguredSound.class, new HotbarConfiguredSoundTypeAdapter())
                .registerTypeAdapter(InventoryDynamicConfiguredSound.class, new InventoryConfiguredSoundTypeAdapter());
    }

    public void load(@Nullable Path directory) {
        Path file = directory == null ? Path.of(this.getID() + ".json") : this.file(directory);
        ConfigClassHandler<T> loaded = ConfigClassHandler.createBuilder(this.clazz)
                .id(SoundsClient.id(this.getID()))
                .serializer(config -> GsonConfigSerializerBuilder.create(config)
                        .setPath(file)
                        .appendGsonBuilder(ConfigGroup::registerAdapters)
                        .build())
                .build();
        if (directory != null && Files.exists(file)) {
            loaded.load();
        }
        this.handler = loaded;
        this.markSaved();
    }

    public void markSaved() {
        this.saved = this.toJson();
    }

    public void save(Path directory) {
        JsonObject json = this.toJson();
        try {
            Files.createDirectories(directory);
            Files.writeString(this.file(directory), GSON.toJson(json));
            this.saved = json;
        } catch (IOException e) {
            SoundsClient.LOGGER.error("Failed to save {}", this.file(directory), e);
        }
    }

    public boolean isChanged() {
        return !this.toJson().equals(this.saved);
    }

    public Path file(Path directory) {
        return directory.resolve(this.getID() + ".json");
    }

    private JsonObject toJson() {
        JsonObject json = new JsonObject();
        for (ConfigField<?> field : this.handler.fields()) {
            field.serial().ifPresent(serial -> json.add(serial.serialName(), GSON.toJsonTree(field.access().get(), field.access().type())));
        }
        return json;
    }

    public T get() {
        return this.handler.instance();
    }

    public T getDefaults() {
        return this.handler.defaults();
    }

    public abstract String getID();
}
