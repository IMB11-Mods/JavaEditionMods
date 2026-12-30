package dev.imb11.sounds.gui.preview.impl;

import dev.imb11.mru.animation.Animation;
import dev.imb11.mru.animation.Projectiles;
import dev.imb11.sounds.gui.preview.LoopingPreview;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import dev.imb11.sounds.gui.preview.SoundCues;
import dev.imb11.sounds.gui.preview.render.FakeCamera;
import dev.imb11.sounds.gui.preview.render.FakePig;
import dev.imb11.sounds.gui.preview.render.FakePlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorldPreviews {
    public static Preview dropItem() {
        FakePlayer player = new FakePlayer();
        ItemStack apple = PreviewUtils.stack(Items.APPLE);
        Animation animation = PreviewUtils.animation("player/drop_item");
        Animation drop = Projectiles.droppedItem(animation, animation.press(0));
        return LoopingPreview.fading(animation, FakeCamera.at(3, 0, 0.55f), (level, time) -> {
            level.row(Blocks.SMOOTH_STONE_SLAB, -3, 3);
            float age = time - animation.press(0);
            player.play(animation, time, age > 0 ? ItemStack.EMPTY : apple).draw(level);
            if (age > 0) {
                level.drop(apple, drop, age);
            }
        }).cues(() -> Map.of(animation.press(0), apple));
    }

    public static Preview fillFlowerPot() {
        FakePlayer player = new FakePlayer();
        ItemStack poppy = PreviewUtils.stack(Items.POPPY);
        Animation animation = PreviewUtils.animation("player/fill_flower_pot");
        return LoopingPreview.fading(animation, FakeCamera.at(2.9f, 0.4f, 0.55f), (level, time) -> {
            boolean filled = time >= animation.press(0);
            level.row(Blocks.OAK_SLAB, -2, 3);
            level.block(Blocks.SPRUCE_PLANKS.defaultBlockState(), 1, 0, 0);
            level.block((filled ? Blocks.POTTED_POPPY : Blocks.FLOWER_POT).defaultBlockState(), 1, 1, 0);
            player.play(animation, time, filled ? ItemStack.EMPTY : poppy).draw(level);
        }).cues(() -> Map.of(animation.press(0), poppy));
    }

    public static Preview eatCake() {
        FakePlayer player = new FakePlayer();
        BlockState cake = Blocks.CAKE.defaultBlockState();
        Animation animation = PreviewUtils.animation("player/eat_cake");
        return LoopingPreview.fading(animation, FakeCamera.at(3, 0.4f, 0.55f), (level, time) -> {
            level.row(Blocks.OAK_SLAB, -2, 3);
            int bites = animation.pressesBefore(time);
            if (bites < 7) {
                level.block(cake.setValue(BlockStateProperties.BITES, bites), 1, 0, 0);
            }
            player.play(animation, time).draw(level);
            animation.presses().forEach(bite -> level.particles.eatBlock(cake, animation, bite, time));
        }).cues(() -> SoundCues.at(animation.presses().stream().limit(7).toList()));
    }

    public static Preview frostWalker() {
        FakePlayer player = new FakePlayer();
        Animation animation = PreviewUtils.animation("player/pace");
        return LoopingPreview.seamless(animation, FakeCamera.at(4, 0, 0.25f), (level, time) -> {
            for (int x = -3; x <= 3; x++) {
                for (int z = -1; z <= 1; z++) {
                    int age = frozenFor(animation, time, x, z);
                    if (age < 26) {
                        level.block(Blocks.FROSTED_ICE.defaultBlockState().setValue(BlockStateProperties.AGE_3, Math.max((age - 14) / 3, 0)), x, -1, z);
                    } else {
                        level.water(x, z, -0.11f, z == 1, x == 3);
                    }
                }
            }
            player.play(animation, time).draw(level);
            player.drawBoots(level);
        }).cues(() -> SoundCues.at(freezes(animation)));
    }

    private static int frozenFor(Animation animation, float time, int x, int z) {
        for (int age = 0; age < 26; age++) {
            float past = (time - age + animation.length()) % animation.length();
            if (Mth.square(animation.x(past) - x) + Mth.square(animation.z(past) - z) < 2.4f) {
                return age;
            }
        }
        return 26;
    }

    private static List<Integer> freezes(Animation animation) {
        List<Integer> freezes = new ArrayList<>();
        RandomSource random = RandomSource.create(4);
        for (int tick = 1; tick < animation.length(); tick++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -1; z <= 1; z++) {
                    if (frozenFor(animation, tick, x, z) == 0 && frozenFor(animation, tick - 1, x, z) == 26 && random.nextInt(4) == 0) {
                        freezes.add(tick);
                    }
                }
            }
        }
        return freezes;
    }

    public static Preview snapLead() {
        FakePig pig = new FakePig();
        ModelPart knot = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.LEASH_KNOT);
        ItemStack lead = PreviewUtils.stack(Items.LEAD);
        Animation animation = PreviewUtils.animation("pig/snap_lead");
        Animation drop = Projectiles.item(new Vec3(1.6, 0.4, 0), new Vec3(-0.05, 0.2, 0.02), 0);
        float snapped = animation.reachesX(1.6f);
        return LoopingPreview.fading(animation, FakeCamera.at(3, 0, 0.08f), (level, time) -> {
            level.row(Blocks.GRASS_BLOCK, -4, 4);
            level.block(Blocks.OAK_FENCE.defaultBlockState(), -3, 0, 0);
            pig.draw(level, animation, time);
            if (time >= snapped) {
                level.drop(lead, drop, time - snapped);
                return;
            }
            level.pose.pushPose();
            level.pose.translate(-3, 0.375, 0);
            level.pose.scale(-1, -1, 1);
            //~ if >=26 '"lead_knot"' -> '"lead_knot/lead_knot"'
            level.model(knot, "lead_knot/lead_knot");
            level.pose.popPose();
            level.leash(animation.x(time) + 0.1, 0.72, animation.z(time), -3, 0.62, 0);
        }).cues(() -> SoundCues.at(snapped));
    }

    public static Preview walkOnBlocks() {
        FakePlayer player = new FakePlayer();
        List<Block> blocks = List.of(Blocks.COBBLESTONE, Blocks.SPRUCE_PLANKS, Blocks.GLASS, Blocks.QUARTZ_BLOCK, Blocks.HAY_BLOCK, Blocks.PACKED_ICE);
        Animation animation = PreviewUtils.animation("player/pace");
        return LoopingPreview.seamless(animation, FakeCamera.at(3.6f, 0, 0.33f), (level, time) -> {
            for (int i = 0; i < blocks.size(); i++) {
                level.block(blocks.get(i).defaultBlockState(), i - 2.5, -1, 0);
            }
            player.play(animation, time).draw(level);
        }).cues(() -> {
            Map<Integer, Object> steps = new HashMap<>();
            animation.steps().forEach(tick -> steps.put(tick, blocks.get(Math.clamp(Math.round(animation.x(tick) + 2.5f), 0, 5)).defaultBlockState()));
            return steps;
        });
    }
}
