//? if <26 {
/*package dev.imb11.inventoryanimations.mixin;

import dev.imb11.inventoryanimations.render.InventoryAnimator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public Screen screen;

    @Inject(method = "setScreen", at = @At("HEAD"), order = 2000, cancellable = true)
    private void inventoryAnimations$setScreen(@Nullable Screen next, CallbackInfo ci) {
        if (InventoryAnimator.onSetScreen(screen, next)) {
            ci.cancel();
        }
    }
}
*///?}
