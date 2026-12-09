//? if fabric {
package dev.imb11.platform;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public interface ExtendedMenuProvider<T> extends net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider<T> {
    StreamCodec<? super RegistryFriendlyByteBuf, T> getScreenOpeningCodec();
}
//?} else {
/*package dev.imb11.platform;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
//? if >=26.4 {
/^import net.minecraft.world.inventory.AbstractContainerMenu;
^///?}

public interface ExtendedMenuProvider<T> extends MenuProvider {
    T getScreenOpeningData(ServerPlayer player);

    StreamCodec<? super RegistryFriendlyByteBuf, T> getScreenOpeningCodec();

    //? if >=26.4 {
    /^@Override
    default void writeClientSideData(ServerPlayer player, AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        getScreenOpeningCodec().encode(buffer, getScreenOpeningData(player));
    }
    ^///?}
}
*///?}
