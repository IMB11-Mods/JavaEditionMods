//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.legendarytooltips;

import com.mojang.blaze3d.platform.Window;
import dev.imb11.inventoryanimations.api.InventoryAnimationsAPI;
import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.Shot;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import java.lang.reflect.Method;

import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.DURATION_MS;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.advance;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.applyPreset;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.check;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.hoverPanel;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.settle;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.shot;

public class LegendaryTooltipsCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @a");
        world.getServer().runCommand("give @a minecraft:netherite_sword[enchantments={sharpness:5,unbreaking:3,mending:1}]");
        context.waitFor(client -> !client.player.getMainHandItem().isEmpty());
        applyPreset(context);

        open(context);
        Shot without = shot(context, "legendarytooltips-no-tooltip");
        hoverPanel(context, 16, 150);
        context.waitTicks(2);
        Shot with = shot(context, "legendarytooltips-tooltip");
        boolean[] tooltip = with.differences(without);
        int pixels = 0;
        for (boolean pixel : tooltip) if (pixel) pixels++;
        check(pixels > tooltip.length / 200, "legendarytooltips: tooltip drew nothing");

        loseFocus(context);
        CompatChecks.escape(context);
        advance(context, DURATION_MS / 2);
        loseFocus(context);
        CompatChecks.expectClosed(context, "legendarytooltips");

        CompatChecks.openScreen(context, "legendarytooltips", CompatChecks.openInventory(context));
        hoverPanel(context, 16, 150);
        loseFocus(context);
        advance(context, DURATION_MS / 2);
        loseFocus(context);
        settle(context);
        context.waitTicks(2);
        check(shot(context, "legendarytooltips-after-focus-loss").matching(with, tooltip) >= 0.9, "legendarytooltips: tooltips gone after focus loss");
        CompatChecks.escape(context);
        CompatChecks.expectClosed(context, "legendarytooltips");
    }

    private static void open(ClientGameTestContext context) {
        CompatChecks.openScreen(context, "legendarytooltips", CompatChecks.openInventory(context));
        check(context.computeOnClient(client -> InventoryAnimationsAPI.isAnimating()), "legendarytooltips: no open animation");
        settle(context);
        context.waitTicks(2);
    }

    private static void loseFocus(ClientGameTestContext context) {
        focus(context, false);
        try {
            Thread.sleep(600);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        context.waitTicks(2);
        focus(context, true);
        context.waitTicks(2);
    }

    private static void focus(ClientGameTestContext context, boolean focused) {
        try {
            context.runOnClient(client -> {
                Window window = client.getWindow();
                Method onFocus = Window.class.getDeclaredMethod("onFocus", long.class, boolean.class);
                onFocus.setAccessible(true);
                onFocus.invoke(window, window.handle(), focused);
            });
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
//?}
