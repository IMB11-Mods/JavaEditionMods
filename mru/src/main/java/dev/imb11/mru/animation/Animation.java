package dev.imb11.mru.animation;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

public class Animation {
    private final List<Keyframe> keyframes = new ArrayList<>();

    public void add(Keyframe keyframe) {
        this.keyframes.add(this.keyframes.isEmpty() ? keyframe : keyframe.unwrappedFrom(this.keyframes.get(this.keyframes.size() - 1)));
    }

    public float length() {
        return Math.max(this.keyframes.size() - 1, 1);
    }

    private Keyframe keyframe(int tick) {
        return this.keyframes.get(Math.clamp(tick, 0, this.keyframes.size() - 1));
    }

    private float lerp(ToDoubleFunction<Keyframe> value, float time) {
        int tick = Mth.floor(time);
        return Mth.lerp(time - tick, (float) value.applyAsDouble(this.keyframe(tick)), (float) value.applyAsDouble(this.keyframe(tick + 1)));
    }

    public float x(float time) {
        return this.lerp(Keyframe::x, time);
    }

    public float y(float time) {
        return this.lerp(Keyframe::y, time);
    }

    public float smoothX(float time) {
        return this.smooth(Keyframe::x, time);
    }

    public float smoothY(float time) {
        return this.smooth(Keyframe::y, time);
    }

    private float smooth(ToDoubleFunction<Keyframe> value, float time) {
        int tick = Mth.floor(time);
        return Mth.catmullrom(time - tick,
                (float) value.applyAsDouble(this.keyframe(tick - 1)),
                (float) value.applyAsDouble(this.keyframe(tick)),
                (float) value.applyAsDouble(this.keyframe(tick + 1)),
                (float) value.applyAsDouble(this.keyframe(tick + 2)));
    }

    public float z(float time) {
        return this.lerp(Keyframe::z, time);
    }

    public Vec3 position(float time) {
        return new Vec3(this.x(time), this.y(time), this.z(time));
    }

    public float body(float time) {
        return this.lerp(Keyframe::body, time);
    }

    public float head(float time) {
        return this.lerp(Keyframe::head, time);
    }

    public float pitch(float time) {
        return this.lerp(Keyframe::pitch, time);
    }

    public float limb(float time) {
        return this.lerp(Keyframe::limb, time);
    }

    public float stride(float time) {
        return this.lerp(Keyframe::stride, time);
    }

    public float swing(float time) {
        int tick = Mth.floor(time);
        float from = this.keyframe(tick).swing();
        float to = this.keyframe(tick + 1).swing();
        return Mth.lerp(time - tick, from, to < from ? to + 1 : to);
    }

    public List<Integer> presses() {
        return this.changes(true);
    }

    public List<Integer> releases() {
        return this.changes(false);
    }

    private List<Integer> changes(boolean pressed) {
        List<Integer> ticks = new ArrayList<>();
        boolean last = false;
        for (int tick = 0; tick < this.keyframes.size(); tick++) {
            boolean current = this.keyframes.get(tick).pressed();
            if (current != last && current == pressed) {
                ticks.add(tick);
            }
            last = current;
        }
        return ticks;
    }

    public int press(int index) {
        return this.tickOrEnd(this.presses(), index);
    }

    public int release(int index) {
        return this.tickOrEnd(this.releases(), index);
    }

    private int tickOrEnd(List<Integer> ticks, int index) {
        return index < ticks.size() ? ticks.get(index) : this.keyframes.size();
    }

    public int pressesBefore(float time) {
        return (int) this.presses().stream().filter(tick -> tick <= time).count();
    }

    public int releasesBefore(float time) {
        return (int) this.releases().stream().filter(tick -> tick <= time).count();
    }

    public float reachesX(float x) {
        return this.reaches(Keyframe::x, x);
    }

    public float reachesY(float y) {
        return this.reaches(Keyframe::y, y);
    }

    private float reaches(ToDoubleFunction<Keyframe> value, float target) {
        for (int tick = 0; tick < this.keyframes.size() - 1; tick++) {
            float from = (float) value.applyAsDouble(this.keyframe(tick));
            float to = (float) value.applyAsDouble(this.keyframe(tick + 1));
            if (from != to && (target - from) * (target - to) <= 0) {
                return tick + (target - from) / (to - from);
            }
        }
        return this.keyframes.size();
    }

    public List<Integer> steps() {
        List<Integer> steps = new ArrayList<>();
        float walked = 0;
        int next = 1;
        for (int tick = 1; tick < this.length(); tick++) {
            walked += Math.abs(this.x(tick) - this.x(tick - 1)) * 0.6f;
            if (walked > next) {
                next = (int) walked + 1;
                steps.add(tick);
            }
        }
        return steps;
    }
}
