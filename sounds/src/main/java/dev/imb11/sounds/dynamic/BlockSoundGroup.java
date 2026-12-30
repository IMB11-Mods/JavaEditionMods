package dev.imb11.sounds.dynamic;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.JsonOps;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.api.config.TagPair;
import dev.imb11.sounds.dynamic.DynamicSoundHelper.BlockSoundType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

public class BlockSoundGroup {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_-]([A-Za-z0-9 _-]*[A-Za-z0-9_-])?");

    private final Identifier id;
    public boolean enabled;
    public float volume;
    public float pitch;
    public final Map<BlockSoundType, Identifier> sounds = new EnumMap<>(BlockSoundType.class);
    public List<String> blocks;

    BlockSoundGroup(Identifier id, TagPair pair, boolean enabled) {
        this.id = id;
        this.enabled = enabled;
        //~ if >=26.4 '.getVolume()' -> '.volume()'
        this.volume = pair.getGroup().volume();
        //~ if >=26.4 '.getPitch()' -> '.pitch()'
        this.pitch = pair.getGroup().pitch();
        for (BlockSoundType type : BlockSoundType.values()) {
            this.sounds.put(type, type.getTransformer().apply(pair.getGroup()));
        }
        this.blocks = pair.getKeys().getInternalList().stream()
                //~ if >=26 'key.location()' -> 'key.identifier()'
                .map(either -> either.map(key -> key.identifier().toString(), tag -> "#" + tag.location()))
                .toList();
    }

    public static BlockSoundGroup create(String name) {
        return new BlockSoundGroup(idOf(name), TagPair.Builder.create().build(), true);
    }

    public static boolean isAvailable(String name) {
        return VALID_NAME.matcher(name).matches() && TagPairHelper.getGroup(idOf(name)) == null;
    }

    private static Identifier idOf(String name) {
        return Identifier.withDefaultNamespace("sounds/blocks/" + name.toLowerCase(Locale.ROOT).replace(' ', '_') + ".json");
    }

    public Identifier id() {
        return this.id;
    }

    public String name() {
        return this.id.getPath().substring("sounds/blocks/".length(), this.id.getPath().length() - ".json".length());
    }

    private TagPair toTagPair() {
        TagPair.Builder builder = TagPair.Builder.create().enabled(this.enabled).group(
                this.volume,
                this.pitch,
                this.event(BlockSoundType.BREAK),
                this.event(BlockSoundType.STEP),
                this.event(BlockSoundType.PLACE),
                this.event(BlockSoundType.HIT),
                this.event(BlockSoundType.FALL)
        );
        for (String block : this.blocks) {
            builder.addKey(block.startsWith("#")
                    ? Either.right(TagKey.create(Registries.BLOCK, Identifier.parse(block.substring(1))))
                    : Either.left(ResourceKey.create(Registries.BLOCK, Identifier.parse(block))));
        }
        return builder.build();
    }

    private SoundEvent event(BlockSoundType type) {
        return SoundEvent.createVariableRangeEvent(this.sounds.get(type));
    }

    public void save(Path packDirectory) {
        Path file = this.file(packDirectory);
        try {
            if (this.equals(TagPairHelper.getDefaultGroup(this.id))) {
                Files.deleteIfExists(file);
            } else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, GSON.toJson(TagPair.CODEC.encodeStart(JsonOps.INSTANCE, this.toTagPair()).getOrThrow()));
            }
        } catch (IOException e) {
            SoundsClient.LOGGER.error("Failed to save block sounds to {}", file, e);
        }
    }

    public void delete(Path packDirectory) {
        Path file = this.file(packDirectory);
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            SoundsClient.LOGGER.error("Failed to delete block sounds at {}", file, e);
        }
    }

    private Path file(Path packDirectory) {
        return packDirectory.resolve(PackType.CLIENT_RESOURCES.getDirectory()).resolve(this.id.getNamespace()).resolve(this.id.getPath());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof BlockSoundGroup group
                && this.id.equals(group.id)
                && this.enabled == group.enabled
                && this.volume == group.volume
                && this.pitch == group.pitch
                && this.sounds.equals(group.sounds)
                && this.blocks.equals(group.blocks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.enabled, this.volume, this.pitch, this.sounds, this.blocks);
    }
}
