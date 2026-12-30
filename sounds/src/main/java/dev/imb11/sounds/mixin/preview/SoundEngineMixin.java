package dev.imb11.sounds.mixin.preview;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.imb11.sounds.gui.preview.Preview;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
    @Unique
    private float sounds$musicGain = 1;

    @Shadow
    @Final
    private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    @Shadow
    private float calculateVolume(SoundInstance sound) {
        throw new AssertionError();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void sounds$fadeMusic(boolean paused, CallbackInfo ci) {
        float target = Preview.isAnyAudible() ? 0.0f : 1;
        if (sounds$musicGain != target) {
            sounds$musicGain = Mth.approach(sounds$musicGain, target, 0.04f);
            instanceToChannel.forEach((sound, handle) -> {
                if (sound.getSource() == SoundSource.MUSIC) {
                    float volume = calculateVolume(sound);
                    handle.execute(channel -> channel.setVolume(volume));
                }
            });
        }
    }

    @ModifyReturnValue(method = "calculateVolume(FLnet/minecraft/sounds/SoundSource;)F", at = @At("RETURN"))
    private float sounds$quietenMusic(float volume, @Local(argsOnly = true) SoundSource source) {
        return source == SoundSource.MUSIC ? volume * sounds$musicGain : volume;
    }
}
