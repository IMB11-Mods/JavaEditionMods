//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.trinkets;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.SharedConstants;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TrinketsCompatTest implements CompatScenario {
    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        PackFormat format = SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA);
        String version = "[" + format.major() + ", " + format.minor() + "]";
        Path pack = world.getWorldSave().getSaveDirectory().resolve("datapacks/inventory-animations-trinkets");
        try {
            Files.createDirectories(pack.resolve("data/trinkets/entities"));
            Files.writeString(pack.resolve("pack.mcmeta"), "{\"pack\": {\"description\": \"Inventory Animations trinkets test\", \"min_format\": " + version + ", \"max_format\": " + version + "}}");
            Files.writeString(pack.resolve("data/trinkets/entities/inventory_animations.json"), "{\"entities\": [\"player\"], \"slots\": [\"chest/necklace\", \"hand/ring\", \"head/hat\"]}");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        world.getServer().runCommand("reload");
        context.waitTicks(20);
        CompatChecks.checkScreen(context, "trinkets", CompatChecks.openInventory(context));
    }
}
//?}
