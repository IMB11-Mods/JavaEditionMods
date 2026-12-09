package dev.imb11.sounds.mixin.ui;

import dev.imb11.sounds.util.MixinStatics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
//? if >=26.3 {
/*import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Entity;
*///?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if <26.3 {
@Pseudo
@Mixin(Player.class)
abstract class PlayerEntityMixin extends LivingEntity {
    protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(method = "drop", at = @At("HEAD"))
    protected void $drop_item_sound_effect(
            ItemStack stack,
            boolean throwRandomly,
            CallbackInfoReturnable<ItemEntity> cir) {
    }
}
//?}

@Pseudo
//? if <26.3 {
@Mixin(LocalPlayer.class)
public abstract class ItemDropSoundEffect extends PlayerEntityMixin {
    @Shadow @Final protected Minecraft minecraft;

    @Shadow public abstract void playSound(@NotNull SoundEvent sound, float volume, float pitch);

    protected ItemDropSoundEffect(EntityType<? extends LivingEntity> entityType, Level world) {
//?} else {
/*@Mixin(LivingEntity.class)
public abstract class ItemDropSoundEffect extends Entity {
    protected ItemDropSoundEffect(EntityType<? extends Entity> entityType, Level world) {
*///?}
        super(entityType, world);
    }

    //? if <26.3 {
    @Inject(method = "drop", at = @At("HEAD"))
    private void $drop_selected_item_sound_effect(boolean entireStack, CallbackInfoReturnable<Boolean> cir) {
        MixinStatics.playItemDropSound(this.getMainHandItem());
    }

    @Override
    protected void $drop_item_sound_effect(
            ItemStack stack,
            boolean throwRandomly,
            CallbackInfoReturnable<ItemEntity> cir) {
        if (!this.level().isClientSide()) return;
        MixinStatics.playItemDropSound(stack);
    }
    //?} else {
    /*@Inject(method = "drop", at = @At("HEAD"))
    private void $drop_selected_item_sound_effect(ItemStack itemStack, boolean thrownFromHand, Prediction prediction, CallbackInfoReturnable<ItemEntity> cir) {
        if (!this.level().isClientSide()) return;
        if ((Object) this instanceof LocalPlayer) {
            MixinStatics.playItemDropSound(itemStack);
        }
    }
    *///?}
}
