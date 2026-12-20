//? fabric {
package dev.imb11.inventoryanimations.gametest.client;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public interface CompatScenario {
    void run(ClientGameTestContext context, TestSingleplayerContext world);
}
//?}
