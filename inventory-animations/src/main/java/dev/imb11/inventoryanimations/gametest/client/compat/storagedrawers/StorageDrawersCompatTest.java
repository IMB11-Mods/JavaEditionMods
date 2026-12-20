//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.storagedrawers;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Pose;

public class StorageDrawersCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @a");
        String facing = context.computeOnClient(client -> client.player.getDirection().getOpposite().getSerializedName());
        BlockPos drawer = CompatChecks.place(context, world, "storagedrawers:oak_full_drawers_1[facing=" + facing + "]", 2, 0);
        Runnable use = CompatChecks.use(context, drawer);
        CompatChecks.checkScreen(context, "storagedrawers", () -> {
            context.getInput().holdKey(options -> options.keyShift);
            context.waitTicks(2);
            use.run();
            context.getInput().releaseKey(options -> options.keyShift);
            context.waitFor(client -> !client.player.isCrouching() && client.player.getEyeHeight() == client.player.getEyeHeight(Pose.STANDING));
            context.waitTicks(5);
        });
    }
}
//?}
