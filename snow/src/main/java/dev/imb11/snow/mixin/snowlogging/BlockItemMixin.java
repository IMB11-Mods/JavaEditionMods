package dev.imb11.snow.mixin.snowlogging;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.imb11.snow.snowlogging.Snowlogging;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
//~ if >=26 'entity.player.Player'->'entity.Entity'
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
//? if >=26.4 {
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
//?} else {
/*import net.minecraft.world.level.block.SoundType;
*///?}
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class BlockItemMixin {
    @Inject(method = "placeBlock", at = @At("HEAD"), cancellable = true)
    private void snow$placeIntoSnow(BlockPlaceContext context, BlockState placementState, CallbackInfoReturnable<Boolean> cir) {
        if (Snowlogging.placeInto(context, placementState)) {
            cir.setReturnValue(true);
        }
    }

    //? if >=26.4 {
    @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private void snow$playPlantSound(Level level, Entity except, BlockPos pos, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(ordinal = 0) BlockState placementState, @Local(ordinal = 1) BlockState placedState) {
        if (placedState.is(Blocks.SNOW) && placementState.is(Snowlogging.SNOWLOGGABLE)) {
            BlockSoundSet sounds = placementState.getSounds(level);
            sounds.placeSound().ifPresent(placeSound -> original.call(level, except, pos, placeSound, source, (sounds.volume() + 1.0F) / 2.0F, sounds.pitch() * 0.8F));
            return;
        }

        original.call(level, except, pos, sound, source, volume, pitch);
    }
    //?} else {
    /*//~ if >=26 'entity/player/Player'->'entity/Entity'
    @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    //~ if >=26 'Player except'->'Entity except'
    private void snow$playPlantSound(Level level, Entity except, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local(ordinal = 0) BlockState placementState, @Local(ordinal = 1) BlockState placedState) {
        if (placedState.is(Blocks.SNOW) && placementState.is(Snowlogging.SNOWLOGGABLE)) {
            SoundType soundType = placementState.getSoundType();
            original.call(level, except, pos, soundType.getPlaceSound(), source, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
            return;
        }

        original.call(level, except, pos, sound, source, volume, pitch);
    }
    *///?}
}
