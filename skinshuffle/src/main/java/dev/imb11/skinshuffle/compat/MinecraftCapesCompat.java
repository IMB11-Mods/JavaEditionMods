package dev.imb11.skinshuffle.compat;

import dev.imb11.skinshuffle.compat.api.CompatHandler;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraftcapes.player.PlayerHandler;

import java.util.UUID;

public class MinecraftCapesCompat implements CompatHandler {
    public static boolean IS_INSTALLED = false;

    public static PlayerSkin loadTextures(UUID uuid, PlayerSkin textures) {
        PlayerHandler playerHandler = PlayerHandler.get(uuid);
        return playerHandler.getHasInfo() ? playerHandler.getSkin(textures) : textures;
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
