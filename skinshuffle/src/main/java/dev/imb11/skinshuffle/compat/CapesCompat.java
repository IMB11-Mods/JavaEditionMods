package dev.imb11.skinshuffle.compat;

import com.mojang.authlib.GameProfile;
import dev.imb11.skinshuffle.compat.api.CompatHandler;
//? fabric {
import me.cael.capes.Capes;
import me.cael.capes.handler.PlayerHandler;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
//?}
import net.minecraft.world.entity.player.PlayerSkin;

public class CapesCompat implements CompatHandler {
    public static boolean IS_INSTALLED = false;

    public static PlayerSkin loadTextures(GameProfile profile, PlayerSkin textures) {
        //? fabric {
        PlayerHandler handler = PlayerHandler.Companion.fromProfile(profile);
        if (!handler.getHasCape()) return textures;

        ClientAsset.Texture capeTexture = handler.getCape();
        Identifier defaultElytra = Identifier.withDefaultNamespace("textures/entity/equipment/wings/elytra.png");
        ClientAsset.Texture elytraTexture = handler.getHasElytraTexture() && Capes.INSTANCE.getCONFIG().getEnableElytraTexture()
                ? capeTexture
                : new ClientAsset.ResourceTexture(defaultElytra, defaultElytra);

        return new PlayerSkin(
                textures.body(),
                capeTexture,
                elytraTexture,
                textures.model(),
                textures.secure()
        );
        //?} else {
        /*return textures;
        *///?}
    }

    @Override
    public String getID() {
        return "capes";
    }

    @Override
    public void execute() {
        CapesCompat.IS_INSTALLED = true;
    }
}
