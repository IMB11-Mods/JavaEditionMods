//? fabric {
package dev.imb11.inventoryanimations.gametest.client;

import dev.imb11.inventoryanimations.compat.InventoryAnimationsCompat;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import java.util.List;
import java.util.Map;

public class InventoryAnimationsCompatGameTests implements FabricClientGameTest {
    private static final Map<String, String> SCENARIOS = Map.ofEntries(
            Map.entry("advancementplaques", "advancementplaques.AdvancementPlaquesCompatTest"),
            Map.entry("blurplus", "blurplus.BlurPlusCompatTest"),
            Map.entry("colossalchests", "colossalchests.ColossalChestsCompatTest"),
            Map.entry("emi", "emi.EmiCompatTest"),
            Map.entry("immersiveui", "immersiveui.ImmersiveUiCompatTest"),
            Map.entry("inventoryblur", "inventoryblur.InventoryBlurCompatTest"),
            Map.entry("inventorytabs", "inventorytabs.InventoryTabsCompatTest"),
            Map.entry("jei", "jei.JeiCompatTest"),
            Map.entry("legendarytooltips", "legendarytooltips.LegendaryTooltipsCompatTest"),
            Map.entry("packedup", "packedup.PackedUpCompatTest"),
            Map.entry("polytone", "polytone.PolytoneCompatTest"),
            Map.entry("rechiseled", "rechiseled.RechiseledCompatTest"),
            Map.entry("rei", "rei.ReiCompatTest"),
            Map.entry("sophisticated", "sophisticated.SophisticatedCompatTest"),
            Map.entry("storagedrawers", "storagedrawers.StorageDrawersCompatTest"),
            Map.entry("stylisheffects", "stylisheffects.StylishEffectsCompatTest"),
            Map.entry("trashslot", "trashslot.TrashSlotCompatTest"),
            Map.entry("travelersbackpack", "travelersbackpack.TravelersBackpackCompatTest"),
            Map.entry("trinkets", "trinkets.TrinketsCompatTest"),
            Map.entry("wthit", "wthit.WthitCompatTest"),
            Map.entry("wynntils", "wynntils.WynntilsCompatTest")
    );

    @Override
    public void runTest(ClientGameTestContext context) {
        List<String> aliases = SCENARIOS.keySet().stream().filter(InventoryAnimationsCompat::isLoaded).sorted().toList();
        if (aliases.isEmpty()) return;

        InventoryAnimationsTestSupport.installClock();
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getServer().runCommand("gamemode survival @a");
            world.getConnection().waitForChunksRender();
            InventoryAnimationsTestSupport.hideHud(context);

            for (String alias : aliases) {
                scenario(alias).run(context, world);
            }
        }
    }

    private static CompatScenario scenario(String alias) {
        try {
            return (CompatScenario) Class.forName(InventoryAnimationsCompatGameTests.class.getPackageName() + ".compat." + SCENARIOS.get(alias))
                    .getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("no scenario: " + alias, e);
        }
    }
}
//?}
