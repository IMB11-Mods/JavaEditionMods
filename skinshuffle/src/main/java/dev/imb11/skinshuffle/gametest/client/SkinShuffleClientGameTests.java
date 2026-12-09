//? fabric {
package dev.imb11.skinshuffle.gametest.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

public class SkinShuffleClientGameTests implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        if (Boolean.getBoolean("skinshuffle.gametest.auth")) {
            AuthenticatedSkinTests.run(context);
            return;
        }

        InterfaceTests.run(context);
        WorldTests.run(context);
    }
}
//?}
