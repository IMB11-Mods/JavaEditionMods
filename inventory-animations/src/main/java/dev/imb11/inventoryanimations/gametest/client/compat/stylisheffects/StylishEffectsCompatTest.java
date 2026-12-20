//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.stylisheffects;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class StylishEffectsCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("effect give @a minecraft:speed infinite 0 true");
        world.getServer().runCommand("effect give @a minecraft:night_vision infinite 0 true");
        context.waitFor(client -> client.player.getActiveEffects().size() == 2);
        context.waitTicks(40);
        CompatChecks.checkScreen(context, "stylisheffects", CompatChecks.openInventory(context));
        world.getServer().runCommand("effect clear @a");
    }
}
//?}
