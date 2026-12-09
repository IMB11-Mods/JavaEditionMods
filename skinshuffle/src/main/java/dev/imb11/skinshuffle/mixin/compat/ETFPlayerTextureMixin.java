package dev.imb11.skinshuffle.mixin.compat;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import traben.entity_texture_features.features.player.ETFPlayerEntity;
import traben.entity_texture_features.features.player.ETFPlayerTexture;

@Pseudo
@Mixin(value = ETFPlayerTexture.class, remap = false)
public class ETFPlayerTextureMixin {
    @Inject(method = "getSkinOfPlayer", at = @At("HEAD"), cancellable = true, require = 0)
    private static void skinshuffle$useChosenSkin(ETFPlayerEntity player, Identifier rendererGivenSkin, CallbackInfoReturnable<NativeImage> cir) {
        var client = Minecraft.getInstance();
        if (client.player == null || !(player instanceof AbstractClientPlayer clientPlayer) || !clientPlayer.getUUID().equals(client.player.getUUID())) {
            return;
        }

        Identifier skin = clientPlayer.getSkin().body().texturePath();
        if (!(client.getTextureManager().getTexture(skin) instanceof DynamicTexture texture) || texture.getPixels() == null) {
            throw new IllegalStateException("SkinShuffle skin " + skin + " has no pixels");
        }

        NativeImage pixels = texture.getPixels();
        NativeImage copy = new NativeImage(pixels.format(), pixels.getWidth(), pixels.getHeight(), false);
        copy.copyFrom(pixels);
        cir.setReturnValue(copy);
    }
}
