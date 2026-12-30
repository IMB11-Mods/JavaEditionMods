package dev.imb11.mru.animation;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public class Projectiles {
    public static Animation arrow(Animation shooter, float time, float power) {
        return thrownBy(shooter, time, power, 0.05, true);
    }

    public static Animation enderPearl(Animation thrower, float time) {
        return thrownBy(thrower, time, 1.5f, 0.03, false);
    }

    public static Animation splashPotion(double x, double y, float yaw, float pitch) {
        Vec3 direction = Vec3.directionFromRotation(pitch, yaw);
        return projectile(new Vec3(x, y, 0), direction.with(Direction.Axis.Y, Vec3.directionFromRotation(pitch - 20, yaw).y), 0.5f, 0.05, false);
    }

    private static Animation thrownBy(Animation thrower, float time, float power, double gravity, boolean arrow) {
        return projectile(thrower.position(time).add(0, 1.52, 0), Vec3.directionFromRotation(thrower.pitch(time), thrower.head(time)), power, gravity, arrow);
    }

    private static Animation projectile(Vec3 position, Vec3 direction, float power, double gravity, boolean arrow) {
        Vec3 velocity = direction.normalize().scale(power);
        Animation animation = new Animation();
        animation.add(new Keyframe(position.x, position.y, position.z));
        for (int i = 0; i < 100; i++) {
            if (!arrow) {
                velocity = velocity.subtract(0, gravity, 0).scale(0.99);
            }
            position = position.add(velocity);
            if (arrow) {
                velocity = velocity.scale(0.99).subtract(0, gravity, 0);
            }
            animation.add(new Keyframe(position.x, position.y, position.z));
        }
        return animation;
    }

    public static Animation droppedItem(Animation dropper, float time) {
        Vec3 velocity = Vec3.directionFromRotation(dropper.pitch(time), dropper.head(time)).scale(0.3).add(0, 0.1, 0);
        return item(dropper.position(time).add(0, 1.32, 0), velocity, 0);
    }

    public static Animation item(Vec3 position, Vec3 velocity, double floor) {
        Animation animation = new Animation();
        animation.add(new Keyframe(position.x, position.y, position.z));
        for (int i = 0; i < 100; i++) {
            Vec3 moved = position.add(velocity.subtract(0, 0.04, 0));
            boolean landed = moved.y <= floor;
            position = new Vec3(moved.x, Math.max(moved.y, floor), moved.z);
            velocity = landed ? new Vec3(velocity.x * 0.588, 0, velocity.z * 0.588) : velocity.subtract(0, 0.04, 0).scale(0.98);
            animation.add(new Keyframe(position.x, position.y, position.z));
        }
        return animation;
    }
}
