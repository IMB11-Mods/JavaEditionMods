package dev.imb11.sounds.mixin.config;

import dev.imb11.sounds.dynamic.ProfilePack;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(BuiltInPackSource.class)
public class BuiltInPackSourceMixin {
    @Inject(method = "loadPacks", at = @At("TAIL"))
    private void sounds$addProfilePack(Consumer<Pack> consumer, CallbackInfo ci) {
        if ((Object) this instanceof ClientPackSource) {
            consumer.accept(ProfilePack.create());
        }
    }
}
