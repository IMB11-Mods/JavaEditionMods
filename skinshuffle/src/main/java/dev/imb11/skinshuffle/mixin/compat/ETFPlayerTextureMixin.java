package dev.imb11.skinshuffle.mixin.compat;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
//? if >=26.4 {
/*import dev.imb11.skinshuffle.client.skin.BackedSkin;
import net.minecraft.core.ClientAsset;
*///?} else {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import traben.entity_texture_features.features.player.ETFPlayerEntity;
import traben.entity_texture_features.features.player.ETFPlayerTexture;

import java.util.concurrent.CompletableFuture;

@Pseudo
@Mixin(value = ETFPlayerTexture.class, remap = false)
public class ETFPlayerTextureMixin {
    @Inject(method = "loadSkinAsync", at = @At("HEAD"), cancellable = true, require = 0)
    private static void skinshuffle$useChosenSkin(ETFPlayerEntity player, Identifier rendererGivenSkin, CallbackInfoReturnable<CompletableFuture<ETFPlayerTexture.LoadedSkin>> cir) {
        var client = Minecraft.getInstance();
        if (client.player == null || !(player instanceof AbstractClientPlayer clientPlayer) || !clientPlayer.getUUID().equals(client.player.getUUID())) {
            return;
        }

        //? if >=26.4 {
        /*ClientAsset.Texture body = clientPlayer.getSkin().body();
        NativeImage pixels = BackedSkin.getPixels(body.texturePath());
        if (pixels == null) {
            if (body instanceof ClientAsset.DownloadedTexture) {
                return;
            }

            throw new IllegalStateException("SkinShuffle skin " + body.texturePath() + " has no pixels");
        }
        *///?} else {
        Identifier skin = clientPlayer.getSkin().body().texturePath();
        if (!(client.getTextureManager().getTexture(skin) instanceof DynamicTexture texture) || texture.getPixels() == null) {
            throw new IllegalStateException("SkinShuffle skin " + skin + " has no pixels");
        }

        NativeImage pixels = texture.getPixels();
        //?}
        NativeImage copy = new NativeImage(pixels.format(), pixels.getWidth(), pixels.getHeight(), false);
        copy.copyFrom(pixels);
        cir.setReturnValue(CompletableFuture.completedFuture(new ETFPlayerTexture.LoadedSkin(copy, false)));
    }
}
