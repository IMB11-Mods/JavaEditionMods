package dev.imb11.sounds.gui.profile;

import dev.imb11.mru.yacl.ChoiceScreen;
import dev.imb11.sounds.config.Profiles;
import dev.imb11.sounds.gui.SoundsConfigScreen;
import dev.imb11.sounds.gui.preview.Previews;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.IntConsumer;

public class ProfileChoiceScreens {
    private static final List<String> PRESETS = List.of(Profiles.MINIMAL, Profiles.RECOMMENDED);

    public static Screen firstLaunch(Runnable next) {
        return create(List.of(minimal(), recommended()), 1, choice -> {
            Profiles.use(PRESETS.get(choice));
            next.run();
        }, null);
    }

    public static Screen update(@Nullable Screen parent) {
        Minecraft minecraft = Minecraft.getInstance();
        ChoiceScreen.Choice custom = new ChoiceScreen.Choice(
                Component.translatable("sounds.profile.keep"),
                Component.translatable("sounds.profile.keep.description"),
                Previews.get("profileCustom")
        );
        return create(List.of(minimal(), recommended(), custom), 2, choice -> {
            if (choice < PRESETS.size()) {
                Profiles.use(PRESETS.get(choice));
            } else {
                Profiles.keepLegacy();
            }
            minecraft.gui.setScreen(SoundsConfigScreen.create(parent));
        }, () -> minecraft.gui.setScreen(parent));
    }

    private static Screen create(List<ChoiceScreen.Choice> choices, int selected, IntConsumer onDone, @Nullable Runnable onCancel) {
        return new ChoiceScreen(
                Component.translatable("sounds.config.static"),
                Component.translatable("sounds.profile.select"),
                Component.translatable("sounds.profile.select.footer"),
                choices, selected, onDone, onCancel
        );
    }

    private static ChoiceScreen.Choice minimal() {
        return new ChoiceScreen.Choice(Profiles.name(Profiles.MINIMAL), Profiles.description(Profiles.MINIMAL), Previews.get("profileMinimal"));
    }

    private static ChoiceScreen.Choice recommended() {
        return new ChoiceScreen.Choice(Profiles.name(Profiles.RECOMMENDED), Profiles.description(Profiles.RECOMMENDED), Previews.get("profileRecommended"));
    }
}
