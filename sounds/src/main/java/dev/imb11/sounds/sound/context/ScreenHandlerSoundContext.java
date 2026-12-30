package dev.imb11.sounds.sound.context;

import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.api.SoundDefinition;
import dev.imb11.sounds.api.config.ConfiguredSimpleSoundInstance;
import dev.imb11.sounds.api.context.DynamicSoundContext;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.dynamic.DynamicSounds;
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
        for (SoundDefinition<MenuType<?>> definition : DynamicSounds.SCREENS.getDefinitions()) {
            if (definition.getKeys().isValid(type)) {
                return definition;
            }
        }
        return null;
    }

    @Override
    public ConfiguredSimpleSoundInstance handleContext(AbstractContainerMenu context, Identifier fallback, float pitch, float volume) {
        UISoundsConfig config = SoundsConfig.get(UISoundsConfig.class);
        Identifier soundEvent = (isOpening ? config.inventoryOpenSoundEffect : config.inventoryCloseSoundEffect).getSoundEvent();
        try {
            SoundDefinition<MenuType<?>> definition = getDefinition(context.getType());
            if (definition != null) {
                soundEvent = definition.getSoundEvent();
                pitch = definition.getPitch().orElse(pitch);
                volume = definition.getVolume().orElse(volume);
            }
        } catch (Exception ignored) {
            SoundsClient.LOGGER.debug("Screen of type {} has no declared ScreenHandlerType - ignoring.", context.getClass().getName());
        }

        return createSoundInstance(soundEvent, pitch, volume, false);
    }
}
