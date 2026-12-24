//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.emi;

import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.runtime.EmiReloadManager;
import dev.emi.emi.screen.EmiScreenManager;
import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class EmiCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        context.waitFor(client -> EmiReloadManager.isLoaded(), 20 * 60);
        context.runOnClient(client -> showOverlay(true));
        CompatChecks.checkFadingOverlay(context, "emi-inventory", CompatChecks.openInventory(context), EmiCompatTest::showOverlay);
    }

    private static void showOverlay(boolean visible) {
        if (EmiConfig.enabled != visible) {
            EmiScreenManager.toggleVisibility(false);
        }
    }
}
//?}
