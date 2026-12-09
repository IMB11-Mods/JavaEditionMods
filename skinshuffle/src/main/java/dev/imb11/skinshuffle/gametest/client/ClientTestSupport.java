//? fabric {
package dev.imb11.skinshuffle.gametest.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.imb11.skinshuffle.client.config.SkinPresetManager;
import dev.imb11.skinshuffle.client.gui.WelcomeGuideScreen;
import dev.imb11.skinshuffle.client.gui.carousels.CarouselScreen;
import dev.imb11.skinshuffle.client.gui.widgets.presets.AbstractCardWidget;
import dev.imb11.skinshuffle.client.gui.widgets.presets.PresetWidget;
import dev.imb11.skinshuffle.client.preset.SkinPreset;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

class ClientTestSupport {
    static final int SETTLE_TICKS = 10;

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    static void openCarousel(ClientGameTestContext context) {
        context.clickScreenButton("skinshuffle.button");
        context.waitFor(client -> client.gui.screen() instanceof WelcomeGuideScreen || client.gui.screen() instanceof CarouselScreen);
        if (context.computeOnClient(client -> client.gui.screen() instanceof WelcomeGuideScreen)) {
            context.takeScreenshot("welcome-guide");
            clickButton(context, "gui.continue");
            context.waitForScreen(CarouselScreen.class);
        }
        context.waitTicks(SETTLE_TICKS);
    }

    static void clickButton(ClientGameTestContext context, String translationKey) {
        click(context, translationKey, client -> client.gui.screen(), isButton(translationKey));
    }

    static void clickPresetButton(ClientGameTestContext context, SkinPreset preset, String translationKey) {
        context.runOnClient(client -> {
            CarouselScreen carousel = (CarouselScreen) client.gui.screen();
            carousel.setCardIndex(carousel.carouselWidgets.indexOf(card(carousel, preset)));
            carousel.snapCarousel();
        });
        context.waitTicks(SETTLE_TICKS);

        click(context, translationKey, client -> card((CarouselScreen) client.gui.screen(), preset), isButton(translationKey));
    }

    static void clickTab(ClientGameTestContext context, String translationKey) {
        //~ if >=26.4 'tab.tab().getTabTitle()'->'tab.getMessage()'
        click(context, translationKey, client -> client.gui.screen(), element -> element instanceof TabButton tab && Component.translatable(translationKey).getString().equals(tab.tab().getTabTitle().getString()));
    }

    static void clickEditBox(ClientGameTestContext context) {
        click(context, "edit box", client -> client.gui.screen(), element -> element instanceof EditBox);
    }

    static void clickGui(ClientGameTestContext context, int guiX, int guiY) {
        pressAt(context, context.computeOnClient(client -> toWindow(client, guiX, guiY)));
    }

    static JsonObject readPresetFile(ClientGameTestContext context) {
        return context.computeOnClient(client -> {
            try {
                return new Gson().fromJson(Files.readString(SkinPresetManager.getGlobalPresetsPath()), JsonObject.class);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    @Nullable
    static Property texturesProperty(GameProfile profile) {
        return profile.properties().get("textures").stream().findFirst().orElse(null);
    }

    @Nullable
    static String texturesValue(GameProfile profile) {
        Property property = texturesProperty(profile);
        return property == null ? null : property.value();
    }

    private static void click(ClientGameTestContext context, String description, Function<Minecraft, Object> root, Predicate<Object> matcher) {
        pressAt(context, context.computeOnClient(client -> {
            List<Object> elements = new ArrayList<>();
            collect(root.apply(client), elements);
            for (Object element : elements) {
                double[] centre = matcher.test(element) ? centre(element) : null;
                if (centre != null) {
                    return toWindow(client, centre[0], centre[1]);
                }
            }
            throw new AssertionError("nothing to click for " + description + " on " + client.gui.screen());
        }));
    }

    private static void pressAt(ClientGameTestContext context, double[] target) {
        context.getInput().setCursorPos(target[0], target[1]);
        context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
        context.waitTick();
    }

    private static double[] toWindow(Minecraft client, double guiX, double guiY) {
        Window window = client.getWindow();
        return new double[]{
                guiX * window.getScreenWidth() / window.getGuiScaledWidth(),
                guiY * window.getScreenHeight() / window.getGuiScaledHeight()
        };
    }

    private static double @Nullable [] centre(Object element) {
        //~ if >=26.4 'widget.visible &&'->'widget.isVisible() &&'
        if (element instanceof AbstractWidget widget && widget.visible && widget.active) {
            return new double[]{widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() / 2.0};
        }
        return null;
    }

    private static Predicate<Object> isButton(String translationKey) {
        return element -> {
            String text = Component.translatable(translationKey).getString();
            return element instanceof Button button && text.equals(button.getMessage().getString());
        };
    }

    private static AbstractCardWidget<?> card(CarouselScreen carousel, SkinPreset preset) {
        for (AbstractCardWidget<?> card : carousel.carouselWidgets) {
            if (card instanceof PresetWidget<?> widget && widget.getPreset() == preset) {
                return card;
            }
        }
        throw new AssertionError("no card for preset " + preset.getName());
    }

    private static void collect(Object element, List<Object> elements) {
        elements.add(element);
        if (element instanceof ContainerEventHandler container) {
            container.children().forEach(child -> collect(child, elements));
        }
    }
}
//?}
