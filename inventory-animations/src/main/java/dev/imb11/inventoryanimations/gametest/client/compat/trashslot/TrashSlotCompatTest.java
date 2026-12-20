//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.trashslot;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import net.blay09.mods.trashslot.TrashSlot;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class TrashSlotCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        context.waitFor(client -> TrashSlot.isServerSideInstalled);
        CompatChecks.checkScreen(context, "trashslot", CompatChecks.openInventory(context));
    }
}
//?}
