package dev.imb11.mru.animation;

import net.minecraft.util.Mth;

class MobMotion extends EntityMotion {
    private final float speed;
    private double acceleration;
    private boolean looking;
    private float head;
    private float stableHead;
    private int stableTicks;
    private float shownBody;
    private float shownHead;
    private float shownPitch;

    MobMotion(double x, float yaw, float pitch, float speed) {
        super(x, yaw, pitch);
        this.speed = speed;
        this.head = yaw;
        this.stableHead = yaw;
        this.shownBody = yaw;
        this.shownHead = yaw;
        this.shownPitch = pitch;
    }

    @Override
    protected void tick() {
        this.dx += this.acceleration;
        this.x += this.dx;
        this.head = Mth.approachDegrees(this.head, this.looking ? this.yaw : this.body, 10);
        this.turnBody();
        this.shownBody = Mth.lerp(0.4f, this.shownBody, this.body);
        this.shownHead = Mth.lerp(0.4f, this.shownHead, this.head);
        this.shownPitch = Mth.lerp(0.4f, this.shownPitch, this.looking ? this.pitch : 0);
        this.updateWalkAnimation();
        this.addKeyframe();
    }

    private void turnBody() {
        int maxHeadTurn = 75;
        if (Math.abs(this.dx) > 5.0E-4) {
            this.body = this.dx > 0 ? -90 : 90;
            this.head = Mth.rotateIfNecessary(this.head, this.body, maxHeadTurn);
            this.stableHead = this.head;
            this.stableTicks = 0;
        } else if (Math.abs(this.head - this.stableHead) > 15) {
            this.stableHead = this.head;
            this.stableTicks = 0;
            this.body = Mth.rotateIfNecessary(this.body, this.head, maxHeadTurn);
        } else if (++this.stableTicks > 10) {
            this.body = Mth.rotateIfNecessary(this.body, this.head, maxHeadTurn * (1 - Math.min((this.stableTicks - 10) / 10f, 1)));
        }
    }

    @Override
    protected void addKeyframe() {
        this.animation.add(new Keyframe((float) this.x, (float) this.y, (float) this.z, this.shownBody, this.shownHead, this.shownPitch, this.limb, this.stride, 0, this.pressed));
    }

    @Override
    protected void walkTowards(double target) {
        this.acceleration = Math.signum(target - this.x) * this.speed;
    }

    @Override
    protected void stopWalking() {
        this.acceleration = 0;
    }

    @Override
    void look(float yaw, float pitch, int ticks) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.looking = true;
        this.pause(ticks);
        this.looking = false;
    }
}
