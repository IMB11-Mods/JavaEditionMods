package dev.imb11.sounds.gui.preview.impl;

import dev.imb11.mru.animation.Animation;
import dev.imb11.mru.animation.Projectiles;
import dev.imb11.sounds.gui.preview.LoopingPreview;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import dev.imb11.sounds.gui.preview.SoundCues;
import dev.imb11.sounds.gui.preview.render.FakeCamera;
import dev.imb11.sounds.gui.preview.render.FakePlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

public class RedstonePreviews {
    public static Preview useRepeater() {
        FakePlayer player = new FakePlayer();
        Animation animation = PreviewUtils.animation("player/use_repeater");
        BlockState repeater = Blocks.REPEATER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST);
        BlockState wire = Blocks.REDSTONE_WIRE.defaultBlockState()
                .setValue(BlockStateProperties.EAST_REDSTONE, RedstoneSide.SIDE)
                .setValue(BlockStateProperties.WEST_REDSTONE, RedstoneSide.SIDE);
        return LoopingPreview.seamless(animation, new FakeCamera(2.7f, -22, 24, 0.35f, 0.65f, 0), (level, time) -> {
            level.row(Blocks.SMOOTH_STONE_SLAB, -2, 3);
            level.block(repeater.setValue(BlockStateProperties.DELAY, animation.pressesBefore(time) % 4 + 1), 1, 0, 0);
            level.block(wire, 2, 0, 0);
            level.block(wire, 3, 0, 0);
            player.play(animation, time).draw(level);
        }).cues(() -> {
            Map<Integer, Object> delays = new HashMap<>();
            animation.presses().forEach(tick -> delays.put(tick, delays.size() % 4 + 1));
            return delays;
        });
    }

    public static Preview useDaylightDetector() {
        FakePlayer player = new FakePlayer();
        Animation animation = PreviewUtils.animation("player/use_daylight_detector");
        return LoopingPreview.seamless(animation, new FakeCamera(2.8f, -22, 20, 0.5f, 0.65f, 0), (level, time) -> {
            level.row(Blocks.SMOOTH_STONE_SLAB, -2, 3);
            boolean inverted = animation.pressesBefore(time) % 2 == 1;
            level.block(Blocks.DAYLIGHT_DETECTOR.defaultBlockState().setValue(BlockStateProperties.INVERTED, inverted), 1, 0, 0);
            level.block(Blocks.REDSTONE_LAMP.defaultBlockState().setValue(BlockStateProperties.LIT, !inverted), 2, 0, 0);
            player.play(animation, time).draw(level);
        }).cues(() -> SoundCues.at(animation.presses()));
    }

    public static Preview useJukebox() {
        FakePlayer player = new FakePlayer();
        ItemStack disc = PreviewUtils.stack(Items.MUSIC_DISC_CAT);
        Animation animation = PreviewUtils.animation("player/use_jukebox");
        Animation ejection = Projectiles.item(new Vec3(0.8, 1.01, 0.1), new Vec3(-0.03, 0.2, 0.02), 1);
        return LoopingPreview.seamless(animation, FakeCamera.at(3, 0.4f, 0.55f), (level, time) -> {
            level.row(Blocks.OAK_SLAB, -2, 3);
            float ejected = time - animation.press(1);
            boolean playing = time >= animation.press(0) && ejected < 0;
            boolean popped = ejected >= 0 && ejected < 14;
            level.block(Blocks.JUKEBOX.defaultBlockState().setValue(BlockStateProperties.HAS_RECORD, playing), 1, 0, 0);
            player.play(animation, time, playing || popped ? ItemStack.EMPTY : disc).draw(level);
            if (popped) {
                float age = Math.min(ejected, 11);
                float pickup = Mth.square(PreviewUtils.progress(ejected, 11, 3));
                level.drop(disc, Mth.lerp(pickup, ejection.x(age), animation.x(time)), Mth.lerp(pickup, ejection.y(age), 0.81f), Mth.lerp(pickup, ejection.z(age), animation.z(time)), ejected);
            }
        }).cues(() -> SoundCues.at(animation.presses()));
    }

    public static Preview fuelFurnaceMinecart() {
        FakePlayer player = new FakePlayer();
        ItemStack coal = PreviewUtils.stack(Items.COAL);
        ModelPart minecart = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.FURNACE_MINECART);
        BlockState rail = Blocks.RAIL.defaultBlockState().setValue(BlockStateProperties.RAIL_SHAPE, RailShape.EAST_WEST);
        BlockState furnace = Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST);
        Animation animation = PreviewUtils.animation("player/fuel_furnace_minecart");
        return LoopingPreview.fading(animation, FakeCamera.at(3.8f, 0, 0.36f), (level, time) -> {
            level.row(Blocks.GRASS_BLOCK, -5, 5);
            for (int x = -5; x <= 5; x++) {
                level.block(rail, x, 0, 0);
            }
            float fuelled = time - animation.press(0);
            player.play(animation, time, fuelled > 0 ? ItemStack.EMPTY : coal).draw(level);
            level.pose.pushPose();
            level.pose.translate(minecartX(fuelled), 0.4375, 0);
            level.block(furnace.setValue(BlockStateProperties.LIT, fuelled > 0), 0, -0.09375, 0, 0.75f);
            level.pose.scale(-1, -1, 1);
            //~ if >=26 '"minecart"' -> '"minecart/minecart"'
            level.model(minecart, "minecart/minecart");
            level.pose.popPose();
            for (int tick = 0; tick < fuelled; tick++) {
                RandomSource random = RandomSource.create(tick * 341873128712L);
                float age = fuelled - tick;
                if (age < 20 && random.nextInt(4) == 0) {
                    level.particles.particle("generic", 20, age, minecartX(tick), 0.86 + age * 0.03, 0, 0.15f + random.nextFloat() * 0.08f, 0x3A3A3A);
                }
            }
        }).cues(() -> SoundCues.at(animation.press(0)));
    }

    private static float minecartX(float fuelled) {
        return -1.7f + Math.max(fuelled - 1, 0) * 0.2f;
    }
}
