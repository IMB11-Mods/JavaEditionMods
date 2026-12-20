package dev.imb11.inventoryanimations.mixin.compat.polytone;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.imb11.inventoryanimations.render.InventoryAnimator;
import net.mehvahdjukaar.polytone.content.slotify.SlotifyScreen;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlotifyScreen.class)
public interface SlotifyScreenMixin {
    @WrapOperation(method = "renderExtras", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;identity()Lorg/joml/Matrix3x2f;"))
    private static Matrix3x2f inventoryAnimations$keepOffset(Matrix3x2fStack pose, Operation<Matrix3x2f> original) {
        Matrix3x2f result = original.call(pose);
        InventoryAnimator.reapplyOffset(pose);
        return result;
    }
}
