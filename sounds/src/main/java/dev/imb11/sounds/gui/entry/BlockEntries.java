package dev.imb11.sounds.gui.entry;

import dev.imb11.mru.gui.PickerScreen;
import dev.imb11.mru.yacl.entry.Entry;
import dev.imb11.mru.yacl.entry.EntrySection;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.WorldSoundsConfig;
import dev.imb11.sounds.dynamic.BlockSoundGroup;
import dev.imb11.sounds.dynamic.DynamicSoundHelper.BlockSoundType;
import dev.imb11.sounds.dynamic.TagPairHelper;
import dev.imb11.sounds.gui.SoundsConfigScreen;
import dev.imb11.sounds.gui.preview.PreviewSounds;
import dev.imb11.sounds.gui.preview.Previews;
import dev.imb11.sounds.gui.preview.impl.BlockPreview;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Pattern;

public class BlockEntries {
    private static final List<BlockSoundType> SOUND_ORDER = List.of(BlockSoundType.BREAK, BlockSoundType.STEP, BlockSoundType.PLACE, BlockSoundType.HIT, BlockSoundType.FALL);

    private final Map<BlockSoundGroup, Option<List<String>>> blockOptions = new LinkedHashMap<>();
    private final Map<Section, List<Entry>> sections = new EnumMap<>(Section.class);

    public BlockEntries(List<BlockSoundGroup> groups) {
        for (BlockSoundGroup group : groups) {
            this.sections.computeIfAbsent(Section.of(group.name()), section -> new ArrayList<>()).add(this.entry(group));
        }
    }

    public List<EntrySection> sections() {
        List<EntrySection> sections = new ArrayList<>();
        this.sections.forEach((section, entries) -> {
            entries.sort(Comparator.comparing(entry -> entry.name().getString()));
            sections.add(new EntrySection(Component.translatable("sounds.config.blocks." + section.name().toLowerCase(Locale.ROOT)), entries, true));
        });
        sections.add(new EntrySection(Component.translatable("sounds.config.blocks.other"), List.of(this.ignoredBlocks()), false));
        return sections;
    }

    private Entry entry(BlockSoundGroup group) {
        BlockSoundGroup defaultGroup = TagPairHelper.getDefaultGroup(group.id());
        BlockSoundGroup defaults = defaultGroup == null ? TagPairHelper.getGroup(group.id()) : defaultGroup;
        Component name = groupName(group);

        Option<Float> volume = SoundOptions.volume(defaults.volume, () -> group.volume, value -> group.volume = value);
        Option<Float> pitch = SoundOptions.pitch(defaults.pitch, () -> group.pitch, value -> group.pitch = value);
        Option<List<String>> blocks = SoundOptions.list(
                Component.translatable("sounds.config.blocks.edit"),
                OptionDescription.of(Component.translatable("sounds.config.blocks.edit.description")),
                "sounds.config.blocks.count",
                defaults.blocks, () -> group.blocks, value -> group.blocks = value,
                Component.translatable("sounds.config.blocks.picker", name),
                Component.translatable("sounds.config.blocks.picker.hint"),
                () -> this.choices(this.blockOptions.get(group).pendingValue(), group),
                this::setBlocks
        );
        this.blockOptions.put(group, blocks);

        List<BlockPreview> previews = new ArrayList<>();
        Map<BlockSoundType, Option<Identifier>> sounds = new EnumMap<>(BlockSoundType.class);
        BlockPreview entryPreview = Previews.block(icon(group, blocks.pendingValue()), BlockSoundType.STEP);
        previews.add(entryPreview);

        for (BlockSoundType type : SOUND_ORDER) {
            BlockPreview preview = Previews.block(icon(group, blocks.pendingValue()), type);
            previews.add(preview);
            Consumer<Identifier> onSelect = sound -> {
                PreviewSounds.playBlock(type, sound, volume.pendingValue(), pitch.pendingValue());
                preview.restartAtCue();
            };
            String key = "sounds.config.blocks." + type.name().toLowerCase(Locale.ROOT);
            sounds.put(type, SoundOptions.sound(
                    Component.translatable(key),
                    OptionDescription.createBuilder().text(Component.translatable(key + ".description")).customImage(preview).build(),
                    Component.translatable(key + ".picker", name),
                    defaults.sounds.get(type), () -> group.sounds.get(type), value -> group.sounds.put(type, value),
                    onSelect
            ));
        }
        blocks.addListener((option, value) -> previews.forEach(preview -> preview.setBlock(icon(group, option.pendingValue()))));

        List<Option<?>> settings = new ArrayList<>();
        SOUND_ORDER.forEach(type -> settings.add(sounds.get(type)));
        settings.addAll(List.of(volume, pitch, blocks));
        Option<Boolean> enabled = SoundEntries.enabled(defaults.enabled, () -> group.enabled, value -> group.enabled = value, settings);
        previews.forEach(preview -> preview.channel(SoundsConfigScreen.class).speaker(subject -> {
            if (enabled.pendingValue()) {
                BlockSoundType type = (BlockSoundType) subject;
                PreviewSounds.playBlock(type, sounds.get(type).pendingValue(), volume.pendingValue(), pitch.pendingValue());
            }
        }));
        List<Option<?>> options = new ArrayList<>(List.of(enabled));
        options.addAll(settings);

        return Entry.builder(name)
                .description(OptionDescription.createBuilder().text(Component.translatable("sounds.config.blocks.description")).customImage(entryPreview).build())
                .toggle(enabled)
                .options(options)
                .icon(new BlockIcon(() -> icon(group, blocks.pendingValue())))
                .note(() -> Component.translatable("sounds.config.blocks.count", blocks.pendingValue().size()))
                .preview(() -> {
                    PreviewSounds.playBlock(BlockSoundType.PLACE, sounds.get(BlockSoundType.PLACE).pendingValue(), volume.pendingValue(), pitch.pendingValue());
                    entryPreview.show(BlockSoundType.PLACE);
                })
                .build();
    }

    private Entry ignoredBlocks() {
        WorldSoundsConfig config = SoundsConfig.get(WorldSoundsConfig.class);
        return SoundEntries.list(
                "ignoredBlocks", OptionDescription.of(Component.translatable("sounds.config.option.description.ignoredBlocks")), "sounds.config.blocks.count",
                () -> List.copyOf(config.ignoredBlocks), value -> config.ignoredBlocks = new ArrayList<>(value),
                () -> this.choices(List.of(), null)
        );
    }

    private void setBlocks(Option<List<String>> option, List<String> blocks) {
        List<String> added = blocks.stream().filter(block -> !option.pendingValue().contains(block)).toList();
        option.requestSet(blocks);
        for (Option<List<String>> other : this.blockOptions.values()) {
            if (other != option && other.pendingValue().stream().anyMatch(added::contains)) {
                other.requestSet(other.pendingValue().stream().filter(block -> !added.contains(block)).toList());
            }
        }
    }

    private List<PickerScreen.Choice> choices(List<String> selected, @Nullable BlockSoundGroup group) {
        Map<String, Component> notes = new LinkedHashMap<>();
        this.blockOptions.forEach((other, option) -> {
            if (other != group) {
                option.pendingValue().forEach(block -> notes.put(block, groupName(other)));
            }
        });

        List<PickerScreen.Choice> choices = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            BlockState state = block.defaultBlockState();
            if (!state.isAir()) {
                String id = BuiltInRegistries.BLOCK.getKey(block).toString();
                choices.add(new PickerScreen.Choice(id, block.getName(), notes.get(id), new BlockIcon(() -> state)));
            }
        }
        choices.sort(Comparator.comparing(choice -> choice.name().getString()));
        selected.stream()
                .filter(block -> block.startsWith("#"))
                .forEach(tag -> choices.add(new PickerScreen.Choice(tag, Component.literal(tag), null, null)));
        return choices;
    }

    private static BlockState icon(BlockSoundGroup group, List<String> blocks) {
        return BuiltInRegistries.BLOCK.getOptional(Identifier.withDefaultNamespace(group.name()))
                .map(Block::defaultBlockState)
                .orElseGet(() -> blocks.stream()
                        .filter(block -> !block.startsWith("#"))
                        .flatMap(block -> BuiltInRegistries.BLOCK.getOptional(Identifier.parse(block)).stream())
                        .map(Block::defaultBlockState)
                        .min(Comparator.comparing(state -> !state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)))
                        .orElse(Blocks.STONE.defaultBlockState()));
    }

    private static Component groupName(BlockSoundGroup group) {
        String name = group.name().replace("_object", "_doors_&_fences").replace('_', ' ');
        return Component.translatableWithFallback("sounds.blocks." + group.name(), name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1));
    }

    private enum Section {
        STONE(""),
        WOOD("log|planks|object"),
        LEAVES("leaves"),
        METAL("ore$|gold|^iron|metal|emerald|lapis"),
        GLASS("ice|glass"),
        FURNITURE("barrel|hive|shelf|chest|loom"),
        GROUND("^clay$|gravel|hay|magma");

        private final Pattern pattern;

        Section(String pattern) {
            this.pattern = Pattern.compile(pattern);
        }

        private static Section of(String name) {
            for (Section section : values()) {
                if (section != STONE && section.pattern.matcher(name).find()) {
                    return section;
                }
            }
            return STONE;
        }
    }
}
