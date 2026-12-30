package dev.imb11.sounds.gui.preview.impl;

import dev.imb11.mru.animation.Animation;
import dev.imb11.sounds.gui.preview.CursorAnimation;
import dev.imb11.sounds.gui.preview.LoopingPreview;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import dev.imb11.sounds.gui.preview.SoundCues;
import dev.imb11.sounds.gui.preview.render.FakeCamera;
import dev.imb11.sounds.gui.preview.render.FakePlayer;
import dev.imb11.sounds.gui.preview.render.PreviewGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public class InventoryPreviews {
    private static final int COLUMNS = 5;
    private static final int WIDTH = 104;
    private static final int HEIGHT = 50;

    public static Preview pick() {
        ItemStack[] items = PreviewUtils.stacks(Items.IRON_SWORD, Items.BREAD, Items.DIAMOND, Items.TORCH, null, null, null, Items.OAK_PLANKS, null, null);
        Animation cursor = new CursorAnimation(20, 62).pause(4).move(53, 17).pause(4).click().move(87, 36).pause(3).click().pause(11).click().move(51, 15).pause(4).click().pause(5).move(66, 60).pause(6);
        return LoopingPreview.fading(cursor.length(), (graphics, time) -> graphics.fit(WIDTH, HEIGHT, () -> {
            window(graphics, COLUMNS, 2);
            moveItems(graphics, items, cursor, time);
        })).cues(() -> pickups(items, cursor));
    }

    public static Preview itemTypes() {
        ItemStack[] items = PreviewUtils.stacks(Items.IRON_CHESTPLATE, Items.POTION, Items.OAK_PLANKS, Items.LEATHER_BOOTS, Items.DIAMOND);
        return liftItems(() -> items);
    }

    public static Preview items(Supplier<List<Item>> items) {
        return liftItems(() -> {
            List<Item> shown = items.get();
            return IntStream.range(0, COLUMNS)
                    .mapToObj(slot -> shown.isEmpty() ? ItemStack.EMPTY : PreviewUtils.stack(shown.get(slot % shown.size())))
                    .toArray(ItemStack[]::new);
        });
    }

    private static Preview liftItems(Supplier<ItemStack[]> items) {
        Animation cursor = liftEveryItem();
        return LoopingPreview.fading(cursor.length(), (graphics, time) -> graphics.fit(WIDTH, 32, () -> {
            window(graphics, COLUMNS, 1);
            moveItems(graphics, items.get(), cursor, time);
        })).cues(() -> pickups(items.get(), cursor));
    }

    public static Preview ignoredItems() {
        ItemStack[] items = PreviewUtils.stacks(Items.IRON_SWORD, Items.EGG, Items.APPLE, Items.STRING, Items.DIAMOND);
        Animation cursor = liftEveryItem();
        return LoopingPreview.fading(cursor.length(), (graphics, time) -> graphics.fit(WIDTH, 32, () -> {
            window(graphics, COLUMNS, 1);
            graphics.sprite("container/crafter/disabled_slot", 25, 7, 18, 18);
            graphics.sprite("container/crafter/disabled_slot", 61, 7, 18, 18);
            moveItems(graphics, items, cursor, time);
        })).cues(() -> {
            Map<Integer, Object> cues = pickups(items, cursor);
            cues.replaceAll((tick, stack) -> stack == items[1] || stack == items[3] ? SoundCues.DEFAULT : stack);
            return cues;
        });
    }

    private static Animation liftEveryItem() {
        CursorAnimation cursor = new CursorAnimation(8, 44).pause(3);
        for (int i = 0; i < COLUMNS; i++) {
            cursor.move(16 + i * 18 + i % 2 * 2, 17 - i % 3).pause(2 + i % 2).click().move(18 + i * 18, 11 + i % 2).pause(3).click().pause(2);
        }
        return cursor.move(84, 42).pause(7);
    }

    private static void moveItems(PreviewGraphics graphics, ItemStack[] items, Animation cursor, float time) {
        ItemStack[] slots = items.clone();
        ItemStack carried = ItemStack.EMPTY;
        for (int press : cursor.presses()) {
            if (press <= time) {
                carried = swap(slots, hoveredSlot(cursor, press, slots.length), carried);
            }
        }
        slots(graphics, slots, hoveredSlot(cursor, time, slots.length));
        cursor(graphics, cursor, time, carried, 1);
    }

    private static Map<Integer, Object> pickups(ItemStack[] items, Animation cursor) {
        Map<Integer, Object> cues = new HashMap<>();
        ItemStack[] slots = items.clone();
        ItemStack carried = ItemStack.EMPTY;
        for (int press : cursor.presses()) {
            ItemStack placed = carried;
            carried = swap(slots, hoveredSlot(cursor, press, slots.length), carried);
            cues.put(press, placed.isEmpty() ? carried : placed);
        }
        return cues;
    }

    private static ItemStack swap(ItemStack[] slots, int slot, ItemStack carried) {
        ItemStack taken = slots[slot];
        slots[slot] = carried;
        return taken;
    }

    public static Preview drag() {
        ItemStack planks = PreviewUtils.stack(Items.OAK_PLANKS);
        Animation cursor = new CursorAnimation(30, 62).pause(4).move(17, 17).pause(4).click().move(15, 35).pause(3).press().pause(2).move(89, 33).pause(4).release().pause(14).move(74, 60).pause(8);
        return LoopingPreview.fading(cursor.length(), (graphics, time) -> graphics.fit(WIDTH, HEIGHT, () -> {
            window(graphics, COLUMNS, 2);
            ItemStack[] items = new ItemStack[COLUMNS * 2];
            Arrays.fill(items, ItemStack.EMPTY);
            List<Integer> dragged = draggedSlots(cursor, time);
            boolean carrying = time >= cursor.press(0);
            boolean dragging = !dragged.isEmpty() && time < cursor.release(1);
            int count = carrying ? 20 / Math.max(dragged.size(), 1) : 20;
            List<Integer> filled = carrying ? dragged : List.of(hoveredSlot(cursor, cursor.press(0), items.length));
            for (int slot : filled) {
                items[slot] = planks;
                if (dragging) {
                    graphics.fill(slotX(slot), slotY(slot), slotX(slot) + 16, slotY(slot) + 16, 0x80FFFFFF);
                }
            }
            slots(graphics, items, dragging ? -1 : hoveredSlot(cursor, time, items.length));
            filled.forEach(slot -> graphics.count(count, slotX(slot), slotY(slot)));
            int left = carrying ? 20 - count * dragged.size() : 0;
            cursor(graphics, cursor, time, left > 0 ? planks : ItemStack.EMPTY, left);
        })).cues(() -> {
            Map<Integer, Object> cues = new HashMap<>();
            for (int tick = cursor.press(1); tick <= cursor.release(1); tick++) {
                if (draggedSlots(cursor, tick).size() > cues.size()) {
                    cues.put(tick, planks);
                }
            }
            return cues;
        });
    }

    private static List<Integer> draggedSlots(Animation cursor, float time) {
        List<Integer> slots = new ArrayList<>();
        for (float at = cursor.press(1); at <= Math.min(time, cursor.release(1)); at += 0.25f) {
            int slot = hoveredSlot(cursor, at, COLUMNS * 2);
            if (slot >= 0 && !slots.contains(slot)) {
                slots.add(slot);
            }
        }
        return slots;
    }

    public static Preview copy() {
        ItemStack[] items = PreviewUtils.stacks(null, Items.GOLD_BLOCK, Items.DIAMOND_BLOCK, Items.EMERALD_BLOCK, null, null, null, null, null, null);
        Animation cursor = new CursorAnimation(84, 62).pause(4).move(54, 18).pause(5).click().pause(3).move(33, 36).pause(3).click().pause(12).move(20, 60).pause(8);
        ItemStack copied = items[hoveredSlot(cursor, cursor.press(0), items.length)];
        int target = hoveredSlot(cursor, cursor.press(1), items.length);
        return LoopingPreview.fading(cursor.length(), (graphics, time) -> graphics.fit(WIDTH, HEIGHT, () -> {
            window(graphics, COLUMNS, 2);
            boolean placed = time >= cursor.press(1);
            ItemStack[] slots = items.clone();
            if (placed) {
                slots[target] = copied;
            }
            slots(graphics, slots, hoveredSlot(cursor, time, slots.length));
            graphics.count(placed ? 64 : 0, slotX(target), slotY(target));
            cursor(graphics, cursor, time, placed || time < cursor.press(0) ? ItemStack.EMPTY : copied, 64);
        })).cues(() -> Map.of(cursor.press(0), copied));
    }

    public static Preview delete() {
        ItemStack[] items = PreviewUtils.stacks(Items.IRON_SWORD, Items.STONE, Items.ROTTEN_FLESH, Items.TORCH, null);
        Animation cursor = new CursorAnimation(24, 46).pause(4).move(52, 21).pause(4).click().pause(1).move(90, 19).pause(5).click().pause(14).move(76, 44).pause(8);
        int taken = hoveredCreativeSlot(cursor, cursor.press(0));
        return LoopingPreview.fading(cursor.length(), (graphics, time) -> graphics.fit(103, 36, () -> {
            creativeTab(graphics, "items", 0, 0, 0, 0, 7, 8);
            creativeTab(graphics, "items", 99, 0, 7, 0, 96, 8);
            creativeTab(graphics, "inventory", 0, 108, 0, 8, 5, 28);
            creativeTab(graphics, "inventory", 97, 108, 5, 8, 98, 28);
            boolean lifted = time >= cursor.press(0);
            for (int i = 0; i < items.length; i++) {
                int x = i == 4 ? 81 : 7 + i * 18;
                ItemStack stack = lifted && i == taken ? ItemStack.EMPTY : items[i];
                if (i == hoveredCreativeSlot(cursor, time)) {
                    graphics.slotHighlight(x, 12, () -> graphics.item(stack, x, 12));
                } else {
                    graphics.item(stack, x, 12);
                }
            }
            cursor(graphics, cursor, time, lifted && time < cursor.press(1) ? items[taken] : ItemStack.EMPTY, 1);
        })).cues(() -> Map.of(cursor.press(1), items[taken]));
    }

    private static int hoveredCreativeSlot(Animation cursor, float time) {
        float x = cursor.smoothX(time);
        float y = cursor.smoothY(time);
        if (y < 11 || y >= 29) {
            return -1;
        }
        return x >= 80 && x < 98 ? 4 : x >= 6 && x < 78 ? (int) (x - 6) / 18 : -1;
    }

    public static Preview emptySlots() {
        ItemStack[] items = PreviewUtils.stacks(Items.APPLE, null, null, null, Items.TORCH, null, null, Items.IRON_INGOT, null, null);
        return LoopingPreview.seamless(96, (graphics, time) -> graphics.fit(WIDTH, HEIGHT, () -> {
            window(graphics, COLUMNS, 2);
            slots(graphics, items, sweptSlot((int) (time / 8)));
        })).cues(() -> SoundCues.every(8, IntStream.range(0, 12).mapToObj(step -> items[sweptSlot(step)]).toList()));
    }

    private static int sweptSlot(int step) {
        return (step < 6 ? 0 : COLUMNS) + Math.min(Math.min(step, 11 - step), COLUMNS - 1);
    }

    public static Preview quickMove() {
        ItemStack[] items = PreviewUtils.stacks(Items.COBBLESTONE, Items.IRON_INGOT, Items.BREAD, Items.TORCH, Items.STICK);
        return LoopingPreview.seamless(72, (graphics, time) -> graphics.fit(WIDTH, HEIGHT, () -> {
            window(graphics, COLUMNS, 2);
            boolean returning = time >= 36;
            int moved = PreviewUtils.count(time % 36, 6, 2.5f, COLUMNS);
            ItemStack[] slots = new ItemStack[COLUMNS * 2];
            for (int i = 0; i < COLUMNS; i++) {
                boolean below = i < moved != returning;
                slots[i] = below ? ItemStack.EMPTY : items[i];
                slots[i + COLUMNS] = below ? items[i] : ItemStack.EMPTY;
            }
            slots(graphics, slots, Math.max(moved - 1, 0) + (returning ? COLUMNS : 0));
        })).cues(() -> SoundCues.at(6, 11, 16, 42, 47, 52));
    }

    public static Preview chest(boolean opening) {
        FakePlayer player = new FakePlayer();
        ModelPart chest = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.CHEST);
        ItemStack[] items = PreviewUtils.stacks(Items.DIAMOND, null, Items.BREAD, null, Items.IRON_INGOT, null);
        Animation animation = PreviewUtils.animation(opening ? "player/open_chest" : "player/close_chest");
        int used = opening ? animation.press(0) : animation.release(0);
        return LoopingPreview.fading(animation.length(), (graphics, time) -> {
            graphics.region(0, 0, graphics.width * 11 / 20, graphics.height).level(FakeCamera.at(2.95f, 0.35f, 0.55f), level -> {
                level.row(Blocks.OAK_SLAB, -1, 2);
                player.play(animation, time).draw(level);
                float moved = PreviewUtils.progress(time, used, 10);
                float closed = opening ? 1 - moved : moved;
                chest.getChild("lid").xRot = -(1 - closed * closed * closed) * Mth.HALF_PI;
                chest.getChild("lock").xRot = chest.getChild("lid").xRot;
                level.pose.pushPose();
                level.pose.translate(0.5, 0, -0.5);
                level.model(chest, "chest/normal");
                level.pose.popPose();
            });
            if (opening == time >= used) {
                PreviewGraphics side = graphics.region(graphics.width / 2, 0, graphics.width * 9 / 20, graphics.height);
                side.fit(68, HEIGHT, () -> {
                    window(side, 3, 2);
                    for (int i = 0; i < items.length; i++) {
                        side.item(items[i], 8 + i % 3 * 18, 8 + i / 3 * 18);
                    }
                });
            }
        }).cues(() -> Map.of(used, MenuType.GENERIC_9x3));
    }

    public static Preview scroll() {
        ItemStack[] items = PreviewUtils.stacks(
                Items.OAK_PLANKS, Items.SPRUCE_PLANKS, Items.BIRCH_PLANKS, Items.JUNGLE_PLANKS, Items.ACACIA_PLANKS,
                Items.STONE, Items.GRANITE, Items.DIORITE, Items.ANDESITE, Items.COBBLESTONE,
                Items.COAL_ORE, Items.IRON_ORE, Items.GOLD_ORE, Items.DIAMOND_ORE, Items.EMERALD_ORE,
                Items.IRON_BLOCK, Items.GOLD_BLOCK, Items.DIAMOND_BLOCK, Items.EMERALD_BLOCK, Items.LAPIS_BLOCK,
                Items.BRICKS, Items.BOOKSHELF, Items.TNT, Items.OBSIDIAN, Items.SPONGE,
                Items.PUMPKIN, Items.MELON, Items.HAY_BLOCK, Items.GLOWSTONE, Items.NETHERRACK);
        return LoopingPreview.seamless(120, (graphics, time) -> graphics.fit(WIDTH + 17, HEIGHT, () -> {
            creativeTab(graphics, "items", 0, 0, 0, 0, 98, 7);
            creativeTab(graphics, "items", 172, 0, 98, 0, 23, 7);
            creativeTab(graphics, "items", 1, 17, 0, 7, 98, 36);
            creativeTab(graphics, "items", 0, 17, 0, 7, 4, 36);
            creativeTab(graphics, "items", 172, 17, 98, 7, 23, 34);
            creativeTab(graphics, "items", 172, 127, 98, 41, 23, 9);
            creativeTab(graphics, "items", 0, 129, 0, 43, 98, 7);
            graphics.sprite("container/creative_inventory/scroller", 101, 8 + Math.round(scrollOffset(time) * 19), 12, 15);
            int first = scrolledRow(time) * COLUMNS;
            slots(graphics, Arrays.copyOfRange(items, first, first + COLUMNS * 2), -1);
        })).cues(() -> SoundCues.at(IntStream.range(1, 120).filter(tick -> scrolledRow(tick) != scrolledRow(tick - 1)).boxed().toList()));
    }

    private static float scrollOffset(float time) {
        return PreviewUtils.interpolate(time, 10, 0, 52, 1, 68, 1, 110, 0);
    }

    private static int scrolledRow(float time) {
        return Math.round(scrollOffset(time) * 4);
    }

    private static int hoveredSlot(Animation cursor, float time, int slots) {
        int column = Mth.floor((cursor.smoothX(time) - 7) / 18);
        int row = Mth.floor((cursor.smoothY(time) - 7) / 18);
        return column >= 0 && column < COLUMNS && row >= 0 && row < slots / COLUMNS ? row * COLUMNS + column : -1;
    }

    private static int slotX(int slot) {
        return 8 + slot % COLUMNS * 18;
    }

    private static int slotY(int slot) {
        return 8 + slot / COLUMNS * 18;
    }

    private static void slots(PreviewGraphics graphics, ItemStack[] items, int hovered) {
        for (int i = 0; i < items.length; i++) {
            int slot = i;
            if (slot == hovered) {
                graphics.slotHighlight(slotX(slot), slotY(slot), () -> graphics.item(items[slot], slotX(slot), slotY(slot)));
            } else {
                graphics.item(items[slot], slotX(slot), slotY(slot));
            }
        }
    }

    private static void cursor(PreviewGraphics graphics, Animation cursor, float time, ItemStack carried, int count) {
        float x = cursor.smoothX(time);
        float y = cursor.smoothY(time);
        if (!carried.isEmpty()) {
            graphics.push();
            graphics.above();
            graphics.move(x - 8, y - 8);
            graphics.item(carried, 0, 0);
            graphics.count(count, 0, 0);
            graphics.pop();
        }
        graphics.cursor(x, y);
    }

    private static void window(PreviewGraphics graphics, int columns, int rows) {
        String texture = "gui/container/generic_54";
        int width = 7 + columns * 18;
        int height = rows * 18;
        graphics.texture(texture, 0, 0, 0, 0, width, 7);
        graphics.texture(texture, 169, 0, width, 0, 7, 7);
        graphics.texture(texture, 0, 17, 0, 7, width, height);
        graphics.texture(texture, 169, 17, width, 7, 7, height);
        graphics.texture(texture, 0, 215, 0, 7 + height, width, 7);
        graphics.texture(texture, 169, 215, width, 7 + height, 7, 7);
    }

    private static void creativeTab(PreviewGraphics graphics, String tab, int u, int v, int x, int y, int width, int height) {
        graphics.texture("gui/container/creative_inventory/tab_" + tab, u, v, x, y, width, height);
    }
}
