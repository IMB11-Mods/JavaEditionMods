//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.travelersbackpack;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class TravelersBackpackCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        CompatChecks.checkScreen(context, "travelersbackpack", CompatChecks.holdAndUse(context, world, "travelersbackpack:standard"));
    }
}
//?}
