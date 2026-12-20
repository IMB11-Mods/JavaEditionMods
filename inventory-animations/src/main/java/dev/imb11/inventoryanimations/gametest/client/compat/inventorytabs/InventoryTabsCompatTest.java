//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.inventorytabs;

import com.mojang.blaze3d.platform.InputConstants;
import dev.imb11.inventoryanimations.api.InventoryAnimationsAPI;
import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.Shot;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;

import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.check;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.settle;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.shot;

public class InventoryTabsCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @a");
        CompatChecks.bindKey(context, "key.inventory_tabs.previous_tab", InputConstants.KEY_LBRACKET);
        BlockPos first = CompatChecks.place(context, world, "minecraft:barrel", 2, -1);
        CompatChecks.place(context, world, "minecraft:barrel", 2, 1);
        Runnable open = CompatChecks.use(context, first);
        Shot rest = CompatChecks.checkScreen(context, "inventorytabs", open);

        CompatChecks.openScreen(context, "inventorytabs", open);
        settle(context);
        switchTab(context);
        shot(context, "inventorytabs-switched").expectSame(rest);
        switchTab(context);
        check(context.computeOnClient(client -> client.gui.screen() instanceof InventoryScreen), "inventorytabs: player tab didn't open");
        CompatChecks.escape(context);
        CompatChecks.expectClosed(context, "inventorytabs");
    }

    private static void switchTab(ClientGameTestContext context) {
        Screen opened = context.computeOnClient(client -> client.gui.screen());
        context.getInput().pressKey(InputConstants.KEY_LBRACKET);
        context.waitFor(client -> client.gui.screen() != opened && client.gui.screen() != null);
        context.waitTicks(5);
        check(context.computeOnClient(client -> client.gui.screen() != null), "inventorytabs: tab switch closed screen");
        check(!context.computeOnClient(client -> InventoryAnimationsAPI.isAnimating()), "inventorytabs: tab switch replayed animation");
    }
}
//?}
