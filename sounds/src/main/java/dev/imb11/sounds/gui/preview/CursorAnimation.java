package dev.imb11.sounds.gui.preview;

import dev.imb11.mru.animation.Animation;
import dev.imb11.mru.animation.Keyframe;
import net.minecraft.util.Mth;

public class CursorAnimation extends Animation {
    private float x;
    private float y;
    private boolean pressed;

    public CursorAnimation(float x, float y) {
        this.x = x;
        this.y = y;
        this.addKeyframe();
    }

    private void addKeyframe() {
        this.add(new Keyframe(this.x, this.y, 0, 0, 0, 0, 0, 0, 0, this.pressed));
    }

    public CursorAnimation pause(int ticks) {
        for (int i = 0; i < ticks; i++) {
            this.addKeyframe();
        }
        return this;
    }

    public CursorAnimation move(float toX, float toY) {
        float fromX = this.x;
        float fromY = this.y;
        float distance = Mth.sqrt(Mth.square(toX - fromX) + Mth.square(toY - fromY));
        int ticks = 5 + Math.round(distance / 14);
        for (int i = 1; i <= ticks; i++) {
            float progress = (float) Mth.smoothstep((float) Math.pow((float) i / ticks, 0.75));
            float bend = Mth.sin(progress * Mth.PI) * 0.08f;
            this.x = Mth.lerp(progress, fromX, toX) + (toY - fromY) * bend;
            this.y = Mth.lerp(progress, fromY, toY) - (toX - fromX) * bend;
            this.addKeyframe();
        }
        return this;
    }

    public CursorAnimation click() {
        return this.press().pause(2).release();
    }

    public CursorAnimation press() {
        this.pressed = true;
        return this;
    }

    public CursorAnimation release() {
        this.pressed = false;
        return this.pause(1);
    }
}
