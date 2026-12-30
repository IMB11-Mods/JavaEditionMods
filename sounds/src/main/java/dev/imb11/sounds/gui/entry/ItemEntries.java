package dev.imb11.sounds.gui.entry;

import dev.imb11.mru.gui.IconRenderer;
import dev.imb11.mru.gui.PickerScreen;
import dev.imb11.mru.yacl.entry.Entry;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.dynamic.DynamicSoundGroup;
import dev.imb11.sounds.dynamic.DynamicSounds;
import dev.imb11.sounds.dynamic.SoundGroup;
import dev.imb11.sounds.dynamic.TagPairHelper;
import dev.imb11.sounds.gui.preview.Preview;
import dev.imb11.sounds.gui.preview.PreviewUtils;
import dev.imb11.sounds.gui.preview.impl.InventoryPreviews;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class ItemEntries extends DynamicEntries<Item> {
    private static final List<Section> SECTIONS = List.of(
            Section.of("equipment", "equipment|elytra|trident|^bows$|fishing_rods|flint_and_steel"),
            Section.of("food", "food|meat|^bowl$"),
            Section.of("transport", "boat|raft|minecart"),
            Section.fallback("materials")
    );

    private final Map<Identifier, List<Item>> tags = ItemTags.get();

    public ItemEntries(List<DynamicSoundGroup<Item>> groups, Consumer<@Nullable SoundGroup> reopen) {
        super(DynamicSounds.ITEMS, groups, SECTIONS, SoundsConfig.get(UISoundsConfig.class).itemClickSoundEffect, reopen);
    }

    @Override
    protected boolean isHidden(DynamicSoundGroup<Item> group) {
        List<Item> items = this.allItems(group.keys).toList();
        return !group.isCustom() && !items.isEmpty() && items.stream().allMatch(ItemEntries::isBlock);
    }

    @Override
    protected Component count(List<String> keys) {
        return this.count(this.items(keys).toList().size());
    }

    @Override
    protected IconRenderer icon(DynamicSoundGroup<Item> group, Supplier<List<String>> keys) {
        return new ItemIcon(() -> find(group.name()).or(() -> this.items(keys.get()).findFirst()).orElse(Items.BUNDLE));
    }

    @Override
    protected Preview preview(Supplier<List<String>> keys) {
        return InventoryPreviews.items(() -> this.items(keys.get()).toList());
    }

    @Override
    protected List<Entry> extraEntries() {
        UISoundsConfig config = SoundsConfig.get(UISoundsConfig.class);
        return List.of(SoundEntries.list(
                "ignoredItems", SoundEntries.description("ignoredItems"), ignored -> this.count(ignored.size()),
                () -> List.copyOf(config.ignoredItems), value -> config.ignoredItems = new ArrayList<>(value),
                () -> itemChoices(item -> true, Map.of())
        ));
    }

    @Override
    protected List<PickerScreen.Choice> choices(List<String> selected, Map<String, Component> notes) {
        Map<String, Component> itemNotes = new HashMap<>(notes);
        notes.forEach((key, note) -> {
            if (isTag(key)) {
                this.items(List.of(key)).forEach(item -> itemNotes.putIfAbsent(id(item), note));
            }
        });

        List<PickerScreen.Choice> choices = new ArrayList<>(itemChoices(item -> !isBlock(item), itemNotes));
        Stream.concat(this.tags.keySet().stream().map(tag -> "#" + tag), selected.stream().filter(ItemEntries::isTag)).distinct().sorted().forEach(tag -> {
            List<Item> items = this.items(List.of(tag)).toList();
            if (!items.isEmpty()) {
                choices.add(new PickerScreen.Choice(tag, Component.literal(tag), notes.get(tag), new ItemIcon(() -> items.get(0)), () -> items.stream().map(PreviewUtils::stack).toList()));
            } else if (selected.contains(tag)) {
                choices.add(new PickerScreen.Choice(tag, Component.literal(tag), notes.get(tag), null));
            }
        });
        return choices;
    }

    private static List<PickerScreen.Choice> itemChoices(Predicate<Item> filter, Map<String, Component> notes) {
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> item != Items.AIR)
                .filter(filter)
                .map(item -> new PickerScreen.Choice(id(item), Component.translatable(item.getDescriptionId()), notes.get(id(item)), new ItemIcon(() -> item)))
                .sorted(Comparator.comparing(choice -> choice.name().getString()))
                .toList();
    }

    private Stream<Item> items(List<String> keys) {
        return this.allItems(keys).filter(item -> !isBlock(item)).distinct();
    }

    private Stream<Item> allItems(List<String> keys) {
        return keys.stream().flatMap(key -> isTag(key) ? this.tags.getOrDefault(Identifier.parse(key.substring(1)), List.of()).stream() : find(key).stream());
    }

    private static Optional<Item> find(String id) {
        return BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(id));
    }

    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static boolean isTag(String key) {
        return key.startsWith("#");
    }

    private static boolean isBlock(Item item) {
        return TagPairHelper.isControlledByBlocks(item) || item instanceof BlockItem blockItem && item.getDescriptionId().equals(blockItem.getBlock().getDescriptionId());
    }
}
