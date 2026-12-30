package dev.imb11.sounds.dynamic;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.api.SoundDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.io.Reader;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class DynamicSounds<T> {
    public static final DynamicSounds<Item> ITEMS = new DynamicSounds<>("items", BuiltInRegistries.ITEM);
    public static final DynamicSounds<MenuType<?>> SCREENS = new DynamicSounds<>("screens", BuiltInRegistries.MENU);

    private static final Gson GSON = new Gson();

    private final String directory;
    private final Registry<T> registry;
    private final Codec<SoundDefinition<T>> codec;
    private volatile Loaded<T> loaded = new Loaded<>(Map.of(), Map.of(), Map.of());

    private DynamicSounds(String directory, Registry<T> registry) {
        this.directory = directory;
        this.registry = registry;
        this.codec = SoundDefinition.getCodec(registry.key());
    }

    void load(ResourceManager manager) {
        Map<Identifier, SoundDefinition<T>> active = new TreeMap<>();
        Map<Identifier, SoundDefinition<T>> defaults = new TreeMap<>();
        Map<Identifier, Component> resourcePacks = new HashMap<>();

        manager.listResourceStacks("sounds/" + this.directory, path -> path.getPath().endsWith(".json")).forEach((id, resources) -> {
            for (Resource resource : resources) {
                boolean fromProfile = resource.sourcePackId().equals(ProfilePack.ID);
                if (fromProfile && resourcePacks.containsKey(id)) {
                    continue;
                }
                try (Reader reader = resource.openAsReader()) {
                    SoundDefinition<T> definition = this.codec.parse(JsonOps.INSTANCE, GSON.fromJson(reader, JsonObject.class)).getOrThrow();
                    active.put(id, definition);
                    if (!fromProfile) {
                        defaults.put(id, definition);
                        Component resourcePack = findResourcePack(resource.sourcePackId());
                        if (resourcePack != null) {
                            resourcePacks.put(id, resourcePack);
                        }
                    }
                } catch (Exception e) {
                    SoundsClient.LOGGER.error("Error occurred while loading {} from {}", id, resource.sourcePackId(), e);
                }
            }
        });

        this.loaded = new Loaded<>(active, defaults, resourcePacks);
    }

    private static @Nullable Component findResourcePack(String id) {
        Pack pack = Minecraft.getInstance().getResourcePackRepository().getPack(id);
        boolean external = pack != null && (id.startsWith("file/") || pack.getPackSource() == PackSource.SERVER || pack.getPackSource() == PackSource.WORLD);
        return external ? pack.getTitle() : null;
    }

    public List<SoundDefinition<T>> getDefinitions() {
        Loaded<T> loaded = this.loaded;
        return loaded.active().entrySet().stream()
                .sorted(Comparator.comparing(entry -> !loaded.resourcePacks().containsKey(entry.getKey())))
                .map(Map.Entry::getValue)
                .filter(SoundDefinition::isEnabled)
                .toList();
    }

    public List<DynamicSoundGroup<T>> getGroups() {
        return this.loaded.active().keySet().stream().map(this::getGroup).toList();
    }

    public @Nullable DynamicSoundGroup<T> getGroup(Identifier id) {
        return this.group(id, this.loaded.active());
    }

    public @Nullable DynamicSoundGroup<T> getDefaultGroup(Identifier id) {
        return this.group(id, this.loaded.defaults());
    }

    private @Nullable DynamicSoundGroup<T> group(Identifier id, Map<Identifier, SoundDefinition<T>> definitions) {
        SoundDefinition<T> definition = definitions.get(id);
        return definition == null ? null : new DynamicSoundGroup<>(this, id, definition);
    }

    @Nullable Component getResourcePack(Identifier id) {
        return this.loaded.resourcePacks().get(id);
    }

    public DynamicSoundGroup<T> create(String name, Identifier sound) {
        return new DynamicSoundGroup<>(this, SoundGroup.idOf(this.directory, name), new SoundDefinition.Builder<>(sound, this.registry).build());
    }

    public boolean isAvailable(String name) {
        return SoundGroup.isValidName(name) && this.getGroup(SoundGroup.idOf(this.directory, name)) == null;
    }

    JsonElement encode(SoundDefinition<T> definition) {
        return this.codec.encodeStart(JsonOps.INSTANCE, definition).getOrThrow();
    }

    public String directory() {
        return this.directory;
    }

    public Registry<T> registry() {
        return this.registry;
    }

    private record Loaded<T>(Map<Identifier, SoundDefinition<T>> active, Map<Identifier, SoundDefinition<T>> defaults, Map<Identifier, Component> resourcePacks) {
    }
}
