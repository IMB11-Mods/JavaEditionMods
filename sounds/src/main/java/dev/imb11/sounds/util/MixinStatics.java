package dev.imb11.sounds.util;

import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.dynamic.DynamicSoundHelper;
import dev.imb11.sounds.sound.context.ItemStackSoundContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
//? if >=26.4 {
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
//?}
//? if <26.3 {
/*import org.lwjgl.glfw.GLFW;
*///?} else {
import com.mojang.blaze3d.platform.InputConstants;
//?}

import java.util.HashSet;

public class MixinStatics {
    public static Slot CURRENT_SLOT;
    public static Slot DELETE_ITEM_SLOT;
    public static boolean temporarilyDisableInventorySounds = false;
    public static boolean hasOpenedInventorioScreen = false;
    public static final HashSet<Identifier> FOUND_SOUND_EVENTS = new HashSet<>();
    public static ContainerInput previousAction;
    private static long dropSoundCooldownTime = 0L;
    //? if >=26.4 {
    public static final ThreadLocal<BlockSoundSet> PENDING_BLOCK_SOUNDS = new ThreadLocal<>();

    public static Optional<Holder<BlockSoundSet>> applyPendingBlockSounds(Optional<Holder<BlockSoundSet>> sounds) {
        BlockSoundSet pending = PENDING_BLOCK_SOUNDS.get();
        PENDING_BLOCK_SOUNDS.remove();
        return pending == null ? sounds : Optional.of(Holder.direct(pending));
    }
    //?}

    public static long itemSoundCooldown() {
        UISoundsConfig config = SoundsConfig.get(UISoundsConfig.class);
        return config.enableItemSoundCooldown ? (long) (config.itemSoundCooldown * 1000) : 0;
    }

    public static void playItemDropSound(ItemStack stack) {
        if (hasOpenedInventorioScreen) {
            dropSoundCooldownTime = System.currentTimeMillis() + itemSoundCooldown();
            hasOpenedInventorioScreen = false;
            return;
        }
        if (dropSoundCooldownTime > System.currentTimeMillis()) return;
        dropSoundCooldownTime = System.currentTimeMillis() + itemSoundCooldown();

        if (previousAction == ContainerInput.QUICK_MOVE) {
            previousAction = null;
            return;
        }

        SoundsConfig.get(UISoundsConfig.class).itemDropSoundEffect.playDynamicSound(stack, ItemStackSoundContext.of(DynamicSoundHelper.BlockSoundType.FALL));
    }

    public static boolean isNotSpecialKey(int keycode) {
        return switch (keycode) {
            //? if <26.3 {
            /*case GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT, GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL, GLFW.GLFW_KEY_CAPS_LOCK, GLFW.GLFW_KEY_TAB, GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_INSERT, GLFW.GLFW_KEY_DELETE, GLFW.GLFW_KEY_END, GLFW.GLFW_KEY_HOME, GLFW.GLFW_KEY_PAGE_DOWN, GLFW.GLFW_KEY_PAGE_UP, GLFW.GLFW_KEY_PAUSE, GLFW.GLFW_KEY_SCROLL_LOCK, GLFW.GLFW_KEY_PRINT_SCREEN, GLFW.GLFW_KEY_ESCAPE, GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT, GLFW.GLFW_KEY_NUM_LOCK, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_F1, GLFW.GLFW_KEY_F2, GLFW.GLFW_KEY_F3, GLFW.GLFW_KEY_F4, GLFW.GLFW_KEY_F5, GLFW.GLFW_KEY_F6, GLFW.GLFW_KEY_F7, GLFW.GLFW_KEY_F8, GLFW.GLFW_KEY_F9, GLFW.GLFW_KEY_F10, GLFW.GLFW_KEY_F11, GLFW.GLFW_KEY_F12 ->
            *///?} else {
            case InputConstants.KEY_LSHIFT, InputConstants.KEY_RSHIFT, InputConstants.KEY_LCONTROL, InputConstants.KEY_RCONTROL, InputConstants.KEY_CAPSLOCK, InputConstants.KEY_TAB, InputConstants.KEY_RETURN, InputConstants.KEY_INSERT, InputConstants.KEY_DELETE, InputConstants.KEY_END, InputConstants.KEY_HOME, InputConstants.KEY_PAGEDOWN, InputConstants.KEY_PAGEUP, InputConstants.KEY_PAUSE, InputConstants.KEY_SCROLLLOCK, InputConstants.KEY_PRINTSCREEN, InputConstants.KEY_ESCAPE, InputConstants.KEY_LALT, InputConstants.KEY_RALT, InputConstants.KEY_NUMLOCK, InputConstants.KEYCODE_NUMPADENTER, InputConstants.KEY_F1, InputConstants.KEY_F2, InputConstants.KEY_F3, InputConstants.KEY_F4, InputConstants.KEY_F5, InputConstants.KEY_F6, InputConstants.KEY_F7, InputConstants.KEY_F8, InputConstants.KEY_F9, InputConstants.KEY_F10, InputConstants.KEY_F11, InputConstants.KEY_F12 ->
            //?}
                    false;
            default -> true;
        };
    }
}
