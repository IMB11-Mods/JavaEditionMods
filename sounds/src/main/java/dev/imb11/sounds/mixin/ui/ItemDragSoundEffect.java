package dev.imb11.sounds.mixin.ui;

import com.llamalad7.mixinextras.sugar.Local;
import dev.imb11.sounds.config.SoundsConfig;
import dev.imb11.sounds.config.UISoundsConfig;
import dev.imb11.sounds.dynamic.DynamicSoundHelper;
import dev.imb11.sounds.sound.context.ItemStackSoundContext;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.Set;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
//~ if >=26.4 'net.minecraft.world.inventory.Slot' -> 'net.minecraft.client.gui.components.inventory.SlotWidget'
import net.minecraft.world.inventory.Slot;

@Mixin(AbstractContainerScreen.class)
public class ItemDragSoundEffect<T extends AbstractContainerMenu> {
    @Shadow
    @Final
    //~ if >=26.4 'Set<Slot>' -> 'Set<SlotWidget>'
    protected Set<Slot> quickCraftSlots;

    @Shadow
    @Final
    protected T menu;

    @Inject(method = "mouseDragged", at = @At(value = "INVOKE", target = "Ljava/util/Set;add(Ljava/lang/Object;)Z"))
    //~ if >=26.4 '@Local Slot slot' -> '@Local SlotWidget slot'
    private void $item_drag_sound_effect(MouseButtonEvent mouseButtonEvent, double d, double e, CallbackInfoReturnable<Boolean> cir, @Local Slot slot) {
        if (!quickCraftSlots.contains(slot) && quickCraftSlots.size() > 0)
            SoundsConfig.get(UISoundsConfig.class).itemDragSoundEffect.playDynamicSound(this.menu.getCarried(), ItemStackSoundContext.of(DynamicSoundHelper.BlockSoundType.PLACE));
    }
}
