package dev.imb11.skinshuffle.mixin.accessor;

import com.mojang.authlib.minecraft.client.MinecraftClient;
//? if >=26.3 {
/*import com.mojang.authlib.services.MinecraftServicesUserApiService;
*///?} else {
import com.mojang.authlib.yggdrasil.YggdrasilUserApiService;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >=26.3 {
/*@Mixin(MinecraftServicesUserApiService.class)
*///?} else {
@Mixin(YggdrasilUserApiService.class)
//?}
public interface YggdrasilUserApiServiceAccessor {
    @Accessor("minecraftClient")
    MinecraftClient getMinecraftClient();
}
