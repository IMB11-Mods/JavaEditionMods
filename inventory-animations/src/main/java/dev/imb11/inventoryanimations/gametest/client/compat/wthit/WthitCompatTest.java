//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.wthit;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class WthitCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @a");
        world.getServer().runCommand("give @a minecraft:diamond_pickaxe[damage=800]");
        world.getServer().runCommand("give @a minecraft:diamond_sword[damage=1200]");
        context.waitFor(client -> client.player.getInventory().getItem(1).isDamaged());
        CompatChecks.checkScreen(context, "wthit", CompatChecks.openInventory(context));
    }
}
//?}
