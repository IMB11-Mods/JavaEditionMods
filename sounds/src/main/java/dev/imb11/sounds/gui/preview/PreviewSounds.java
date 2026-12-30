package dev.imb11.sounds.gui.preview;

import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.api.SoundDefinition;
import dev.imb11.sounds.api.config.ConfiguredSimpleSoundInstance;
import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.imb11.sounds.api.config.DynamicConfiguredSound;
import dev.imb11.sounds.config.ChatSoundsConfig;
import dev.imb11.sounds.config.EventSoundsConfig;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.config.WorldSoundsConfig;
import dev.imb11.sounds.dynamic.BlockSoundGroup;
import dev.imb11.sounds.dynamic.DynamicSoundHelper.BlockSoundType;
import dev.imb11.sounds.dynamic.TagPairHelper;
import dev.imb11.sounds.sound.context.ItemStackSoundContext;
import dev.imb11.sounds.sound.context.RepeaterSoundContext;
import dev.imb11.sounds.sound.context.ScreenHandlerSoundContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class PreviewSounds {
    public static void play(String id, Object subject) {
        if (subject instanceof BlockState state) {
            playBlock(state, BlockSoundType.STEP);
        } else if (subject instanceof SoundEvent event) {
            //~ if >=26 'getLocation()' -> 'location()'
            play(event.location(), 0.2f, 1.4f);
        } else if (id.equals("enableEnderpearlVariety")) {
            //~ if >=26 'getLocation()' -> 'location()'
            play(SoundEvents.CHORUS_FRUIT_TELEPORT.location(), 0.8f, 1);
        } else {
            ConfiguredSound sound = sound(id);
            if (sound.enabled) {
                play(sound, sound.soundEvent, sound.volume, sound.pitch, sound instanceof DynamicConfiguredSound<?, ?> dynamic && dynamic.enableDynamicSounds, subject);
            }
        }
    }

    public static void play(ConfiguredSound sound, Identifier event, float volume, float pitch, boolean dynamic, Object subject) {
        if (subject instanceof VolumeAndPitch adjustment) {
            play(event, volume * adjustment.volume(), pitch * adjustment.pitch());
        } else if (dynamic && subject instanceof ItemStack stack && !stack.isEmpty()) {
            play(ItemStackSoundContext.of(itemSoundType(sound.id)).handleContext(stack, event, pitch, volume));
        } else if (dynamic && subject instanceof Integer delay) {
            play(RepeaterSoundContext.of().handleContext(delay, event, pitch, volume));
        } else if (dynamic && subject instanceof MenuType<?> menu) {
            SoundDefinition<MenuType<?>> definition = ScreenHandlerSoundContext.getDefinition(menu);
            if (definition == null) {
                play(event, volume, pitch);
            } else {
                play(definition.getSoundEvent(), definition.getVolume().orElse(volume), definition.getPitch().orElse(pitch));
            }
        } else {
            play(event, volume, pitch);
        }
    }

    public static void playBlock(BlockState state, BlockSoundType type) {
        Identifier block = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        BlockSoundGroup group = TagPairHelper.getDefaultGroupOf(block);
        if (group == null) {
            ConfiguredSimpleSoundInstance sound = ItemStackSoundContext.of(type).handleContext(PreviewUtils.stack(state.getBlock().asItem()), Identifier.withDefaultNamespace("block.stone.place"), 1, 1);
            //~ if >=26 'getLocation' -> 'getIdentifier'
            playBlock(type, sound.getIdentifier(), 1, 1);
        } else {
            playBlock(type, group.sounds.get(type), group.volume, group.pitch);
        }
    }

    public static void playBlock(BlockSoundType type, Identifier sound, float volume, float pitch) {
        switch (type) {
            case PLACE, BREAK -> playBlock(sound, (volume + 1) / 2, pitch * 0.8f);
            case HIT -> playBlock(sound, (volume + 1) / 8, pitch * 0.5f);
            case STEP -> playBlock(sound, volume * 0.15f, pitch);
            case FALL -> playBlock(sound, volume * 0.5f, pitch * 0.75f);
        }
    }

    private static void playBlock(Identifier sound, float volume, float pitch) {
        play(new SimpleSoundInstance(sound, SoundSource.BLOCKS, volume, pitch, SoundsClient.RANDOM, false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }

    public static void play(Identifier sound, float volume, float pitch) {
        play(ConfiguredSimpleSoundInstance.forUI(sound, pitch, volume));
    }

    private static void play(SoundInstance sound) {
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    private static BlockSoundType itemSoundType(String id) {
        return switch (id) {
            case "hotbarPick" -> BlockSoundType.STEP;
            case "itemDelete" -> BlockSoundType.HIT;
            case "itemDrop", "plantPotFill" -> BlockSoundType.FALL;
            default -> BlockSoundType.PLACE;
        };
    }

    private static ConfiguredSound sound(String id) {
        UISoundsConfig ui = SoundsConfig.get(UISoundsConfig.class);
        WorldSoundsConfig world = SoundsConfig.get(WorldSoundsConfig.class);
        ChatSoundsConfig chat = SoundsConfig.get(ChatSoundsConfig.class);
        EventSoundsConfig events = SoundsConfig.get(EventSoundsConfig.class);
        return switch (id) {
            case "hotbarScroll", "ignoreEmptyHotbarSlots", "profileMinimal" -> ui.hotbarScrollSoundEffect;
            case "hotbarPick" -> ui.hotbarPickSoundEffect;
            case "itemDrag" -> ui.itemDragSoundEffect;
            case "itemDrop" -> ui.itemDropSoundEffect;
            case "itemCopy" -> ui.itemCopySoundEffect;
            case "itemDelete" -> ui.itemDeleteSoundEffect;
            case "inventoryOpen" -> ui.inventoryOpenSoundEffect;
            case "inventoryClose" -> ui.inventoryCloseSoundEffect;
            case "inventoryScroll" -> ui.inventoryScrollSoundEffect;
            case "typing" -> ui.typingSoundEffect;
            case "swordSwoosh" -> world.swordSwooshSoundEffect;
            case "bowPull" -> world.bowPullSoundEffect;
            case "repeaterUse" -> world.repeaterUseSoundEffect;
            case "daylightDetectorUse" -> world.daylightDetectorUseSoundEffect;
            case "jukeboxUse" -> world.jukeboxUseSoundEffect;
            case "furnaceMinecartFuel" -> world.furnaceMinecartFuelSoundEffect;
            case "plantPotFill" -> world.plantPotFillSoundEffect;
            case "cakeEat" -> world.cakeEatSoundEffect;
            case "frostWalker" -> world.frostWalkerSoundEffect;
            case "leadSnapping" -> world.leadSnappingSoundEffect;
            case "message", "ignoreSystemChats", "chatSoundCooldown" -> chat.messageSoundEffect;
            case "mention" -> chat.mentionSoundEffect;
            case "positiveStatusEffectGain" -> events.positiveStatusEffectGainSoundEffect;
            case "positiveStatusEffectLose" -> events.positiveStatusEffectLoseSoundEffect;
            case "negativeStatusEffectGain" -> events.negativeStatusEffectGainSoundEffect;
            case "negativeStatusEffectLose" -> events.negativeStatusEffectLoseSoundEffect;
            default -> ui.itemClickSoundEffect;
        };
    }
}
