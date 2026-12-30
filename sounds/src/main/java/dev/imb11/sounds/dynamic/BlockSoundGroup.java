package dev.imb11.sounds.dynamic;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import dev.imb11.sounds.api.config.TagPair;
import dev.imb11.sounds.dynamic.DynamicSoundHelper.BlockSoundType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class BlockSoundGroup extends SoundGroup {
    static final FileToIdConverter FILES = FileToIdConverter.json("sounds/blocks");

    public float volume;
    public float pitch;
    public final Map<BlockSoundType, Identifier> sounds = new EnumMap<>(BlockSoundType.class);

    BlockSoundGroup(Identifier id, TagPair pair, boolean enabled) {
        super(FILES, id, enabled, pair.getKeys());
        //~ if >=26.4 '.getVolume()' -> '.volume()'
        this.volume = pair.getGroup().volume();
        //~ if >=26.4 '.getPitch()' -> '.pitch()'
        this.pitch = pair.getGroup().pitch();
        for (BlockSoundType type : BlockSoundType.values()) {
            this.sounds.put(type, type.getTransformer().apply(pair.getGroup()));
        }
    }

    public static BlockSoundGroup create(String name) {
        return new BlockSoundGroup(idOf(FILES, name), TagPair.Builder.create().build(), true);
    }

    public static boolean isAvailable(String name) {
        return isValidName(name) && TagPairHelper.getGroup(idOf(FILES, name)) == null;
    }

    @Override
    public @Nullable BlockSoundGroup saved() {
        return TagPairHelper.getGroup(this.id());
    }

    @Override
    public @Nullable BlockSoundGroup defaults() {
        return TagPairHelper.getDefaultGroup(this.id());
    }

    @Override
    protected JsonElement toJson() {
        TagPair.Builder builder = TagPair.Builder.create().enabled(this.enabled).group(
                this.volume,
                this.pitch,
                this.event(BlockSoundType.BREAK),
                this.event(BlockSoundType.STEP),
                this.event(BlockSoundType.PLACE),
                this.event(BlockSoundType.HIT),
                this.event(BlockSoundType.FALL)
        );
        this.keys.forEach(key -> builder.addKey(parseKey(Registries.BLOCK, key)));
        return TagPair.CODEC.encodeStart(JsonOps.INSTANCE, builder.build()).getOrThrow();
    }

    private SoundEvent event(BlockSoundType type) {
        return SoundEvent.createVariableRangeEvent(this.sounds.get(type));
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof BlockSoundGroup group
                && this.id().equals(group.id())
                && this.enabled == group.enabled
                && this.volume == group.volume
                && this.pitch == group.pitch
                && this.sounds.equals(group.sounds)
                && this.keys.equals(group.keys);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id(), this.enabled, this.volume, this.pitch, this.sounds, this.keys);
    }
}
