//? fabric {
package dev.imb11.inventoryanimations.gametest.client.compat.polytone;

import dev.imb11.inventoryanimations.gametest.client.CompatChecks;
import dev.imb11.inventoryanimations.gametest.client.CompatScenario;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.SharedConstants;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class PolytoneCompatTest implements CompatScenario {
    private static final String PACK = "file/inventory-animations-polytone";

    @Override
    public void run(ClientGameTestContext context, TestSingleplayerContext world) {
        Path pack = context.computeOnClient(client -> client.getResourcePackDirectory().resolve("inventory-animations-polytone"));
        PackFormat format = SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES);
        String version = "[" + format.major() + ", " + format.minor() + "]";
        try {
            Files.createDirectories(pack.resolve("assets/inventory_animations/polytone/gui_modifiers"));
            Files.writeString(pack.resolve("pack.mcmeta"), "{\"pack\": {\"description\": \"Inventory Animations polytone test\", \"min_format\": " + version + ", \"max_format\": " + version + "}}");
            Files.writeString(pack.resolve("assets/inventory_animations/polytone/gui_modifiers/inventory.json"), """
                    {
                      "target_type": "screen_class",
                      "target": "net.minecraft.client.gui.screens.inventory.InventoryScreen",
                      "sprites": [{"texture": "minecraft:widget/button", "x": -100, "y": -110, "width": 200, "height": 20}]
                    }
                    """);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        select(context, true);
        try {
            CompatChecks.checkScreen(context, "polytone", CompatChecks.openInventory(context));
        } finally {
            select(context, false);
        }
    }

    private static void select(ClientGameTestContext context, boolean enabled) {
        CompletableFuture<Void> reload = context.computeOnClient(client -> {
            PackRepository packs = client.getResourcePackRepository();
            packs.reload();
            List<String> selected = new ArrayList<>(packs.getSelectedIds());
            selected.remove(PACK);
            if (enabled) selected.add(PACK);
            packs.setSelected(selected);
            return client.reloadResourcePacks();
        });
        context.waitFor(client -> reload.isDone() && client.gui.overlay() == null, 20 * 60);
        context.waitTicks(5);
    }
}
//?}
