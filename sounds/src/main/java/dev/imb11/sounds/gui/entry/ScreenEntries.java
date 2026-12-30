package dev.imb11.sounds.gui.entry;

import dev.imb11.mru.gui.IconRenderer;
import dev.imb11.mru.gui.PickerScreen;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.dynamic.DynamicSoundGroup;
import dev.imb11.sounds.dynamic.DynamicSounds;
import dev.imb11.sounds.dynamic.SoundGroup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ScreenEntries extends DynamicEntries<MenuType<?>> {
    private static final String CHEST = "generic_9x";

    public ScreenEntries(List<DynamicSoundGroup<MenuType<?>>> groups, Consumer<@Nullable SoundGroup> reopen) {
        super(DynamicSounds.SCREENS, groups, List.of(Section.fallback("containers")), SoundsConfig.get(UISoundsConfig.class).inventoryOpenSoundEffect, reopen);
    }

    @Override
    protected IconRenderer icon(DynamicSoundGroup<MenuType<?>> group, Supplier<List<String>> keys) {
        return new ItemIcon(() -> keys.get().stream()
                .filter(key -> !key.startsWith("#"))
                .flatMap(key -> item(Identifier.parse(key)).stream())
                .findFirst()
                .orElse(Items.CHEST));
    }

    @Override
    protected List<PickerScreen.Choice> choices(List<String> selected, Map<String, Component> notes) {
        return BuiltInRegistries.MENU.keySet().stream()
                .map(id -> new PickerScreen.Choice(id.toString(), this.name(id), notes.get(id.toString()), item(id).map(item -> new ItemIcon(() -> item)).orElse(null)))
                .sorted(Comparator.comparing(choice -> choice.name().getString()))
                .toList();
    }

    private Component name(Identifier menu) {
        String path = menu.getPath();
        if (path.startsWith(CHEST)) {
            return this.text("chest", path.substring(CHEST.length()));
        }
        if (path.equals("merchant")) {
            return Component.translatable("entity.minecraft.villager");
        }
        return item(menu).map(item -> Component.translatable(item.getDescriptionId())).orElseGet(() -> Component.literal(humanize(path)));
    }

    private static Optional<Item> item(Identifier menu) {
        return switch (menu.getPath()) {
            case "generic_9x1", "generic_9x2", "generic_9x3", "generic_9x4", "generic_9x5", "generic_9x6" -> Optional.of(Items.CHEST);
            case "generic_3x3" -> Optional.of(Items.DISPENSER);
            case "crafter_3x3" -> Optional.of(Items.CRAFTER);
            case "crafting" -> Optional.of(Items.CRAFTING_TABLE);
            case "enchantment" -> Optional.of(Items.ENCHANTING_TABLE);
            case "smithing" -> Optional.of(Items.SMITHING_TABLE);
            case "merchant" -> Optional.of(Items.EMERALD);
            default -> BuiltInRegistries.ITEM.getOptional(menu);
        };
    }
}
