package dev.imb11.sounds.mixin;

//? if >=26.4 {
/*import dev.imb11.sounds.util.MixinStatics;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateSoundMixin {
    @Inject(method = "getSoundsAsHolder(Lnet/minecraft/world/level/LevelReader;)Ljava/util/Optional;", at = @At("HEAD"))
    private void sounds$clearPendingSounds(LevelReader level, CallbackInfoReturnable<Optional<Holder<BlockSoundSet>>> cir) {
        MixinStatics.PENDING_BLOCK_SOUNDS.remove();
    }

    @Inject(method = "getSoundsAsHolder(Lnet/minecraft/world/level/LevelReader;)Ljava/util/Optional;", at = @At("RETURN"), cancellable = true)
    private void sounds$applyPendingSounds(LevelReader level, CallbackInfoReturnable<Optional<Holder<BlockSoundSet>>> cir) {
        cir.setReturnValue(MixinStatics.applyPendingBlockSounds(cir.getReturnValue()));
    }
}
*///?}
