//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.jei;

import com.mojang.blaze3d.platform.InputConstants;
import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import mezz.jei.common.Internal;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;


public class JeiCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        context.waitFor(client -> Internal.getOptionalJeiRuntime().isPresent(), 20 * 60);
        CompatChecks.bindKey(context, "key.jei.toggleOverlay", InputConstants.KEY_O);
        context.runOnClient(client -> showOverlay(true));
        CompatChecks.checkFadingOverlay(context, "jei-inventory", () -> context.getInput().pressKey(options -> options.keyInventory), JeiCompatTest::showOverlay);
    }

    private static void showOverlay(boolean visible) {
        Internal.getClientToggleState().setOverlayEnabled(visible);
    }
}
//?}
