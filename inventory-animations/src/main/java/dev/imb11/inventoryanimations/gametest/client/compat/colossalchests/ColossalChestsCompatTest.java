//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.colossalchests;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public class ColossalChestsCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runCommand("clear @a");
        BlockPos[] box = context.computeOnClient(client -> {
            Direction facing = client.player.getDirection();
            BlockPos corner = client.player.blockPosition().relative(facing, 2);
            return new BlockPos[]{corner, corner.relative(facing, 2).relative(facing.getClockWise(), 2).above(2)};
        });
        world.getServer().runCommand(String.format("fill %d %d %d %d %d %d colossalchests:chest_wall_wood hollow",
                box[0].getX(), box[0].getY(), box[0].getZ(), box[1].getX(), box[1].getY(), box[1].getZ()));
        BlockPos core = CompatChecks.place(context, world, "colossalchests:colossal_chest_wood", 2, 0);
        Runnable use = CompatChecks.use(context, core);
        context.waitTicks(20);
        world.getConnection().waitForChunksRender();
        CompatChecks.checkScreen(context, "colossalchests", use);
    }
}
//?}
