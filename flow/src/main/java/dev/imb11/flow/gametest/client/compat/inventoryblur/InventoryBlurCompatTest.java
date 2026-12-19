//? fabric {
package dev.imb11.flow.gametest.client.compat.inventoryblur;

import dev.imb11.flow.gametest.client.CompatChecks;
import dev.imb11.flow.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class InventoryBlurCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        CompatChecks.checkBackgroundMod(context, "inventoryblur");
    }
}
//?}
