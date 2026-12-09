package dev.imb11.sounds.mixin.ui;

//? if >=26.3 {
/*import dev.imb11.sounds.util.MixinStatics;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class ItemDropKeySoundEffect {
    @Inject(method = "dropItem", at = @At("HEAD"))
    private void $drop_selected_item_sound_effect(LocalPlayer player, boolean all, CallbackInfo ci) {
        MixinStatics.playItemDropSound(player.getMainHandItem());
    }
}
*///?}
