package dev.imb11.sounds.mixin;

import dev.imb11.sounds.api.config.TagPair;
import dev.imb11.sounds.api.event.SoundDefinitionReplacementEvent;
import dev.imb11.sounds.dynamic.TagPairHelper;
//? if >=26.4 {
import dev.imb11.sounds.util.MixinStatics;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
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
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public abstract class BlockSoundMixin {
    //? if >=26.4 {
    @Inject(method = "getSounds(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;", at = @At("HEAD"))
    public void $manageCustomSounds(BlockState state, CallbackInfoReturnable<Optional<ResourceKey<BlockSoundSet>>> cir) {
        MixinStatics.PENDING_BLOCK_SOUNDS.remove();
    //?} else {
    /*@Inject(method = "getSoundType", at = @At("HEAD"), cancellable = true)
    public void $manageCustomSounds(BlockState state, CallbackInfoReturnable<SoundType> cir) {
    *///?}
        //~ if >=26.4 'SoundType' -> 'BlockSoundSet'
        BlockSoundSet group = null;
        if (!(((Object) this) instanceof LiquidBlock)) {
            TagPair tagPair = TagPairHelper.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
            if (tagPair != null) {
                group = tagPair.getGroup();
            }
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
