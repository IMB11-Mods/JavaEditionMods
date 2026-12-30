package dev.imb11.mru.animation;

import net.minecraft.util.Mth;

abstract class EntityMotion {
    protected static final float FRICTION = 0.546f;

    protected Animation animation = new Animation();
    protected double x;
    protected double y;
    protected double z;
    protected double dx;
    protected double dz;
    protected float yaw;
    protected float pitch;
    protected float body;
    protected float limb;
    protected float stride;
    protected boolean pressed;

    protected EntityMotion(double x, float yaw, float pitch) {
        this.x = x;
        this.yaw = yaw;
        this.pitch = pitch;
        this.body = yaw;
    }

    protected abstract void tick();

    protected abstract void addKeyframe();

    protected abstract void walkTowards(double target);

    abstract void look(float yaw, float pitch, int ticks);

    protected void swing() {
    }

    protected void stopWalking() {
    }

    protected void updateWalkAnimation() {
        float distance = (float) Math.sqrt(this.dx * this.dx + this.dz * this.dz);
        this.stride += (Math.min(distance * 4, 1) - this.stride) * 0.4f;
        this.limb += this.stride;
        this.dx *= FRICTION;
        this.dz *= FRICTION;
    }

    void restart() {
        this.animation = new Animation();
        this.yaw = Mth.wrapDegrees(this.yaw);
        this.body = this.yaw + Mth.wrapDegrees(this.body - this.yaw);
        this.addKeyframe();
    }

    void pause(int ticks) {
        for (int i = 0; i < ticks; i++) {
            this.tick();
        }
    }

    void walkTo(double target) {
        double side = Math.signum(target - this.x);
        for (int i = 0; i < 200 && (target - this.x) * side > Math.abs(this.dx) / (1 - FRICTION) + 1.0E-3; i++) {
            this.walkTowards(target);
            this.tick();
        }
        this.stopWalking();
    }

    void click() {
        this.attack(1);
    }

    void attack(int ticks) {
        this.pressed = true;
        for (int i = 0; i < ticks; i++) {
            this.swing();
            this.tick();
        }
        this.pressed = false;
    }

    void use(int ticks) {
        this.pressed = true;
        this.pause(ticks);
        this.pressed = false;
    }

    void fall(float height, float visibleBelow) {
        double velocity = 0;
        this.y = height;
        this.animation = new Animation();
        while (this.y > 0) {
            this.y = Math.max(this.y + velocity, 0);
            velocity = (velocity - 0.08) * 0.98;
            if (this.y < visibleBelow) {
                if (this.y == 0) {
                    this.stride = 1.5f;
                }
                this.addKeyframe();
            }
        }
    }

    void throwEnderPearl() {
        float thrown = this.animation.length();
        this.click();
        Animation pearl = Projectiles.enderPearl(this.animation, thrown + 1);
        float landed = pearl.reachesY(0);
        this.pause(Mth.ceil(landed) - 1);
        this.x = pearl.x(landed);
        this.z = 0;
        this.pause(1);
    }
}
