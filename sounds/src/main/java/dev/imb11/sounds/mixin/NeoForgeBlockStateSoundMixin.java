package dev.imb11.sounds.mixin;

//? if neoforge && >=26.4 {
/*import dev.imb11.sounds.util.MixinStatics;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IBlockStateExtension.class)
public interface NeoForgeBlockStateSoundMixin {
    @Inject(method = "getSoundsAsHolder", at = @At("HEAD"))
    private void sounds$clearPendingSounds(LevelReader level, BlockPos pos, Entity entity, CallbackInfoReturnable<Optional<Holder<BlockSoundSet>>> cir) {
        MixinStatics.PENDING_BLOCK_SOUNDS.remove();
    }

    @Inject(method = "getSoundsAsHolder", at = @At("RETURN"), cancellable = true)
    private void sounds$applyPendingSounds(LevelReader level, BlockPos pos, Entity entity, CallbackInfoReturnable<Optional<Holder<BlockSoundSet>>> cir) {
        cir.setReturnValue(MixinStatics.applyPendingBlockSounds(cir.getReturnValue()));
    }
}
*///?}
