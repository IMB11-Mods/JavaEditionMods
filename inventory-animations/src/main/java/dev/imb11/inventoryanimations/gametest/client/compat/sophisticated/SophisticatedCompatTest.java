//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.sophisticated;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import dev.imb11.mru.LoaderUtils;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class SophisticatedCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        CompatChecks.checkScreen(context, "sophisticatedbackpacks", CompatChecks.holdAndUse(context, world, "sophisticatedbackpacks:backpack"));
        if (LoaderUtils.isModInstalled("sophisticatedstorage")) {
            world.getServer().runCommand("clear @a");
            CompatChecks.checkScreen(context, "sophisticatedstorage", CompatChecks.use(context, CompatChecks.place(context, world, "sophisticatedstorage:barrel", 2, 0)));
        }
    }
}
//?}
