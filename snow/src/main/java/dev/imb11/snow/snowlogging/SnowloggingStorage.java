package dev.imb11.snow.snowlogging;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
//? if <26 {
/*import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.LevelHeightAccessor;
*///?}
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
//? if >=26 {
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
//?}
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SnowloggingStorage {
    public static final String TAG = "snow:snowlogged_layers";
    private static final Codec<List<Layers>> CODEC = Layers.CODEC.listOf();

    //? if >=26 {
    public static List<Layers> store(ChunkAccess chunk, SerializableChunkData data) {
        List<Layers> layers = new ArrayList<>();
        for (Map.Entry<BlockPos, BlockState> entry : SnowloggingAttachment.get(chunk).plants().entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState snow = chunk.getBlockState(pos);
            LevelChunkSection section = section(data, pos);
            if (!snow.is(Blocks.SNOW) || section == null) {
                continue;
            }

            setBlockState(section, pos, entry.getValue());
            layers.add(new Layers(pos, snow.getValue(SnowLayerBlock.LAYERS)));
        }

        return layers;
    }

    public static void restore(SerializableChunkData data, List<Layers> layers) {
    //?} else {
    /*public static LevelChunkSection[] store(ChunkAccess chunk, LevelChunkSection[] live, List<Layers> layers) {
        LevelChunkSection[] sections = live.clone();
        for (Map.Entry<BlockPos, BlockState> entry : SnowloggingAttachment.get(chunk).plants().entrySet()) {
            BlockPos pos = entry.getKey();
            BlockState snow = chunk.getBlockState(pos);
            if (!snow.is(Blocks.SNOW)) {
                continue;
            }

            int index = chunk.getSectionIndex(pos.getY());
            if (sections[index] == live[index]) {
                sections[index] = new LevelChunkSection(live[index].getStates().copy(), live[index].getBiomes());
            }

            setBlockState(sections[index], pos, entry.getValue());
            layers.add(new Layers(pos, snow.getValue(SnowLayerBlock.LAYERS)));
        }

        return sections;
    }

    public static void restore(LevelHeightAccessor level, LevelChunkSection[] sections, List<Layers> layers) {
    *///?}
        Set<LevelChunkSection> changed = new HashSet<>();
        for (Layers entry : layers) {
            //~ if >=26 'section(level, sections, entry.pos())'->'section(data, entry.pos())'
            LevelChunkSection section = section(data, entry.pos());
            if (section != null && getBlockState(section, entry.pos()).is(Snowlogging.SNOWLOGGABLE)) {
                setBlockState(section, entry.pos(), Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, entry.layers()));
                changed.add(section);
            }
        }

        changed.forEach(LevelChunkSection::recalcBlockCounts);
    }

    public static void write(CompoundTag tag, List<Layers> layers) {
        if (!layers.isEmpty()) {
            //~ if >=26 'tag.put(TAG, CODEC.encodeStart(NbtOps.INSTANCE, layers).getOrThrow())'->'tag.store(TAG, CODEC, layers)'
            tag.store(TAG, CODEC, layers);
        }
    }

    public static List<Layers> read(CompoundTag tag) {
        //~ if >=26 'tag.contains(TAG) ? CODEC.parse(NbtOps.INSTANCE, tag.get(TAG)).result().orElse(List.of()) : List.of()'->'tag.read(TAG, CODEC).orElse(List.of())'
        return tag.read(TAG, CODEC).orElse(List.of());
    }

    //? if >=26 {
    private static @Nullable LevelChunkSection section(SerializableChunkData data, BlockPos pos) {
        int sectionY = SectionPos.blockToSectionCoord(pos.getY());
        for (SerializableChunkData.SectionData section : data.sectionData()) {
            if (section.y() == sectionY) {
                return section.chunkSection();
            }
        }

        return null;
    }
    //?} else {
    /*private static @Nullable LevelChunkSection section(LevelHeightAccessor level, LevelChunkSection[] sections, BlockPos pos) {
        return level.isOutsideBuildHeight(pos) ? null : sections[level.getSectionIndex(pos.getY())];
    }
    *///?}

    private static BlockState getBlockState(LevelChunkSection section, BlockPos pos) {
        return section.getBlockState(SectionPos.sectionRelative(pos.getX()), SectionPos.sectionRelative(pos.getY()), SectionPos.sectionRelative(pos.getZ()));
    }

    private static void setBlockState(LevelChunkSection section, BlockPos pos, BlockState state) {
        section.getStates().getAndSetUnchecked(SectionPos.sectionRelative(pos.getX()), SectionPos.sectionRelative(pos.getY()), SectionPos.sectionRelative(pos.getZ()), state);
    }

    public record Layers(BlockPos pos, int layers) {
        private static final Codec<Layers> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Layers::pos),
                Codec.intRange(1, SnowLayerBlock.MAX_HEIGHT).fieldOf("layers").forGetter(Layers::layers)
        ).apply(instance, Layers::new));
    }
}
