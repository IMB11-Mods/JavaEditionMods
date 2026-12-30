package dev.imb11.mru.animation;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

record AnimationStep(Action action, Either<Integer, String> ticks, Optional<Float> yaw, Optional<Float> pitch, double x, float height, float visibleBelow) {
    static final Codec<AnimationStep> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StringRepresentable.fromEnum(Action::values).fieldOf("action").forGetter(AnimationStep::action),
            Codec.either(Codec.intRange(1, 1200), Codec.STRING).optionalFieldOf("ticks", Either.left(1)).forGetter(AnimationStep::ticks),
            Codec.FLOAT.optionalFieldOf("yaw").forGetter(AnimationStep::yaw),
            Codec.FLOAT.optionalFieldOf("pitch").forGetter(AnimationStep::pitch),
            Codec.DOUBLE.optionalFieldOf("x", 0.0).forGetter(AnimationStep::x),
            Codec.floatRange(0, 256).optionalFieldOf("height", 0f).forGetter(AnimationStep::height),
            Codec.FLOAT.optionalFieldOf("visible_below", Float.MAX_VALUE).forGetter(AnimationStep::visibleBelow)
    ).apply(instance, AnimationStep::new));

    void apply(EntityMotion motion, Map<String, Integer> variables) {
        int ticks = this.ticks.map(value -> value, variable -> {
            if (!variables.containsKey(variable)) {
                throw new IllegalArgumentException("Unknown animation variable: " + variable);
            }
            return variables.get(variable);
        });
        switch (this.action) {
            case PAUSE -> motion.pause(ticks);
            case LOOK -> motion.look(this.yaw.orElse(motion.yaw), this.pitch.orElse(motion.pitch), ticks);
            case WALK_TO -> motion.walkTo(this.x);
            case CLICK -> motion.click();
            case USE -> motion.use(ticks);
            case ATTACK -> motion.attack(ticks);
            case FALL -> motion.fall(this.height, this.visibleBelow);
            case THROW_ENDER_PEARL -> motion.throwEnderPearl();
        }
    }

    enum Action implements StringRepresentable {
        PAUSE,
        LOOK,
        WALK_TO,
        CLICK,
        USE,
        ATTACK,
        FALL,
        THROW_ENDER_PEARL;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
