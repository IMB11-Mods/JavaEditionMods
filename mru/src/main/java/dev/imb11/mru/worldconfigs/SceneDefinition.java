package dev.imb11.mru.worldconfigs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.Optional;

record SceneDefinition(Camera camera, Environment environment, Map<String, Area> zones, Map<String, ActorSpot> actors) {
    private static final Codec<Integer> COLOR = TextColor.CODEC.xmap(TextColor::getValue, TextColor::fromRgb);
    private static final Codec<BoundingBox> BOX = Codec.INT.listOf(6, 6).xmap(
        c -> BoundingBox.fromCorners(new BlockPos(c.get(0), c.get(1), c.get(2)), new BlockPos(c.get(3), c.get(4), c.get(5))),
        b -> List.of(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ())
    );
    private static final Codec<Map<Block, BlockItemStateProperties>> HOVER = Codec.unboundedMap(BuiltInRegistries.BLOCK.byNameCodec(), BlockItemStateProperties.CODEC).validate(SceneDefinition::checkHover);

    static final Codec<SceneDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Camera.CODEC.fieldOf("camera").forGetter(SceneDefinition::camera),
        Environment.CODEC.fieldOf("environment").forGetter(SceneDefinition::environment),
        Codec.unboundedMap(Codec.STRING, Area.CODEC).fieldOf("zones").forGetter(SceneDefinition::zones),
        Codec.unboundedMap(Codec.STRING, ActorSpot.CODEC).optionalFieldOf("actors", Map.of()).forGetter(SceneDefinition::actors)
    ).apply(instance, SceneDefinition::new));

    private static DataResult<Map<Block, BlockItemStateProperties>> checkHover(Map<Block, BlockItemStateProperties> hover) {
        for (Map.Entry<Block, BlockItemStateProperties> block : hover.entrySet()) {
            for (Map.Entry<String, String> change : block.getValue().properties().entrySet()) {
                Property<?> property = block.getKey().getStateDefinition().getProperty(change.getKey());
                if (property == null || property.getValue(change.getValue()).isEmpty()) {
                    return DataResult.error(() -> BuiltInRegistries.BLOCK.getKey(block.getKey()) + " has no state " + change);
                }
            }
        }
        return DataResult.success(hover);
    }

    record Camera(Vec3 focus, float yaw, float pitch, float viewHeight) {
        static final Codec<Camera> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Vec3.CODEC.fieldOf("focus").forGetter(Camera::focus),
            Codec.FLOAT.fieldOf("yaw").forGetter(Camera::yaw),
            Codec.FLOAT.fieldOf("pitch").forGetter(Camera::pitch),
            Codec.FLOAT.fieldOf("view_height").forGetter(Camera::viewHeight)
        ).apply(instance, Camera::new));

        Vec3 look() {
            return Vec3.directionFromRotation(pitch, yaw);
        }
    }

    record Environment(int background, int skyLight, int blockLight, int ambient, int grass, int foliage, int water, List<Float> fade) {
        static final Codec<Environment> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            COLOR.fieldOf("background").forGetter(Environment::background),
            COLOR.fieldOf("sky_light").forGetter(Environment::skyLight),
            COLOR.fieldOf("block_light").forGetter(Environment::blockLight),
            COLOR.fieldOf("ambient").forGetter(Environment::ambient),
            COLOR.fieldOf("grass").forGetter(Environment::grass),
            COLOR.fieldOf("foliage").forGetter(Environment::foliage),
            COLOR.fieldOf("water").forGetter(Environment::water),
            Codec.FLOAT.listOf(2, 2).fieldOf("fade").forGetter(Environment::fade)
        ).apply(instance, Environment::new));
    }

    record Area(List<BoundingBox> boxes, List<Block> ignore, Optional<Vec3> label, Map<Block, BlockItemStateProperties> hover) {
        static final Codec<Area> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BOX.listOf(1, Integer.MAX_VALUE).fieldOf("boxes").forGetter(Area::boxes),
            BuiltInRegistries.BLOCK.byNameCodec().listOf().optionalFieldOf("ignore", List.of()).forGetter(Area::ignore),
            Vec3.CODEC.optionalFieldOf("label").forGetter(Area::label),
            HOVER.optionalFieldOf("hover", Map.of()).forGetter(Area::hover)
        ).apply(instance, Area::new));

        boolean contains(BlockPos pos, BlockState state) {
            return !state.isAir() && !ignore.contains(state.getBlock()) && boxes.stream().anyMatch(box -> box.isInside(pos));
        }

        BoundingBox bounds() {
            return BoundingBox.encapsulatingBoxes(boxes).orElseThrow();
        }

        Vec3 center() {
            return Vec3.atCenterOf(bounds().getCenter());
        }

        Vec3 labelPos() {
            return label.orElseGet(() -> new Vec3(center().x, bounds().maxY() + 1, center().z));
        }
    }

    record ActorSpot(Vec3 pos, float yaw, String zone) {
        static final Codec<ActorSpot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Vec3.CODEC.fieldOf("pos").forGetter(ActorSpot::pos),
            Codec.FLOAT.optionalFieldOf("yaw", 0F).forGetter(ActorSpot::yaw),
            Codec.STRING.fieldOf("zone").forGetter(ActorSpot::zone)
        ).apply(instance, ActorSpot::new));
    }
}
