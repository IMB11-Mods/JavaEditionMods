package dev.imb11.sounds.gui.preview.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.imb11.mru.animation.Animation;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class FakeParticleEngine {
    private final FakeLevelRenderer level;
    private final Vector3f right;
    private final Vector3f up;

    FakeParticleEngine(FakeLevelRenderer level, FakeCamera camera) {
        this.level = level;
        Quaternionf rotation = new Quaternionf().rotateX(camera.pitch() * Mth.DEG_TO_RAD).rotateY(camera.yaw() * Mth.DEG_TO_RAD).conjugate();
        this.right = rotation.transform(new Vector3f(1, 0, 0));
        this.up = rotation.transform(new Vector3f(0, 1, 0));
    }

    public void destroyBlock(BlockState state, double x, double y, double z, float age) {
        RandomSource random = RandomSource.create(31);
        List<FakeParticle> particles = new ArrayList<>();
        state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).forAllBoxes((x0, y0, z0, x1, y1, z1) -> {
            int across = Math.max(2, Mth.ceil((x1 - x0) * 4));
            int up = Math.max(2, Mth.ceil((y1 - y0) * 4));
            int deep = Math.max(2, Mth.ceil((z1 - z0) * 4));
            for (int i = 0; i < across * up * deep; i++) {
                double relX = (i % across + 0.5) / across;
                double relY = (i / across % up + 0.5) / up;
                double relZ = (i / across / up + 0.5) / deep;
                particles.add(FakeParticle.block(random, x - 0.5 + x0 + relX * (x1 - x0), y + y0 + relY * (y1 - y0), z - 0.5 + z0 + relZ * (z1 - z0), relX - 0.5, relY - 0.5, relZ - 0.5));
            }
        });
        blockParticles(state, particles, age);
    }

    public void hitBlock(BlockState state, double x, double y, double z, float started, float stopped, float time) {
        VoxelShape shape = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        if (shape.isEmpty()) {
            return;
        }
        AABB box = shape.bounds();
        for (float tick = Math.max(started, (int) time - 40); tick < Math.min(stopped, time); tick++) {
            RandomSource random = RandomSource.create((long) tick * 341873128712L);
            double height = random.nextDouble() * (box.maxY - box.minY - 0.2) + 0.1 + box.minY;
            double depth = random.nextDouble() * (box.maxZ - box.minZ - 0.2) + 0.1 + box.minZ;
            FakeParticle particle = FakeParticle.block(random, x - 0.5 + box.minX - 0.1, y + height, z - 0.5 + depth, 0, 0, 0).setPower(0.2f);
            particle.quadSize *= 0.6f;
            blockParticles(state, List.of(particle), time - tick);
        }
    }

    public void fallOnBlock(BlockState state, double x, double y, double z, float fallDistance, float age) {
        RandomSource random = RandomSource.create(17);
        List<FakeParticle> particles = new ArrayList<>();
        for (int i = 0; i < 150 * Math.min(0.2 + (fallDistance - 3) / 15, 2.5); i++) {
            particles.add(FakeParticle.block(random, x, y, z, random.nextGaussian() * 0.15, random.nextGaussian() * 0.15, random.nextGaussian() * 0.15));
        }
        blockParticles(state, particles, age);
    }

    public void eatBlock(BlockState state, Animation player, float eaten, float time) {
        RandomSource random = RandomSource.create((long) eaten);
        float yaw = -player.head(eaten) * Mth.DEG_TO_RAD;
        float pitch = player.pitch(eaten) * Mth.DEG_TO_RAD;
        List<FakeParticle> particles = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            Vector3f speed = new Vector3f((random.nextFloat() - 0.5f) * 0.1f, random.nextFloat() * 0.1f + 0.1f, 0).rotateX(pitch).rotateY(yaw);
            Vector3f from = new Vector3f((random.nextFloat() - 0.5f) * 0.3f, -random.nextFloat() * 0.6f - 0.3f, 0.6f).rotateX(pitch).rotateY(yaw);
            particles.add(FakeParticle.crumb(random, player.x(eaten) + from.x, 1.62 + from.y, player.z(eaten) + from.z, speed.x, speed.y + 0.05, speed.z));
        }
        blockParticles(state, particles, time - eaten);
    }

    public void splashPotion(int color, float age) {
        RandomSource random = RandomSource.create(5);
        List<FakeParticle> glass = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            glass.add(FakeParticle.crumb(random, 0, 0, 0, random.nextGaussian() * 0.15, random.nextDouble() * 0.2, random.nextGaussian() * 0.15));
        }
        blockParticles(Blocks.GLASS.defaultBlockState(), glass, age);
        for (int i = 0; i < 100; i++) {
            float distance = random.nextFloat() * 4;
            float angle = random.nextFloat() * Mth.TWO_PI;
            FakeParticle particle = FakeParticle.spell(random, Mth.cos(angle) * distance * 0.1, 0.3, Mth.sin(angle) * distance * 0.1, 0.01 + random.nextDouble() * 0.5).setPower(distance);
            spellParticle("effect", particle, age, color);
        }
    }

    public void trail(String sprites, Animation flight, float until, int amount, int color, float time) {
        for (int tick = 1; tick < Math.min(until, time); tick++) {
            RandomSource random = RandomSource.create(tick * 31L);
            for (int i = 0; i < amount; i++) {
                spellParticle(sprites, FakeParticle.spell(random, flight.x(tick), flight.y(tick), flight.z(tick), 0).setPower(0.1f), time - tick, color);
            }
        }
    }

    public void mobEffect(int color, float from, float until) {
        RandomSource random = RandomSource.create(7);
        for (int i = 0; i < 18; i++) {
            float phase = until - i * 2.4f;
            float age = phase % 43.2f;
            float side = random.nextFloat() - 0.5f;
            float height = random.nextFloat() * 1.5f + 0.2f;
            float depth = random.nextFloat() - 0.5f;
            if (phase >= 0 && age < 16 && age >= from) {
                particle("effect", 16, age, side * 0.9f, height + age * 0.02f, depth * 0.9f, 0.1f, color);
            }
        }
    }

    private void spellParticle(String sprites, FakeParticle particle, float age, int color) {
        if (particle.tickTo(age)) {
            particle(sprites, particle.lifetime, age, particle.x(), particle.y(), particle.z(), particle.quadSize, color);
        }
    }

    public void particle(String sprites, float lifetime, float age, double x, double y, double z, float size, int color) {
        Identifier texture = Identifier.withDefaultNamespace("textures/particle/" + sprites + "_" + (7 - (int) (age / lifetime * 8)) + ".png");
        level.geometry(FakeLevelRenderer.cutout(texture), (at, buffer) -> quad(at, buffer, x, y, z, size, 0xFF000000 | color, 0, 0, 1, 1));
    }

    private void blockParticles(BlockState state, List<FakeParticle> particles, float age) {
        if (age < 0 || age > 40) {
            return;
        }
        List<FakeParticle> alive = particles.stream().filter(particle -> particle.tickTo(age)).toList();
        if (alive.isEmpty()) {
            return;
        }
        TextureAtlasSprite sprite = PreviewUtils.particleSprite(state);
        int color = blockColor(state);
        level.geometry(FakeLevelRenderer.cutout(TextureAtlas.LOCATION_BLOCKS), (at, buffer) -> {
            for (FakeParticle particle : alive) {
                quad(at, buffer, particle.x(), particle.y() + 0.1f, particle.z(), particle.quadSize, color,
                        sprite.getU(particle.u), sprite.getV(particle.v), sprite.getU(particle.u + 0.25f), sprite.getV(particle.v + 0.25f));
            }
        });
    }

    private void quad(PoseStack.Pose at, VertexConsumer buffer, double x, double y, double z, float size, int color, float u0, float v0, float u1, float v1) {
        Vector3f centre = new Vector3f((float) x, (float) y, (float) z);
        vertex(at, buffer, centre, -size, -size, color, u0, v1);
        vertex(at, buffer, centre, size, -size, color, u1, v1);
        vertex(at, buffer, centre, size, size, color, u1, v0);
        vertex(at, buffer, centre, -size, size, color, u0, v0);
    }

    private void vertex(PoseStack.Pose at, VertexConsumer buffer, Vector3f centre, float across, float along, int color, float u, float v) {
        FakeLevelRenderer.vertex(at, buffer, centre.x + right.x * across + up.x * along, centre.y + right.y * across + up.y * along, centre.z + right.z * across + up.z * along, color, u, v);
    }

    private static int blockColor(BlockState state) {
        int tint = state.is(Blocks.GRASS_BLOCK) ? -1 : PreviewUtils.blockTint(state);
        int red = (tint >> 16 & 255) * 3 / 5;
        int green = (tint >> 8 & 255) * 3 / 5;
        int blue = (tint & 255) * 3 / 5;
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }
}
