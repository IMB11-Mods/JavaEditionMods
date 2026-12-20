//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.rei;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import me.shedaniel.rei.api.client.REIRuntime;
import me.shedaniel.rei.api.common.plugins.PluginManager;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class ReiCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        context.waitFor(client -> !PluginManager.areAnyReloading(), 20 * 60);
        context.runOnClient(client -> showOverlay(true));
        CompatChecks.checkFadingOverlay(context, "rei-inventory", () -> context.getInput().pressKey(options -> options.keyInventory), ReiCompatTest::showOverlay);
    }

    private static void showOverlay(boolean visible) {
        if (REIRuntime.getInstance().isOverlayVisible() != visible) {
            REIRuntime.getInstance().toggleOverlayVisible();
        }
    }
}
//?}
