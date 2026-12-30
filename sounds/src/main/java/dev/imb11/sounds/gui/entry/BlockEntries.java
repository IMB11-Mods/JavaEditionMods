package dev.imb11.sounds.gui.entry;

import dev.imb11.mru.gui.PickerScreen;
import dev.imb11.mru.yacl.entry.Entry;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.WorldSoundsConfig;
import dev.imb11.sounds.dynamic.BlockSoundGroup;
import dev.imb11.sounds.dynamic.DynamicSoundHelper.BlockSoundType;
import dev.imb11.sounds.dynamic.SoundGroup;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public class BlockEntries extends GroupEntries<BlockSoundGroup> {
    private static final List<BlockSoundType> SOUND_ORDER = List.of(BlockSoundType.BREAK, BlockSoundType.STEP, BlockSoundType.PLACE, BlockSoundType.HIT, BlockSoundType.FALL);
    private static final List<Section> SECTIONS = List.of(
            Section.fallback("stone"),
            Section.of("wood", "log|planks|object"),
            Section.of("leaves", "leaves"),
            Section.of("metal", "ore$|gold|^iron|metal|emerald|lapis"),
            Section.of("glass", "ice|glass"),
            Section.of("furniture", "barrel|hive|shelf|chest|loom"),
            Section.of("ground", "^clay$|gravel|hay|magma")
    );

    public BlockEntries(List<BlockSoundGroup> groups, Consumer<@Nullable SoundGroup> reopen) {
        super("blocks", groups, SECTIONS, reopen);
    }

    @Override
    protected boolean isAvailable(String name) {
        return BlockSoundGroup.isAvailable(name);
    }

    @Override
    protected BlockSoundGroup create(String name) {
        return BlockSoundGroup.create(name);
    }

    @Override
    protected String displayName(BlockSoundGroup group) {
        return group.isCustom() ? group.name() : group.name().replace("_object", "_doors_&_fences");
    }

    @Override
    protected Entry.Builder entry(BlockSoundGroup group) {
        BlockSoundGroup defaults = Objects.requireNonNullElseGet(group.defaults(), group::saved);
        Component name = this.groupName(group);

        Option<Float> volume = SoundOptions.volume(defaults.volume, () -> group.volume, value -> group.volume = value);
        Option<Float> pitch = SoundOptions.pitch(defaults.pitch, () -> group.pitch, value -> group.pitch = value);
        Option<List<String>> blocks = this.keys(group, defaults.keys);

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
                .note(() -> this.count(blocks.pendingValue()))
                .preview(() -> {
                    PreviewSounds.playBlock(BlockSoundType.PLACE, sounds.get(BlockSoundType.PLACE).pendingValue(), volume.pendingValue(), pitch.pendingValue());
                    entryPreview.show(BlockSoundType.PLACE);
                });
    }

    @Override
    protected List<Entry> extraEntries() {
        WorldSoundsConfig config = SoundsConfig.get(WorldSoundsConfig.class);
        return List.of(SoundEntries.list(
                "ignoredBlocks", OptionDescription.of(Component.translatable("sounds.config.option.description.ignoredBlocks")), this::count,
                () -> List.copyOf(config.ignoredBlocks), value -> config.ignoredBlocks = new ArrayList<>(value),
                () -> this.choices(List.of(), this.notes(null))
        ));
    }

    @Override
    protected List<PickerScreen.Choice> choices(List<String> selected, Map<String, Component> notes) {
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
}
