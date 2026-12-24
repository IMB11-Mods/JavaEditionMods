package dev.imb11.snow.mixin.client;

import dev.imb11.snow.client.SnowClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    //? if >=26 {
    @Inject(method = "updateLevelInEngines(Lnet/minecraft/client/multiplayer/ClientLevel;Z)V", at = @At("HEAD"))
    private void snow$levelChanged(@Nullable ClientLevel level, boolean stopSound, CallbackInfo ci) {
    //?} else {
    /*@Inject(method = "updateLevelInEngines", at = @At("HEAD"))
    private void snow$levelChanged(@Nullable ClientLevel level, CallbackInfo ci) {
    *///?}
        SnowClient.levelChanged(level);
    }
}
