package dev.imb11.sounds.mixin;

import dev.imb11.mru.LoaderUtils;
import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.api.config.TagPair;
import dev.imb11.sounds.api.event.SoundDefinitionReplacementEvent;
import dev.imb11.sounds.config.ModConfig;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.WorldSoundsConfig;
import dev.imb11.sounds.dynamic.TagPairHelper;
import dev.imb11.sounds.util.BlockAccessor;
//? if >=26.4 {
import dev.imb11.sounds.util.MixinStatics;
//?}
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.LiquidBlock;
//? if >=26.4 {
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
//?} else {
/*import net.minecraft.world.level.block.SoundType;
*///?}
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public abstract class BlockSoundMixin implements BlockAccessor {
    @Unique
    private @Nullable TagPair sounds$associatedTagPair = null;
    @Unique
    private boolean sounds$hasFetched = false;

    @Override
    public void sounds$prepareTagPair(Identifier value) {
        try {
            if(Minecraft.getInstance() == null) return;
            if(((Object) this) instanceof LiquidBlock) {
                sounds$hasFetched = true;
                return;
            }

            if(SoundsConfig.get(WorldSoundsConfig.class).disableBlocksEntirely || SoundsConfig.get(WorldSoundsConfig.class).ignoredBlocks.contains(value.toString()))
                return;

            @Nullable TagPair pair = TagPairHelper.get(value);
            sounds$associatedTagPair = pair;
            sounds$hasFetched = true;
        } catch (Exception ignored) {
            if (LoaderUtils.isDevelopmentEnvironment())
                SoundsClient.LOGGER.warn("Early-load attempt at getting custom sound block group failed. Ignoring for now. {}", value.toString());
        }
    }

    //? if >=26.4 {
    @Inject(method = "getSounds(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;", at = @At("HEAD"))
    public void $manageCustomSounds(BlockState state, CallbackInfoReturnable<Optional<ResourceKey<BlockSoundSet>>> cir) {
        MixinStatics.PENDING_BLOCK_SOUNDS.remove();
    //?} else {
    /*@Inject(method = "getSoundType", at = @At("HEAD"), cancellable = true)
    public void $manageCustomSounds(BlockState state, CallbackInfoReturnable<SoundType> cir) {
    *///?}
        try {
            var id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            if(!sounds$hasFetched) {
                sounds$prepareTagPair(id);
            }

            if(SoundsConfig.get(WorldSoundsConfig.class).disableBlocksEntirely || SoundsConfig.get(WorldSoundsConfig.class).ignoredBlocks.contains(id.toString()))
                return;
        } catch (Exception ignored) {
            if (LoaderUtils.isDevelopmentEnvironment())
                SoundsClient.LOGGER.warn("Failed initial block fetch for blockstate {}", state.toString());
        }

        //~ if >=26.4 'SoundType' -> 'BlockSoundSet'
        BlockSoundSet group = null;
        if(sounds$associatedTagPair != null) {
            group = sounds$associatedTagPair.getGroup();
        }

        var eventResponse = SoundDefinitionReplacementEvent.fire(group);

        if (eventResponse.response() == SoundDefinitionReplacementEvent.ResponseType.OVERRIDE) {
            var replacement = eventResponse.override();

            if (replacement != null) {
                //~ if >=26.4 'cir.setReturnValue' -> 'MixinStatics.PENDING_BLOCK_SOUNDS.set'
                MixinStatics.PENDING_BLOCK_SOUNDS.set(replacement);
            }
        }

        // CANCEL - Use vanillas, not ours.
        if (eventResponse.response() == SoundDefinitionReplacementEvent.ResponseType.CANCEL) return;

        // PASS - No override, continue with normal planned sound group.
        if (group != null) {
            //~ if >=26.4 'cir.setReturnValue' -> 'MixinStatics.PENDING_BLOCK_SOUNDS.set'
            MixinStatics.PENDING_BLOCK_SOUNDS.set(group);
        }
    }
}
