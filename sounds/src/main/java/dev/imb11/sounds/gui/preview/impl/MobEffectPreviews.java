package dev.imb11.sounds.gui.preview.impl;

import dev.imb11.mru.animation.Animation;
import dev.imb11.mru.animation.Projectiles;
import dev.imb11.sounds.gui.preview.LoopingPreview;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import dev.imb11.sounds.gui.preview.SoundCues;
import dev.imb11.sounds.gui.preview.render.FakeCamera;
import dev.imb11.sounds.gui.preview.render.FakeLevelRenderer;
import dev.imb11.sounds.gui.preview.render.FakePlayer;
import dev.imb11.sounds.gui.preview.render.PreviewGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Consumer;

public class MobEffectPreviews {
    //~ if >=26 'MobEffects.MOVEMENT_SPEED' -> 'MobEffects.SPEED'
    private static final int SPEED_COLOR = MobEffects.SPEED.value().getColor();

    public static Preview gainPositive() {
        return drinkSpeed(new Icon("speed", 0, 200, false), true);
    }

    public static Preview silenced() {
        return drinkSpeed(new Icon(null, 0, 200, false), false);
    }

    private static Preview drinkSpeed(Icon icon, boolean audible) {
        return drink(PreviewUtils.potion(Items.POTION, SPEED_COLOR), Items.GLASS_BOTTLE, true, audible, icon);
    }

    public static Preview loseNegative() {
        return drink(PreviewUtils.stack(Items.MILK_BUCKET), Items.BUCKET, false, true, new Icon("poison", -200, 0, false), new Icon("weakness", -200, 0, false));
    }

    private static Preview drink(ItemStack drink, Item emptied, boolean gainsSpeed, boolean audible, Icon... icons) {
        FakePlayer player = new FakePlayer();
        ItemStack empty = PreviewUtils.stack(emptied);
        Animation animation = PreviewUtils.animation("player/drink");
        return LoopingPreview.fading(animation.length(), (graphics, time) -> {
            float drunk = time - animation.release(0);
            level(graphics, level -> {
                player.play(animation, time, drunk < 0 ? drink : empty).draw(level);
                if (gainsSpeed) {
                    level.particles.mobEffect(SPEED_COLOR, 0, drunk);
                }
            });
            icons(graphics, drunk, icons);
        }).cues(() -> audible ? SoundCues.at(animation.release(0)) : Map.of());
    }

    public static Preview losePositive() {
        FakePlayer player = new FakePlayer();
        Animation animation = PreviewUtils.animation("player/stand");
        return LoopingPreview.fading(animation.length(), (graphics, time) -> {
            level(graphics, level -> {
                player.play(animation, time).draw(level);
                level.particles.mobEffect(SPEED_COLOR, Math.max(time - 46, 0), Math.min(time, 50) + 20);
            });
            icons(graphics, time, new Icon("strength", -20, 200, false), new Icon("speed", -20, 58, true));
        }).cues(() -> SoundCues.at(58));
    }

    public static Preview gainNegative() {
        FakePlayer player = new FakePlayer();
        int color = MobEffects.POISON.value().getColor();
        ItemStack potion = PreviewUtils.potion(Items.SPLASH_POTION, color);
        Animation animation = PreviewUtils.animation("player/hit_by_potion");
        Animation flight = Projectiles.splashPotion(4.9, 1.52, 90, 0);
        float hit = flight.reachesX(0.3f);
        return LoopingPreview.fading(animation.length(), (graphics, time) -> {
            float age = time - 6;
            level(graphics, level -> {
                player.play(animation, time).draw(level);
                if (age > 0 && age < hit) {
                    level.thrown(potion, flight, age);
                } else if (age >= hit) {
                    level.particles.splashPotion(color, age - hit);
                    level.particles.mobEffect(color, 0, age - hit - 2);
                }
            });
            icons(graphics, age - hit, new Icon("poison", 0, 200, false));
        }).cues(() -> SoundCues.at(6 + hit));
    }

    private static void level(PreviewGraphics graphics, Consumer<FakeLevelRenderer> content) {
        graphics.region(0, 0, graphics.width * 3 / 5, graphics.height).level(FakeCamera.at(2.95f, 0, 0.55f), level -> {
            level.row(Blocks.OAK_SLAB, -1, 1);
            content.accept(level);
        });
    }

    private static void icons(PreviewGraphics graphics, float time, Icon... icons) {
        PreviewGraphics side = graphics.region(graphics.width * 11 / 20, 0, graphics.width * 9 / 20, graphics.height);
        side.fit(50, 24, 0.8f, () -> {
            int x = icons.length > 1 ? 0 : 13;
            for (Icon icon : icons) {
                if (time >= icon.from && time < icon.until) {
                    side.sprite("hud/effect_background", x, 0, 24, 24, icon.effect == null ? 0.35f : 1);
                    if (icon.effect != null) {
                        side.effect(icon.effect, x + 3, 3, icon.alpha(time));
                    }
                }
                x += 26;
            }
        });
    }

    private record Icon(@Nullable String effect, float from, float until, boolean expires) {
        private float alpha(float time) {
            float remaining = this.until - time;
            if (!this.expires || remaining > 40) {
                return 1;
            }
            return Math.clamp(remaining / 80, 0, 0.5f) + 0.25f + Mth.cos(remaining * Mth.PI / 5) * 0.25f;
        }
    }
}
