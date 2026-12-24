//? if neoforge {
/*package dev.imb11.inventoryanimations.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.imb11.inventoryanimations.render.InventoryAnimator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.neoforged.neoforge.client.settings.KeyConflictContext$2")
public abstract class KeyConflictContextMixin {
    @ModifyReturnValue(method = "isActive", at = @At("RETURN"))
    private boolean inventoryAnimations$inactiveWhileClosing(boolean active) {
        return active && !InventoryAnimator.isClosing();
    }
}
*///?}
