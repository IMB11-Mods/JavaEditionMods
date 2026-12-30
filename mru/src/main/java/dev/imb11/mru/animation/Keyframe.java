package dev.imb11.mru.animation;

import net.minecraft.util.Mth;

public record Keyframe(float x, float y, float z, float body, float head, float pitch, float limb, float stride, float swing, boolean pressed) {
    public Keyframe(double x, double y, double z) {
        this((float) x, (float) y, (float) z, 0, 0, 0, 0, 0, 0, false);
    }

    Keyframe unwrappedFrom(Keyframe last) {
        return new Keyframe(this.x, this.y, this.z,
                last.body + Mth.wrapDegrees(this.body - last.body),
                last.head + Mth.wrapDegrees(this.head - last.head),
                this.pitch, this.limb, this.stride, this.swing, this.pressed);
    }
}
