//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.wynntils;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class WynntilsCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        CompatChecks.checkScreen(context, "wynntils", CompatChecks.openInventory(context));
    }
}
//?}
