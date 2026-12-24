package dev.imb11.sounds.sound.context;

import dev.imb11.sounds.api.SoundDefinition;
import dev.imb11.sounds.api.config.ConfiguredSimpleSoundInstance;
import dev.imb11.sounds.api.context.DynamicSoundContext;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.config.WorldSoundsConfig;
import dev.imb11.sounds.dynamic.DynamicSoundHelper;
//? if >=26.4 {
import dev.imb11.sounds.util.MixinStatics;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
//?} else {
/*import dev.imb11.sounds.mixin.accessors.BlockAccessor;
*///?}
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import static dev.imb11.sounds.dynamic.TagPairHelper.ITEM_CACHE;
import static dev.imb11.sounds.dynamic.TagPairHelper.ITEM_TAG_CACHE;

public class ItemStackSoundContext implements DynamicSoundContext<ItemStack> {
    //? if >=26.4 {
    private static HolderLookup.Provider vanillaBlockSoundSets;
    //?}
    private final DynamicSoundHelper.BlockSoundType blockSoundType;

    public ItemStackSoundContext() {
        this(DynamicSoundHelper.BlockSoundType.FALL);
    }

    public ItemStackSoundContext(DynamicSoundHelper.BlockSoundType blockSoundType) {
        this.blockSoundType = blockSoundType;
    }

    public static ItemStackSoundContext of(DynamicSoundHelper.BlockSoundType blockSoundType) {
        return new ItemStackSoundContext(blockSoundType);
    }

    @Override
    public ConfiguredSimpleSoundInstance handleContext(ItemStack context, Identifier fallback, float pitch, float volume) {
        //~ if >=26 'getItemHolder()' -> 'typeHolder()'
        ResourceKey<Item> key = context.typeHolder().unwrapKey().orElseThrow();
        //~ if >=26 'location()' -> 'identifier()'
        if (SoundsConfig.get(UISoundsConfig.class).enableDynamicItemSounds && !SoundsConfig.get(UISoundsConfig.class).ignoredItems.contains(key.identifier().toString())) {
			Item item = context.getItem();
            if (item instanceof BlockItem blockItem) {
				Block block = blockItem.getBlock();
                //? if >=26.4 {
                fallback = this.blockSoundType.getTransformer().apply(getBlockSounds(block.defaultBlockState()));
                //?} else {
                /*fallback = this.blockSoundType.getTransformer().apply(((BlockAccessor)block).invokeGetSoundType(block.defaultBlockState()));
                *///?}
            }

            if (ITEM_CACHE.containsKey(key)) {
                SoundDefinition<Item> definition = ITEM_CACHE.get(key);
                fallback = definition.getSoundEvent();

                if (definition.getPitch().isPresent()) {
                    pitch = definition.getPitch().get();
                }

                if (definition.getVolume().isPresent()) {
                    volume = definition.getVolume().get();
                }
            }
            else {
				//~ if >=26 'getTags()' -> 'tags()'
				for (TagKey<Item> itemTagKey : context.tags().toList()) {
                    if (ITEM_TAG_CACHE.containsKey(itemTagKey)) {
                        var definition =  ITEM_TAG_CACHE.get(itemTagKey);
                        ITEM_CACHE.put(key, definition);
                        if (definition.getPitch().isPresent()) {
                            pitch = definition.getPitch().get();
                        }

                        if (definition.getVolume().isPresent()) {
                            volume = definition.getVolume().get();
                        }
                        break;
                    }
                }
			}
        }
        return createSoundInstance(fallback, pitch, volume, false);
    }

    //? if >=26.4 {
    private static BlockSoundSet getBlockSounds(BlockState state) {
        var level = Minecraft.getInstance().level;
        HolderLookup.Provider registries = level != null ? level.registryAccess() : vanillaBlockSoundSets();
        MixinStatics.PENDING_BLOCK_SOUNDS.remove();
        Optional<Holder<BlockSoundSet>> sounds = state.getSounds().flatMap(registries::get);
        return MixinStatics.applyPendingBlockSounds(sounds).map(Holder::value).orElse(BlockSoundSet.EMPTY);
    }

    private static HolderLookup.Provider vanillaBlockSoundSets() {
        if (vanillaBlockSoundSets == null) {
            vanillaBlockSoundSets = new RegistrySetBuilder()
                    .add(Registries.BLOCK_SOUND_SET, BlockSoundSets::bootstrap)
                    .build(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
        }
        return vanillaBlockSoundSets;
    }
    //?}
}
