package dev.imb11.sounds.gui.preview.impl;

import dev.imb11.mru.animation.Animation;
import dev.imb11.sounds.gui.preview.LoopingPreview;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import dev.imb11.sounds.gui.preview.SoundCues;
import dev.imb11.sounds.gui.preview.render.FakeCamera;
import dev.imb11.sounds.gui.preview.render.FakePlayer;
import dev.imb11.sounds.gui.preview.render.PreviewGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public class HotbarPreviews {
    private static final int WIDTH = 102;

    public static Preview scroll() {
        return scrolling(PreviewUtils.stacks(Items.DIAMOND_SWORD, Items.IRON_PICKAXE, Items.BOW, Items.TORCH, Items.APPLE));
    }

    public static Preview emptySlots() {
        return scrolling(PreviewUtils.stacks(Items.DIAMOND_SWORD, null, null, Items.TORCH, null));
    }

    private static Preview scrolling(ItemStack... stacks) {
        List<ItemStack> items = List.of(stacks);
        return LoopingPreview.seamless(96, (graphics, time) -> graphics.fit(WIDTH, 40, () -> {
            int selected = selectedAt((int) (time / 12));
            hotbar(graphics, 16, selected, items, -1, 0);
            itemName(graphics, items.get(selected), 1, 40);
        })).cues(() -> SoundCues.every(12, IntStream.range(0, 8).mapToObj(step -> items.get(selectedAt(step))).toList()));
    }

    private static int selectedAt(int step) {
        return Math.min(step, 8 - step);
    }

    public static Preview pickBlocks() {
        FakePlayer player = new FakePlayer();
        List<Block> blocks = List.of(Blocks.CRAFTING_TABLE, Blocks.BOOKSHELF, Blocks.TNT);
        List<Vec3> positions = List.of(new Vec3(0, 0, -2), new Vec3(1, 0, -1), new Vec3(1, 0, 1));
        List<ItemStack> stacks = blocks.stream().map(block -> PreviewUtils.stack(block.asItem())).toList();
        Animation animation = PreviewUtils.animation("player/pick_blocks");
        return LoopingPreview.fading(animation.length(), (graphics, time) -> {
            int picked = Math.min(animation.pressesBefore(time), blocks.size());
            PreviewGraphics upper = graphics.region(0, 0, graphics.width, graphics.height * 3 / 4);
            upper.level(new FakeCamera(3.3f, -22, 22, 0, 0.55f, -0.4f), level -> {
                for (int x = -3; x <= 3; x++) {
                    for (int z = -2; z <= 1; z++) {
                        level.block(Blocks.GRASS_BLOCK.defaultBlockState(), x, -1, z);
                    }
                }
                for (int i = 0; i < blocks.size(); i++) {
                    BlockState state = blocks.get(i).defaultBlockState();
                    Vec3 position = positions.get(i);
                    level.block(state, position.x, position.y, position.z);
                    if (isLookingAt(animation, time, position)) {
                        level.blockOutline(state, position.x, position.y, position.z);
                    }
                }
                player.play(animation, time, picked == 0 ? ItemStack.EMPTY : stacks.get(picked - 1)).draw(level);
            });
            PreviewGraphics lower = graphics.region(0, graphics.height * 3 / 4, graphics.width, graphics.height / 4);
            lower.fit(WIDTH, 24, 1, () -> hotbar(lower, 1, Math.max(picked - 1, 0), stacks.subList(0, picked), picked - 1, picked == 0 ? 0 : 5 - (time - animation.press(picked - 1))));
        }).cues(() -> {
            Map<Integer, Object> cues = new HashMap<>();
            animation.presses().stream().limit(stacks.size()).forEach(tick -> cues.put(tick, stacks.get(cues.size())));
            return cues;
        });
    }

    private static boolean isLookingAt(Animation animation, float time, Vec3 position) {
        Vec3 eyes = animation.position(time).add(0, 1.62, 0);
        Vec3 view = Vec3.directionFromRotation(animation.pitch(time), animation.head(time)).scale(4.5);
        return new AABB(position.x - 0.5, 0, position.z - 0.5, position.x + 0.5, 1, position.z + 0.5).clip(eyes, eyes.add(view)).isPresent();
    }

    public static Preview minimalProfile() {
        List<ItemStack> before = List.of(PreviewUtils.stacks(Items.IRON_SWORD, null, Items.TORCH, null, Items.BREAD));
        List<ItemStack> after = new ArrayList<>(before);
        after.set(1, PreviewUtils.stack(Items.DIAMOND_PICKAXE));
        int[] scrolls = {40, 51, 57, 72};
        Map<Integer, Object> cues = new HashMap<>(Map.of(18, SoundEvents.ITEM_PICKUP));
        for (int i = 0; i < scrolls.length; i++) {
            cues.put(scrolls[i], after.get(i + 1));
        }
        return LoopingPreview.fading(104, (graphics, time) -> graphics.fit(WIDTH, 42, () -> {
            int selected = (int) IntStream.of(scrolls).filter(scroll -> time >= scroll).count();
            int changed = selected == 0 ? -20 : scrolls[selected - 1];
            List<ItemStack> items = time >= 18 ? after : before;
            hotbar(graphics, 18, selected, items, time >= 18 ? 1 : -1, 5 - (time - 18));
            itemName(graphics, items.get(selected), 4, 40 - (time - changed));
        })).cues(() -> cues);
    }

    private static void itemName(PreviewGraphics graphics, ItemStack stack, int y, float remaining) {
        int alpha = Math.min((int) (remaining * 25.6f), 255);
        if (!stack.isEmpty() && alpha > 8) {
            Component name = Component.translatable(stack.getItem().getDescriptionId());
            graphics.label(name, (WIDTH - graphics.textWidth(name)) / 2, y, alpha << 24 | 0xFFFFFF);
        }
    }

    private static void hotbar(PreviewGraphics graphics, int y, int selected, List<ItemStack> items, int popping, float popTime) {
        graphics.spriteRegion("hud/hotbar", 182, 22, 0, 0, 0, y, WIDTH - 1, 22);
        graphics.spriteRegion("hud/hotbar", 182, 22, 181, 0, WIDTH - 1, y, 1, 22);
        graphics.spriteRegion("hud/hotbar_selection", 24, 23, 0, 0, selected * 20 - 1, y - 1, 24, 23);
        for (int i = 0; i < items.size(); i++) {
            int x = i * 20 + 3;
            if (i == popping && popTime > 0) {
                float squeeze = 1 + popTime / 5;
                graphics.push();
                graphics.move(x + 8, y + 15);
                graphics.scale(1 / squeeze, (squeeze + 1) / 2);
                graphics.item(items.get(i), -8, -12);
                graphics.pop();
            } else {
                graphics.item(items.get(i), x, y + 3);
            }
        }
    }
}
