package dev.imb11.sounds.gui.preview;

import dev.imb11.mru.animation.Animation;
import dev.imb11.mru.animation.EntityAnimations;
import dev.imb11.sounds.SoundsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.state.BlockState;

//? if >=26 {
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
//?}
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PreviewUtils {
    public static Animation animation(String path) {
        return animation(path, Map.of());
    }

    public static Animation animation(String path, Map<String, Integer> variables) {
        return EntityAnimations.load(SoundsClient.id(path), variables);
    }

    public static ItemStack stack(Item item) {
        //? if >=26 {
        return stack(item, BuiltInRegistries.ITEM.getKey(item));
        //?} else {
        /*return new ItemStack(item);
        *///?}
    }

    //? if >=26 {
    public static ItemStack stack(Item item, Identifier model) {
        return new ItemStack(Holder.direct(item, DataComponentMap.builder().set(DataComponents.ITEM_MODEL, model).build()));
    }
    //?}

    public static ItemStack[] stacks(Item... items) {
        return Arrays.stream(items).map(item -> item == null ? ItemStack.EMPTY : stack(item)).toArray(ItemStack[]::new);
    }

    public static ItemStack potion(Item item, int color) {
        ItemStack stack = stack(item);
        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(color), List.of()/*? if >=26 {*/, Optional.empty()/*?}*/));
        return stack;
    }

    public static TextureAtlasSprite particleSprite(BlockState state) {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=26 {
        return minecraft.getModelManager().getBlockStateModelSet().getParticleMaterial(state).sprite();
        //?} else {
        /*return minecraft.getBlockRenderer().getBlockModelShaper().getParticleIcon(state);
        *///?}
    }

    public static int blockTint(BlockState state) {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=26 {
        var tint = minecraft.getBlockColors().getTintSource(state, 0);
        return tint == null ? -1 : 0xFF000000 | tint.color(state);
        //?} else {
        /*return 0xFF000000 | minecraft.getBlockColors().getColor(state, null, null, 0);
        *///?}
    }

    public static float progress(float time, float start, float duration) {
        return Math.clamp((time - start) / duration, 0, 1);
    }

    public static int count(float time, float start, float interval, int max) {
        return time < start ? 0 : Math.min((int) ((time - start) / interval) + 1, max);
    }

    public static float interpolate(float time, float... keys) {
        for (int i = 2; i < keys.length; i += 2) {
            if (time < keys[i]) {
                float progress = progress(time, keys[i - 2], keys[i] - keys[i - 2]);
                return Mth.lerp(progress * progress * (3 - 2 * progress), keys[i - 1], keys[i + 1]);
            }
        }
        return keys[keys.length - 1];
    }
}
