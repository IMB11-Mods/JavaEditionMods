//? if <26 {
/*package dev.imb11.snow.mixin.snowlogging;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.imb11.snow.snowlogging.SnowloggingStorage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(ChunkSerializer.class)
public class ChunkSerializerMixin {
    @ModifyExpressionValue(method = "write", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/ChunkAccess;getSections()[Lnet/minecraft/world/level/chunk/LevelChunkSection;"))
    private static LevelChunkSection[] snow$storePlants(LevelChunkSection[] sections, @Local(argsOnly = true) ChunkAccess chunk, @Share("layers") LocalRef<List<SnowloggingStorage.Layers>> layers) {
        layers.set(new ArrayList<>());
        return SnowloggingStorage.store(chunk, sections, layers.get());
    }

    @Inject(method = "write", at = @At("RETURN"))
    private static void snow$writeLayers(CallbackInfoReturnable<CompoundTag> cir, @Share("layers") LocalRef<List<SnowloggingStorage.Layers>> layers) {
        SnowloggingStorage.write(cir.getReturnValue(), layers.get());
    }

    @Inject(method = "read", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/storage/ChunkSerializer;getChunkTypeFromTag(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/level/chunk/status/ChunkType;"))
    private static void snow$restorePlants(CallbackInfoReturnable<ProtoChunk> cir, @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) CompoundTag tag, @Local LevelChunkSection[] sections) {
        SnowloggingStorage.restore(level, sections, SnowloggingStorage.read(tag));
    }
}
*///?}
