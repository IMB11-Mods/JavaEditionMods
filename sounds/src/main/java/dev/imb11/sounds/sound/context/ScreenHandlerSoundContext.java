package dev.imb11.sounds.sound.context;

import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.api.SoundDefinition;
import dev.imb11.sounds.api.config.ConfiguredSimpleSoundInstance;
import dev.imb11.sounds.api.context.DynamicSoundContext;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.dynamic.DynamicSoundHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public class ScreenHandlerSoundContext implements DynamicSoundContext<AbstractContainerMenu> {

    private final boolean isOpening;

    public ScreenHandlerSoundContext() {
        this(true);
    }

    public ScreenHandlerSoundContext(boolean isOpening) {
        this.isOpening = isOpening;
    }

    public static ScreenHandlerSoundContext of(boolean isOpening) {
        return new ScreenHandlerSoundContext(isOpening);
    }

    public static @Nullable SoundDefinition<MenuType<?>> getDefinition(MenuType<?> type) {
        for (SoundDefinition<MenuType<?>> definition : DynamicSoundHelper.<MenuType<?>>getDefinitions("screens")) {
            if (definition.getKeys().isValid(type)) {
                return definition;
            }
        }
        return null;
    }

    @Override
    public ConfiguredSimpleSoundInstance handleContext(AbstractContainerMenu context, Identifier fallback, float pitch, float volume) {
        Identifier soundEvent = null;
        try {
            var type = context.getType();
            SoundDefinition<MenuType<?>> definition = getDefinition(type);
            if (definition != null) {
                soundEvent = definition.getSoundEvent();

                if (definition.getPitch().isPresent()) {
                    pitch = definition.getPitch().get();
                }

                if (definition.getVolume().isPresent()) {
                    volume = definition.getVolume().get();
                }
            }
        } catch (Exception ignored) {
            SoundsClient.LOGGER.debug("Screen of type {} has no declared ScreenHandlerType - ignoring.", context.getClass().getName());
        }

        if (isOpening) {
            fallback = SoundsConfig.get(UISoundsConfig.class).inventoryOpenSoundEffect.getSoundEvent();
        } else {
            fallback = SoundsConfig.get(UISoundsConfig.class).inventoryCloseSoundEffect.getSoundEvent();
        }

        if (soundEvent == null) {
            soundEvent = fallback;
        }

        return createSoundInstance(soundEvent, pitch, volume, false);
    }
}
