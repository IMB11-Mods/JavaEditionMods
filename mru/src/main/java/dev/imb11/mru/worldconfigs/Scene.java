package dev.imb11.mru.worldconfigs;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

record Scene(SceneDefinition definition, SceneVolume volume, List<BoundingBox> sections) {
    private static final Logger LOGGER = LoggerFactory.getLogger("MRU");

    private record Cell(Vec3i pos, int state) {
        static final Codec<Cell> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Vec3i.CODEC.fieldOf("pos").forGetter(Cell::pos),
            Codec.INT.fieldOf("state").forGetter(Cell::state)
        ).apply(instance, Cell::new));
    }

    private record Structure(Vec3i size, List<BlockState> palette, List<Cell> blocks) {
        static final Codec<Structure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Vec3i.CODEC.fieldOf("size").forGetter(Structure::size),
            BlockState.CODEC.orElse(error -> {
                LOGGER.warn("Using air for an unknown block in a config scene: {}", error);
            }, Blocks.AIR.defaultBlockState()).listOf().fieldOf("palette").forGetter(Structure::palette),
            Cell.CODEC.listOf().fieldOf("blocks").forGetter(Structure::blocks)
        ).apply(instance, Structure::new));
    }

    static CompletableFuture<Scene> load(WorldConfig config) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                SceneDefinition definition = readDefinition(config);
                SceneVolume volume = readVolume(config, definition.environment());
                Vec3 look = definition.camera().look();
                List<BoundingBox> sections = volume.sections().stream()
                    .sorted(Comparator.comparingDouble(box -> -look.dot(new Vec3(box.minX(), box.minY(), box.minZ()))))
                    .toList();
                return new Scene(definition, volume, sections);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }, Util.backgroundExecutor());
    }

    private static SceneDefinition readDefinition(WorldConfig config) throws IOException {
        SceneDefinition definition;
        try (Reader reader = Minecraft.getInstance().getResourceManager().openAsReader(file(config.scene, ".json"))) {
            definition = SceneDefinition.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                .getOrThrow(error -> new IllegalStateException("Config scene " + config.scene + " is invalid: " + error));
        }
        List<String> buttons = config.zones.stream().map(WorldConfig.Zone::id).toList();
        Set<String> zones = definition.zones().keySet();
        require(config, "zone", buttons, zones);
        require(config, "button for zone", zones, buttons);
        require(config, "zone", definition.actors().values().stream().map(SceneDefinition.ActorSpot::zone).toList(), zones);
        require(config, "actor", config.actors.keySet(), definition.actors().keySet());
        return definition;
    }

    private static void require(WorldConfig config, String kind, Collection<String> ids, Collection<String> known) {
        for (String id : ids) {
            if (!known.contains(id)) {
                throw new IllegalStateException("Config scene " + config.scene + " has no " + kind + " '" + id + "', only " + known);
            }
        }
    }

    private static SceneVolume readVolume(WorldConfig config, SceneDefinition.Environment environment) throws IOException {
        Minecraft minecraft = Minecraft.getInstance();
        CompoundTag tag;
        try (InputStream stream = minecraft.getResourceManager().open(file(config.scene, ".nbt"))) {
            tag = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
        }
        tag = DataFixTypes.STRUCTURE.updateToCurrentVersion(minecraft.getFixerUpper(), tag, NbtUtils.getDataVersion(tag, -1));
        Structure structure = Structure.CODEC.parse(NbtOps.INSTANCE, tag)
            .getOrThrow(error -> new IllegalStateException("The structure of config scene " + config.scene + " is invalid: " + error));

        Vec3i size = structure.size();
        BlockState[] states = new BlockState[size.getX() * size.getY() * size.getZ()];
        Arrays.fill(states, Blocks.AIR.defaultBlockState());
        for (Cell cell : structure.blocks()) {
            states[SceneVolume.index(size, cell.pos())] = structure.palette().get(cell.state());
        }
        return new SceneVolume(size, states, environment);
    }

    private static Identifier file(Identifier id, String extension) {
        return id.withPath(path -> "worldconfigs/" + path + extension);
    }

    void backToFront(BoundingBox box, Consumer<BlockPos> visitor) {
        Vec3 look = definition.camera().look();
        for (int y = 0; y < box.getYSpan(); y++) {
            for (int z = 0; z < box.getZSpan(); z++) {
                for (int x = 0; x < box.getXSpan(); x++) {
                    visitor.accept(new BlockPos(
                        look.x > 0 ? box.maxX() - x : box.minX() + x,
                        look.y > 0 ? box.maxY() - y : box.minY() + y,
                        look.z > 0 ? box.maxZ() - z : box.minZ() + z
                    ));
                }
            }
        }
    }
}
