package dev.imb11.sounds.gui.preview.impl;

import dev.imb11.mru.animation.Animation;
import dev.imb11.mru.animation.Projectiles;
import dev.imb11.sounds.gui.preview.LoopingPreview;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import dev.imb11.sounds.gui.preview.SoundCues;
import dev.imb11.sounds.gui.preview.render.FakeCamera;
import dev.imb11.sounds.gui.preview.render.FakePlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class CombatPreviews {
    public static Preview swingSword() {
        FakePlayer player = new FakePlayer();
        ItemStack sword = PreviewUtils.stack(Items.DIAMOND_SWORD);
        Animation animation = PreviewUtils.animation("player/swing_sword");
        return LoopingPreview.seamless(animation, FakeCamera.at(3.2f, 0, 0.7f), (level, time) -> {
            level.row(Blocks.SMOOTH_STONE_SLAB, -1, 1);
            player.play(animation, time, sword).draw(level);
        }).cues(() -> SoundCues.at(animation.presses()));
    }

    public static Preview shootBow() {
        FakePlayer player = new FakePlayer();
        ItemStack bow = PreviewUtils.stack(Items.BOW);
        String[] arrows = {"arrow", "arrow_spectral", "arrow_tipped"};
        Animation animation = PreviewUtils.animation("player/shoot_bow");
        return LoopingPreview.fading(animation, FakeCamera.at(3.4f, 0.4f, 0.72f), (level, time) -> {
            level.row(Blocks.SMOOTH_STONE_SLAB, -3, 4);
            level.block(Blocks.TARGET.defaultBlockState(), 3, 0, 0);
            int shot = animation.releasesBefore(time);
            float drawn = time - animation.press(shot);
            player.play(animation, time, bow);
            if (drawn > 0) {
                player.aim(drawn < 13 ? 0 : drawn < 18 ? 1 : 2);
            }
            player.draw(level);
            for (int i = 0; i < shot; i++) {
                float charge = (animation.release(i) - animation.press(i)) / 20f;
                Animation arrow = Projectiles.arrow(animation, animation.release(i), Math.min((charge * charge + charge * 2) / 3, 1) * 3);
                float hit = Math.min(arrow.reachesX(2.45f), arrow.reachesY(0));
                float age = time - animation.release(i);
                level.arrow(arrows[i % 3], arrow, age, hit);
                if (i % 3 == 1) {
                    //~ if >=26 '"spell"' -> '"effect"'
                    level.particles.trail("effect", arrow, hit, 1, 0xFFFFFF, age);
                } else if (i % 3 == 2) {
                    level.particles.trail("effect", arrow, hit, 2, 0x87A363, age);
                }
            }
        }).cues(() -> SoundCues.at(animation.presses()));
    }

    public static Preview throwEnderPearls() {
        FakePlayer player = new FakePlayer();
        ItemStack pearl = PreviewUtils.stack(Items.ENDER_PEARL);
        Animation animation = PreviewUtils.animation("player/throw_ender_pearls");
        return LoopingPreview.seamless(animation, FakeCamera.at(4.6f, 0, 1), (level, time) -> {
            level.row(Blocks.END_STONE_BRICK_SLAB, -6, 6);
            boolean holding = true;
            for (int thrown : animation.presses()) {
                float age = time - thrown;
                Animation flight = Projectiles.enderPearl(animation, thrown);
                if (age >= 0 && age < flight.reachesY(0)) {
                    holding = false;
                    level.thrown(pearl, flight, age);
                }
            }
            int tick = (int) time;
            boolean teleporting = Math.abs(animation.x(tick + 1) - animation.x(tick)) > 1;
            player.play(animation, teleporting ? tick : time, holding ? pearl : ItemStack.EMPTY).draw(level);
        }).cues(() -> SoundCues.at(animation.presses().stream().map(thrown -> thrown + Mth.ceil(Projectiles.enderPearl(animation, thrown).reachesY(0))).toList()));
    }
}
