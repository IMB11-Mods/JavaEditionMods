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
import java.util.Map;
import java.util.Objects;

public class BlockSoundGroup {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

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
        Path file = packDirectory.resolve(PackType.CLIENT_RESOURCES.getDirectory()).resolve(this.id.getNamespace()).resolve(this.id.getPath());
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
