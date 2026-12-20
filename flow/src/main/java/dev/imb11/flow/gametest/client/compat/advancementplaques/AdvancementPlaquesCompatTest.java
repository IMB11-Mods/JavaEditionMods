//? fabric {
package dev.imb11.flow.gametest.client.compat.advancementplaques;

import com.mojang.blaze3d.platform.InputConstants;
import dev.imb11.flow.api.FlowAPI;
import dev.imb11.flow.gametest.client.CompatChecks;
import dev.imb11.flow.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import static dev.imb11.flow.gametest.client.FlowTestSupport.DURATION_MS;
import static dev.imb11.flow.gametest.client.FlowTestSupport.advance;
import static dev.imb11.flow.gametest.client.FlowTestSupport.applyPreset;
import static dev.imb11.flow.gametest.client.FlowTestSupport.check;
import static dev.imb11.flow.gametest.client.FlowTestSupport.hideHud;
import static dev.imb11.flow.gametest.client.FlowTestSupport.shot;

public class AdvancementPlaquesCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        applyPreset(context);
        context.getInput().pressKey(InputConstants.KEY_F1);
        CompatChecks.openScreen(context, "advancementplaques", CompatChecks.openInventory(context));
        world.getServer().runCommand("advancement grant @a only minecraft:story/mine_stone");
        context.waitTicks(20);
        advance(context, DURATION_MS / 2);
        shot(context, "advancementplaques-open-50");
        advance(context, DURATION_MS / 2);
        world.getServer().runCommand("advancement grant @a only minecraft:story/upgrade_tools");
        CompatChecks.escape(context);
        check(context.computeOnClient(client -> FlowAPI.isClosing()), "advancementplaques: escape didn't close");
        context.waitTicks(20);
        advance(context, DURATION_MS / 2);
        shot(context, "advancementplaques-close-50");
        CompatChecks.expectClosed(context, "advancementplaques");
        context.waitTicks(200);
        world.getServer().runCommand("advancement revoke @a everything");
        hideHud(context);
    }
}
//?}
