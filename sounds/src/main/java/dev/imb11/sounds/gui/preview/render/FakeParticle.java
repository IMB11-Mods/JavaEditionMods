package dev.imb11.sounds.gui.preview.render;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

class FakeParticle {
    private final double[] position;
    private final double[] previous;
    private final double[] velocity = new double[3];
    private final float friction;
    private final float gravity;
    final float u;
    final float v;
    float quadSize;
    int lifetime;

    private FakeParticle(RandomSource random, double x, double y, double z, double dx, double dy, double dz, float gravity, float friction) {
        position = new double[]{x, y, z};
        previous = position.clone();
        this.gravity = gravity;
        this.friction = friction;
        double[] pushed = {dx + (random.nextFloat() * 2 - 1) * 0.4, dy + (random.nextFloat() * 2 - 1) * 0.4, dz + (random.nextFloat() * 2 - 1) * 0.4};
        double speed = (random.nextFloat() + random.nextFloat() + 1) * 0.06 / Math.sqrt(pushed[0] * pushed[0] + pushed[1] * pushed[1] + pushed[2] * pushed[2]);
        for (int i = 0; i < 3; i++) {
            velocity[i] = pushed[i] * speed;
        }
        velocity[1] += 0.1;
        quadSize = 0.05f * (random.nextFloat() * 0.5f + 0.5f);
        lifetime = (int) (4 / (random.nextFloat() * 0.9f + 0.1f));
        u = random.nextFloat() * 0.75f;
        v = random.nextFloat() * 0.75f;
    }

    static FakeParticle block(RandomSource random, double x, double y, double z, double dx, double dy, double dz) {
        return new FakeParticle(random, x, y, z, dx, dy, dz, 1, 0.98f);
    }

    static FakeParticle crumb(RandomSource random, double x, double y, double z, double dx, double dy, double dz) {
        FakeParticle particle = new FakeParticle(random, x, y, z, 0, 0, 0, 1, 0.98f);
        particle.velocity[0] = particle.velocity[0] * 0.1 + dx;
        particle.velocity[1] = particle.velocity[1] * 0.1 + dy;
        particle.velocity[2] = particle.velocity[2] * 0.1 + dz;
        return particle;
    }

    static FakeParticle spell(RandomSource random, double x, double y, double z, double lift) {
        FakeParticle particle = new FakeParticle(random, x, y, z, 0.5 - random.nextDouble(), lift, 0.5 - random.nextDouble(), -0.1f, 0.96f);
        particle.velocity[1] *= 0.2;
        particle.quadSize = 0.15f * (random.nextFloat() * 0.5f + 0.5f);
        particle.lifetime = (int) (8 / (random.nextFloat() * 0.8f + 0.2f));
        return particle;
    }

    FakeParticle setPower(float power) {
        velocity[0] *= power;
        velocity[1] = (velocity[1] - 0.1) * power + 0.1;
        velocity[2] *= power;
        return this;
    }

    boolean tickTo(float age) {
        if (age < 0 || age >= lifetime) {
            return false;
        }
        for (int tick = 0; tick <= age; tick++) {
            System.arraycopy(position, 0, previous, 0, 3);
            velocity[1] -= 0.04 * gravity;
            boolean landing = gravity > 0 && position[1] >= 0 && position[1] + velocity[1] < 0 && Math.abs(position[2]) < 0.5;
            for (int i = 0; i < 3; i++) {
                position[i] += velocity[i];
                velocity[i] *= friction;
            }
            if (landing) {
                position[1] = 0;
                velocity[0] *= 0.7;
                velocity[1] = 0;
                velocity[2] *= 0.7;
            }
        }
        float partial = age - (int) age;
        for (int i = 0; i < 3; i++) {
            position[i] = Mth.lerp(partial, previous[i], position[i]);
        }
        return true;
    }

    double x() {
        return position[0];
    }

    double y() {
        return position[1];
    }

    double z() {
        return position[2];
    }
}
