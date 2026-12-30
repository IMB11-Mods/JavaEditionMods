package dev.imb11.sounds.dynamic;

import com.mojang.datafixers.util.Either;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.api.SoundDefinition;
import dev.imb11.sounds.api.config.TagPair;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.WorldSoundsConfig;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

//? fabric
import net.fabricmc.fabric.api.tag.client.v1.ClientTags;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class TagPairHelper {
    private static volatile BlockSounds BLOCK_SOUNDS = new BlockSounds(Map.of(), Map.of(), Set.of());
    private static volatile Map<Identifier, TagPair> BLOCK_CACHE = Map.of();
    private static final HashMap<ResourceKey<Item>, SoundDefinition<Item>> ITEM_CACHE = new HashMap<>();
    private static final HashMap<TagKey<Item>, SoundDefinition<Item>> ITEM_TAG_CACHE = new HashMap<>();

    static void load(ResourceManager manager) {
        Map<Identifier, TagPair> active = new TreeMap<>();
        Map<Identifier, TagPair> defaults = new TreeMap<>();
        Set<Identifier> edited = new HashSet<>();

        BlockSoundGroup.FILES.listMatchingResourceStacks(manager).forEach((id, resources) -> {
            for (Resource resource : resources) {
                SoundsReloadListener.read(id, resource, TagPair.CODEC).ifPresent(tagPair -> {
                    active.put(id, tagPair);
                    if (resource.sourcePackId().equals(ProfilePack.ID)) {
                        edited.add(id);
                    } else {
                        defaults.put(id, tagPair);
                    }
                });
            }
        });

        BLOCK_SOUNDS = new BlockSounds(active, defaults, edited);
    }

    public static Collection<TagPair> getAllTagPairs() {
        return BLOCK_SOUNDS.active().values();
    }

    public static List<BlockSoundGroup> getGroups() {
        return BLOCK_SOUNDS.active().keySet().stream().map(TagPairHelper::getGroup).toList();
    }

    public static @Nullable BlockSoundGroup getGroup(Identifier id) {
        TagPair pair = BLOCK_SOUNDS.active().get(id);
        return pair == null ? null : new BlockSoundGroup(id, pair, isEnabled(id, pair));
    }

    public static @Nullable BlockSoundGroup getDefaultGroup(Identifier id) {
        TagPair pair = BLOCK_SOUNDS.defaults().get(id);
        return pair == null ? null : new BlockSoundGroup(id, pair, pair.isEnabled() && !blocksDisabled());
    }

    public static @Nullable BlockSoundGroup getDefaultGroupOf(Identifier block) {
        return BLOCK_SOUNDS.defaults().keySet().stream()
                .map(TagPairHelper::getDefaultGroup)
                .filter(group -> group.keys.contains(block.toString()))
                .findFirst()
                .orElse(null);
    }

    private static boolean isEnabled(Identifier id, TagPair pair) {
        return pair.isEnabled() && (BLOCK_SOUNDS.edited().contains(id) || !blocksDisabled());
    }

    private static boolean blocksDisabled() {
        return SoundsConfig.get(WorldSoundsConfig.class).disableBlocksEntirely;
    }

    public static void buildCache() {
        SoundsClient.LOGGER.info("Building tag cache.");
        ITEM_TAG_CACHE.clear();
        ITEM_CACHE.clear();
        Map<Identifier, TagPair> blocks = new HashMap<>();
        for (Entry<Identifier, TagPair> entry : BLOCK_SOUNDS.active().entrySet()) {
            TagPair val = entry.getValue();
            if (!isEnabled(entry.getKey(), val)) {
                continue;
            }
            for (Either<ResourceKey<Block>, TagKey<Block>> registryKeyTagKeyEither : val.getKeys().getInternalList()) {
                if(registryKeyTagKeyEither.left().isPresent()) {
                    //~ if >=26 'location()' -> 'identifier()'
                    blocks.put(registryKeyTagKeyEither.left().get().identifier(), val);
                } else if(registryKeyTagKeyEither.right().isPresent()) {
                    //? fabric {
                    ClientTags.getOrCreateLocalTag(registryKeyTagKeyEither.right().get()).forEach(identifier -> blocks.put(identifier, val));
                    //?} else {
                    /*//~ if >=26 'BLOCK.getTag(' -> 'BLOCK.get('
                    var vals = BuiltInRegistries.BLOCK.get(registryKeyTagKeyEither.right().get());
                    if(vals.isPresent()) {
                        for (Holder<Block> block : vals.get()) {
                            //~ if >=26 'location()' -> 'identifier()'
                            blocks.put(block.unwrapKey().get().identifier(), val);
                        }
                    } else {
                        SoundsClient.LOGGER.warn("Failed to find block entries for tag key: " + registryKeyTagKeyEither.right().get().location());
                    }
                    *///?}
                }
            }
        }
        for (String ignored : SoundsConfig.get(WorldSoundsConfig.class).ignoredBlocks) {
            blocks.remove(Identifier.tryParse(ignored));
        }
        BLOCK_CACHE = blocks;
        for (SoundDefinition<Item> definition : DynamicSounds.ITEMS.getDefinitions()) {
            definition.getKeys().getInternalList().forEach(either -> either
                    .ifLeft(key -> ITEM_CACHE.putIfAbsent(key, definition))
                    .ifRight(tag -> ITEM_TAG_CACHE.putIfAbsent(tag, definition)));
        }
    }

    public static @Nullable TagPair get(Identifier id) {
        return BLOCK_CACHE.get(id);
    }

    public static @Nullable SoundDefinition<Item> getItemSound(ItemStack stack) {
        if (isControlledByBlocks(stack.getItem())) {
            return null;
        }
        SoundDefinition<Item> definition = ITEM_CACHE.get(BuiltInRegistries.ITEM.getResourceKey(stack.getItem()).orElseThrow());
        //~ if >=26 'getTags()' -> 'tags()'
        return definition != null ? definition : stack.tags().map(ITEM_TAG_CACHE::get).filter(Objects::nonNull).findFirst().orElse(null);
    }

    public static boolean isControlledByBlocks(Item item) {
        return item instanceof BlockItem blockItem && get(BuiltInRegistries.BLOCK.getKey(blockItem.getBlock())) != null;
    }

    private record BlockSounds(Map<Identifier, TagPair> active, Map<Identifier, TagPair> defaults, Set<Identifier> edited) {
    }
}
