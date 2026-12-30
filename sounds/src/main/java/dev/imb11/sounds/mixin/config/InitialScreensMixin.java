package dev.imb11.sounds.mixin.config;

import dev.imb11.sounds.config.Profiles;
import dev.imb11.sounds.gui.profile.ProfileChoiceScreens;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//~ if >=26 'callback.CallbackInfo;' -> 'callback.CallbackInfoReturnable;'
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Function;

//~ if >=26 'client.Minecraft.class' -> 'client.gui.Gui.class'
@Mixin(net.minecraft.client.gui.Gui.class)
public class InitialScreensMixin {
    @Inject(method = "addInitialScreens", at = @At("TAIL"))
    //~ if >=26 'CallbackInfo ci' -> 'CallbackInfoReturnable<Boolean> cir'
    private void sounds$addProfileScreen(List<Function<Runnable, Screen>> screens, CallbackInfoReturnable<Boolean> cir) {
        if (Profiles.shouldPromptOnLaunch()) {
            screens.add(ProfileChoiceScreens::firstLaunch);
        }
    }
}
