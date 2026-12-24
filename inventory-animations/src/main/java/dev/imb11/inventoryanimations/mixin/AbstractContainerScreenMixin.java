package dev.imb11.inventoryanimations.mixin;

import dev.imb11.inventoryanimations.render.InventoryAnimator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
//? if >=26 {
import org.joml.Matrix3x2fStack;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen {
    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    //? if >=26 {
    @Override
    public void extractTransparentBackground(GuiGraphicsExtractor graphics) {
        if (InventoryAnimator.ownsBackground(this)) return;
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        InventoryAnimator.removeOffset(pose);
        super.extractTransparentBackground(graphics);
        pose.popMatrix();
    }
    //?} else {
    /*@Override
    public void renderTransparentBackground(GuiGraphicsExtractor graphics) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        InventoryAnimator.removeOffset(pose);
        super.renderTransparentBackground(graphics);
        pose.popPose();
    }
    *///?}

    @Inject(method = {"mouseClicked", "mouseReleased", "mouseDragged", "keyPressed"}, at = @At("HEAD"), cancellable = true)
    private void inventoryAnimations$blockInputWhileClosing(CallbackInfoReturnable<Boolean> cir) {
        if (InventoryAnimator.isClosing(this)) {
            cir.setReturnValue(true);
        }
    }

    //? if >=26.4 {
    @Inject(method = "keyReleased", at = @At("HEAD"), cancellable = true)
    private void inventoryAnimations$passKeyReleaseWhileClosing(CallbackInfoReturnable<Boolean> cir) {
        if (InventoryAnimator.isClosing(this)) {
            cir.setReturnValue(false);
        }
    }
    //?}
}
