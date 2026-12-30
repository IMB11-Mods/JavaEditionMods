package dev.imb11.sounds.gui.preview.impl;

import dev.imb11.mru.animation.Animation;
import dev.imb11.sounds.dynamic.DynamicSoundHelper.BlockSoundType;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import dev.imb11.sounds.gui.preview.render.FakeCamera;
import dev.imb11.sounds.gui.preview.render.FakeLevelRenderer;
import dev.imb11.sounds.gui.preview.render.FakePlayer;
import dev.imb11.sounds.gui.preview.render.PreviewGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BlockPreview extends Preview {
    private final FakePlayer player = new FakePlayer();
    private BlockState state;
    private BlockSoundType action;
    private @Nullable Animation animation;

    public BlockPreview(BlockState state, BlockSoundType action) {
        this.action = action;
        setBlock(state);
    }

    public void setBlock(BlockState state) {
        boolean turns = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && !state.hasProperty(BlockStateProperties.BED_PART);
        this.state = turns ? state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH) : state;
        animation = null;
        restart();
    }

    public void show(BlockSoundType action) {
        this.action = action;
        animation = null;
        restartAtCue();
    }

    private Animation animation() {
        if (animation == null) {
            int breaking = Mth.ceil(1 / destroyProgress());
            int mining = action == BlockSoundType.HIT ? Math.clamp(breaking * 3 / 5, 1, 17) : breaking;
            animation = PreviewUtils.animation("player/block/" + action.name().toLowerCase(Locale.ROOT), Map.of("mining", mining));
        }
        return animation;
    }

    @Override
    protected float length() {
        return animation().length();
    }

    @Override
    protected Map<Integer, Object> createCues() {
        Map<Integer, Object> cues = new HashMap<>();
        switch (action) {
            case PLACE -> cues.put(animation().press(0), action);
            case FALL -> cues.put(Mth.ceil(animation().reachesY(0)), action);
            case STEP -> animation().steps().forEach(tick -> cues.put(tick, action));
            case HIT, BREAK -> {
                for (int tick = animation().press(0); tick < animation().release(0); tick += 4) {
                    cues.put(tick, BlockSoundType.HIT);
                }
                if (action == BlockSoundType.BREAK) {
                    cues.put(animation().release(0), action);
                }
            }
        }
        return cues;
    }

    @Override
    protected int mainCue() {
        return cues().entrySet().stream().filter(cue -> cue.getValue() == action).mapToInt(Map.Entry::getKey).min().orElse(0);
    }

    public BlockState state() {
        return state;
    }

    @Override
    protected boolean fades() {
        return action != BlockSoundType.HIT && action != BlockSoundType.STEP;
    }

    @Override
    protected void draw(PreviewGraphics graphics, float time) {
        graphics.level(camera(), level -> {
            switch (action) {
                case PLACE -> place(level, time);
                case HIT, BREAK -> mine(level, time);
                case FALL -> fall(level, time);
                case STEP -> {
                    platform(level);
                    player.play(animation(), time).draw(level);
                }
            }
        });
    }

    private FakeCamera camera() {
        float base = surface() < 0.99f ? surface() - 0.5f : surface() - 1;
        float extra = Math.max(blockHeight() - 1.2f, 0) * 0.7f;
        return switch (action) {
            case FALL -> FakeCamera.at(3.8f + base, 0, 0.6f - base / 2);
            case STEP -> FakeCamera.at(3.55f + base, 0, 0.33f - base / 2);
            default -> FakeCamera.at(3 + extra, 0.4f, 0.55f + extra / 2);
        };
    }

    private void place(FakeLevelRenderer level, float time) {
        level.row(Blocks.SMOOTH_STONE_SLAB, -2, 3);
        boolean placed = time >= animation().press(0);
        player.play(animation(), time, placed ? ItemStack.EMPTY : blockItem()).draw(level);
        if (placed) {
            block(level, 1, 0);
        }
    }

    private void mine(FakeLevelRenderer level, float time) {
        level.row(Blocks.SMOOTH_STONE_SLAB, -2, 3);
        int started = animation().press(0);
        int stopped = animation().release(0);
        player.play(animation(), time, tool()).draw(level);
        level.particles.hitBlock(state, 1, 0, 0, started, stopped, time);
        if (action == BlockSoundType.BREAK && time >= stopped) {
            level.particles.destroyBlock(state, 1, 0, 0, time - stopped);
            if (isDouble()) {
                level.particles.destroyBlock(upperHalf(), 1, 1, 0, time - stopped);
            }
            return;
        }
        block(level, 1, 0);
        if (time >= started + 1 && time < stopped) {
            int progress = Math.min((int) ((int) (time - started) * destroyProgress() * 10), 9);
            level.cracks(state, 1, 0, 0, progress);
            if (isDouble()) {
                level.cracks(upperHalf(), 1, 1, 0, progress);
            }
        }
    }

    private void fall(FakeLevelRenderer level, float time) {
        platform(level);
        float age = time - animation().reachesY(0);
        level.hurt = age > 0 && age < 10;
        player.play(animation(), time).draw(level);
        level.hurt = false;
        level.particles.fallOnBlock(state, animation().x(time), 0, animation().z(time), 12, age);
    }

    private void platform(FakeLevelRenderer level) {
        float surface = surface();
        for (int x = -2; x <= 2; x++) {
            if (surface < 0.99f) {
                level.block(Blocks.SMOOTH_STONE_SLAB.defaultBlockState(), x, -surface - 0.5, 0);
            }
            block(level, x, -surface);
        }
    }

    private void block(FakeLevelRenderer level, double x, double y) {
        //? if >=26 {
        if (state.hasProperty(BlockStateProperties.BED_PART)) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            level.block(state.setValue(BlockStateProperties.BED_PART, BedPart.HEAD), x + facing.getStepX(), y, facing.getStepZ());
        }
        //?}
        level.block(state, x, y, 0);
        if (isDouble()) {
            level.block(upperHalf(), x, y + 1, 0);
        }
    }

    private boolean isDouble() {
        return state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF);
    }

    private BlockState upperHalf() {
        return state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
    }

    private float blockHeight() {
        VoxelShape shape = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        return isDouble() ? 2 : shape.isEmpty() ? 1 : (float) shape.max(Direction.Axis.Y);
    }

    private float surface() {
        return state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty() ? 0 : blockHeight();
    }

    private float hardness() {
        return state.getDestroySpeed(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    private boolean needsDiamond() {
        return hardness() >= 30;
    }

    private ItemStack tool() {
        return state.requiresCorrectToolForDrops() ? PreviewUtils.stack(needsDiamond() ? Items.DIAMOND_PICKAXE : Items.IRON_PICKAXE) : ItemStack.EMPTY;
    }

    private float destroyProgress() {
        float speed = !state.requiresCorrectToolForDrops() ? 1 : needsDiamond() ? 8 : 6;
        return hardness() == 0 ? 1 : speed / Math.abs(hardness()) / 30;
    }

    private ItemStack blockItem() {
        return state.getBlock().asItem() == Items.AIR ? ItemStack.EMPTY : PreviewUtils.stack(state.getBlock().asItem());
    }
}
