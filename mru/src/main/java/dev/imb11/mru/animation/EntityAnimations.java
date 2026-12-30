package dev.imb11.mru.animation;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.Map;

public class EntityAnimations {
    private static final Logger LOGGER = LoggerFactory.getLogger("MRU");

    public static Animation load(Identifier id) {
        return load(id, Map.of());
    }

    public static Animation load(Identifier id, Map<String, Integer> variables) {
        Identifier file = id.withPath(path -> "animations/" + path + ".json");
        List<Resource> resources = Minecraft.getInstance().getResourceManager().getResourceStack(file);
        for (int i = resources.size() - 1; i >= 0; i--) {
            Resource resource = resources.get(i);
            try (Reader reader = resource.openAsReader()) {
                return Definition.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow().play(variables);
            } catch (IOException | RuntimeException e) {
                LOGGER.error("Failed to load animation {} from pack {}", id, resource.sourcePackId(), e);
            }
        }
        throw new IllegalStateException("No valid animation found for " + id);
    }

    private record Definition(Identifier entity, double x, float yaw, float pitch, float speed, boolean loop, List<AnimationStep> steps) {
        private static final Identifier PLAYER = Identifier.withDefaultNamespace("player");
        private static final Codec<Definition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.optionalFieldOf("entity", PLAYER).forGetter(Definition::entity),
                Codec.DOUBLE.optionalFieldOf("x", 0.0).forGetter(Definition::x),
                Codec.FLOAT.optionalFieldOf("yaw", 0f).forGetter(Definition::yaw),
                Codec.FLOAT.optionalFieldOf("pitch", 0f).forGetter(Definition::pitch),
                Codec.floatRange(0, 1).optionalFieldOf("speed", 0.098f).forGetter(Definition::speed),
                Codec.BOOL.optionalFieldOf("loop", false).forGetter(Definition::loop),
                AnimationStep.CODEC.listOf().fieldOf("steps").forGetter(Definition::steps)
        ).apply(instance, Definition::new));

        private Animation play(Map<String, Integer> variables) {
            EntityMotion motion = this.entity.equals(PLAYER) ? new PlayerMotion(this.x, this.yaw, this.pitch, this.speed) : new MobMotion(this.x, this.yaw, this.pitch, this.speed);
            motion.addKeyframe();
            this.steps.forEach(step -> step.apply(motion, variables));
            if (this.loop) {
                motion.restart();
                this.steps.forEach(step -> step.apply(motion, variables));
            }
            return motion.animation;
        }
    }
}
