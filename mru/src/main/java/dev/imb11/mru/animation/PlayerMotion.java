package dev.imb11.mru.animation;

import net.minecraft.util.Mth;

class PlayerMotion extends EntityMotion {
    private static final int SWING_DURATION = 6;

    private final float speed;
    private int swing = SWING_DURATION;
    private boolean walking;

    PlayerMotion(double x, float yaw, float pitch, float speed) {
        super(x, yaw, pitch);
        this.speed = speed;
    }

    @Override
    protected void tick() {
        if (this.walking) {
            this.dx -= Mth.sin(this.yaw * Mth.DEG_TO_RAD) * this.speed;
            this.dz += Mth.cos(this.yaw * Mth.DEG_TO_RAD) * this.speed;
        }
        this.x += this.dx;
        this.z += this.dz;
        if (this.swing < SWING_DURATION) {
            this.swing++;
        }
        this.turnBody();
        this.updateWalkAnimation();
        this.addKeyframe();
    }

    private void turnBody() {
        float target = this.body;
        if (this.dx * this.dx + this.dz * this.dz > 0.0025) {
            float heading = (float) (Mth.atan2(this.dz, this.dx) * Mth.RAD_TO_DEG) - 90;
            float apart = Math.abs(Mth.wrapDegrees(this.yaw) - heading);
            target = apart > 95 && apart < 265 ? heading - 180 : heading;
        }
        if (this.swing > 0 && this.swing < SWING_DURATION) {
            target = this.yaw;
        }
        this.body += Mth.wrapDegrees(target - this.body) * 0.3f;
        float neck = Mth.wrapDegrees(this.yaw - this.body);
        if (Math.abs(neck) > 50) {
            this.body += neck - Math.signum(neck) * 50;
        }
    }

    @Override
    protected void addKeyframe() {
        float swingProgress = this.swing < SWING_DURATION ? Math.max(this.swing, 0) / (float) SWING_DURATION : 0;
        this.animation.add(new Keyframe((float) this.x, (float) this.y, (float) this.z, this.body, this.yaw, this.pitch, this.limb, this.stride, swingProgress, this.pressed));
    }

    @Override
    protected void walkTowards(double target) {
        this.walking = true;
        float heading = (float) (Mth.atan2(-this.z, target - this.x) * Mth.RAD_TO_DEG) - 90;
        this.yaw += Mth.wrapDegrees(heading - this.yaw) * 0.2f;
    }

    @Override
    protected void stopWalking() {
        this.walking = false;
    }

    @Override
    protected void swing() {
        if (this.swing >= SWING_DURATION / 2) {
            this.swing = -1;
        }
    }

    @Override
    void look(float yaw, float pitch, int ticks) {
        float fromYaw = this.yaw;
        float fromPitch = this.pitch;
        for (int i = 1; i <= ticks; i++) {
            this.yaw = Mth.lerp((float) Mth.smoothstep((float) i / ticks), fromYaw, yaw);
            this.pitch = Mth.lerp((float) Mth.smoothstep(Math.min((i + 1f) / ticks, 1)), fromPitch, pitch);
            this.tick();
        }
    }
}
