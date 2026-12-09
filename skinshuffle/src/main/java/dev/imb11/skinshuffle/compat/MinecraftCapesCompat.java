package dev.imb11.skinshuffle.compat;

import com.mojang.authlib.GameProfile;
import dev.imb11.skinshuffle.compat.api.CompatHandler;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraftcapes.player.PlayerHandler;

public class MinecraftCapesCompat implements CompatHandler {
    public static boolean IS_INSTALLED = false;

    public static PlayerSkin loadTextures(GameProfile profile, PlayerSkin textures) {
        //? if >=26.4 {
        /*return PlayerHandler.get(profile.id(), profile.name()).getSkin(textures);
        *///?} else {
        PlayerHandler playerHandler = PlayerHandler.get(profile.id());
        return playerHandler.getHasInfo() ? playerHandler.getSkin(textures) : textures;
        //?}
    }

    @Override
    public String getID() {
        return "minecraftcapes";
    }

    @Override
    public void execute() {
        MinecraftCapesCompat.IS_INSTALLED = true;
    }
}
