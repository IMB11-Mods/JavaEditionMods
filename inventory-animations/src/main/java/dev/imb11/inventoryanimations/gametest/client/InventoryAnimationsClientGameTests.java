//? fabric {
package dev.imb11.inventoryanimations.gametest.client;

import dev.imb11.inventoryanimations.api.InventoryAnimationsAPI;
import dev.imb11.inventoryanimations.compat.InventoryAnimationsCompat;
import dev.imb11.inventoryanimations.config.InventoryAnimationsConfig;
import dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.CountingInventoryScreen;
import dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.Shot;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.DURATION_MS;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.advance;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.applyPreset;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.check;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.clickPanel;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.close;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.open;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.settle;
import static dev.imb11.inventoryanimations.gametest.client.InventoryAnimationsTestSupport.shot;

public class InventoryAnimationsClientGameTests implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        if (InventoryAnimationsCompat.MOD_IDS.keySet().stream().anyMatch(InventoryAnimationsCompat::isLoaded)) return;

        InventoryAnimationsTestSupport.installClock();
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getServer().runCommand("gamemode survival @a");
            world.getConnection().waitForChunksRender();
            InventoryAnimationsTestSupport.hideHud(context);

            opening(context);
            closing(context);
            crossInventory(context);
            easeInDisabled(context);
            disabledScreen(context);
            clickWhileClosing(context, world.getServer());
            openDuringClose(context);
            everyScreen(context, world.getServer());
        }
    }

    private static void opening(ClientGameTestContext context) {
        applyPreset(context);
        open(context);

        Shot start = shot(context, "open-0");
        start.expectPanel(0, false);
        start.expectCornerTinted(false);

        advance(context, DURATION_MS / 2);
        Shot half = shot(context, "open-50");
        half.expectPanel(0, false);
        half.expectPanel(half.guiHeight / 2, true);
        half.expectPlayerModel(half.guiHeight / 2);

        advance(context, DURATION_MS / 2);
        Shot end = shot(context, "open-100");
        end.expectPanel(0, true);
        end.expectPlayerModel(0);
        end.expectCornerTinted(true);

        settle(context);
    }

    private static void closing(ClientGameTestContext context) {
        CountingInventoryScreen screen = context.computeOnClient(client -> (CountingInventoryScreen) client.gui.screen());
        close(context);

        check(context.computeOnClient(client -> client.gui.screen() == screen && InventoryAnimationsAPI.isClosing()), "screen dropped while closing");
        shot(context, "close-0").expectPanel(0, true);

        advance(context, DURATION_MS / 2);
        Shot half = shot(context, "close-50");
        half.expectPanel(0, false);
        half.expectPanel(half.guiHeight / 2, true);
        half.expectPlayerModel(half.guiHeight / 2);

        settle(context);
        check(context.computeOnClient(client -> client.gui.screen() == null && !InventoryAnimationsAPI.isAnimating()), "still open!");
        check(screen.removedCount == 1, "removed() x" + screen.removedCount);
        shot(context, "close-done");
    }

    private static void crossInventory(ClientGameTestContext context) {
        applyPreset(context);
        CountingInventoryScreen first = open(context);
        settle(context);

        CountingInventoryScreen second = open(context);
        shot(context, "cross-inventory-0").expectPanel(0, true);
        check(first.removedCount == 1, "first removed() x" + first.removedCount);
        check(context.computeOnClient(client -> client.gui.screen() == second), "second not current");
        closeNow(context);
    }

    private static void easeInDisabled(ClientGameTestContext context) {
        applyPreset(context);
        context.runOnClient(client -> InventoryAnimationsConfig.get().disableEaseIn = true);
        open(context);
        shot(context, "ease-in-disabled-0").expectPanel(0, true);
        closeNow(context);
    }

    private static void disabledScreen(ClientGameTestContext context) {
        applyPreset(context);
        context.runOnClient(client -> InventoryAnimationsConfig.get().disabledScreens.add(CountingInventoryScreen.class.getName()));
        open(context);
        shot(context, "disabled-screen-0").expectPanel(0, true);
        close(context);
        check(context.computeOnClient(client -> client.gui.screen() == null), "disabled screen animated");
    }

    private static void clickWhileClosing(ClientGameTestContext context, TestServerContext server) {
        applyPreset(context);
        server.runCommand("clear @a");
        server.runCommand("give @a minecraft:diamond");
        context.waitFor(client -> client.player.getInventory().getItem(0).is(Items.DIAMOND));

        CountingInventoryScreen screen = open(context);
        settle(context);
        close(context);

        clickPanel(context, 16, 150); // first hotbar slot
        shot(context, "click-while-closing");
        check(screen.getMenu().getCarried().isEmpty(), "picked up " + screen.getMenu().getCarried());
        check(context.computeOnClient(client -> client.player.getInventory().getItem(0).is(Items.DIAMOND)), "diamond left slot");

        settle(context);
        check(context.computeOnClient(client -> client.gui.screen() == null), "still open!");
    }

    private static void openDuringClose(ClientGameTestContext context) {
        applyPreset(context);
        CountingInventoryScreen closingScreen = open(context);
        settle(context);
        close(context);

        Screen next = context.computeOnClient(client -> {
            Screen screen = new Screen(Component.literal("Inventory Animations test")) {
            };
            client.gui.setScreen(screen);
            return screen;
        });
        check(context.computeOnClient(client -> client.gui.screen() == next && !InventoryAnimationsAPI.isAnimating()), "close still running!");
        check(closingScreen.removedCount == 1, "closing removed() x" + closingScreen.removedCount);
        shot(context, "open-during-close");

        context.runOnClient(client -> client.gui.setScreen(null));
    }

    private static void everyScreen(ClientGameTestContext context, TestServerContext server) {
        Set<Class<?>> tested = new HashSet<>();

        checkScreen(context, tested, "inventory", () -> context.getInput().pressKey(options -> options.keyInventory));

        server.runCommand("gamemode creative @a");
        context.waitFor(client -> client.player.hasInfiniteMaterials());
        checkScreen(context, tested, "creative-inventory", () -> context.getInput().pressKey(options -> options.keyInventory));
        server.runCommand("gamemode survival @a");
        context.waitFor(client -> !client.player.hasInfiniteMaterials());

        for (MenuType<?> menu : BuiltInRegistries.MENU) {
            if (!BuiltInRegistries.MENU.getKey(menu).getNamespace().equals("minecraft")) continue;
            String id = BuiltInRegistries.MENU.getKey(menu).toString();
            checkScreen(context, tested, id, () -> context.runOnClient(client -> MenuScreens.create(menu, client, 1, Component.literal(id))));
        }

        List<EntityType<?>> vehicles = server.computeOnServer(s -> BuiltInRegistries.ENTITY_TYPE.stream()
                .filter(type -> EntityType.getKey(type).getNamespace().equals("minecraft"))
                .filter(type -> type.create(s.overworld(), EntitySpawnReason.COMMAND) instanceof HasCustomInventoryScreen)
                .toList());
        for (EntityType<?> type : vehicles) {
            int id = server.computeOnServer(s -> spawnTamed(s, type));
            context.waitFor(client -> client.level.getEntity(id) != null);
            checkScreen(context, tested, EntityType.getKey(type).toString(), () -> server.runOnServer(s ->
                    ((HasCustomInventoryScreen) s.overworld().getEntity(id)).openCustomInventoryScreen(player(s))));
            server.runOnServer(s -> s.overworld().getEntity(id).discard());
        }
    }

    private static void checkScreen(ClientGameTestContext context, Set<Class<?>> tested, String source, Runnable open) {
        applyPreset(context);
        open.run();
        try {
            context.waitFor(client -> client.gui.screen() != null);
        } catch (AssertionError e) {
            throw new AssertionError(source + ": no screen", e);
        }
        context.getInput().setCursorPos(0, 0);

        Class<?> type = context.computeOnClient(client -> client.gui.screen().getClass());
        if (!tested.add(type)) {
            closeNow(context);
            return;
        }
        if (!AbstractContainerScreen.class.isAssignableFrom(type)) {
            check(!context.computeOnClient(client -> InventoryAnimationsAPI.isAnimating()), source + ": non-container animated");
            closeNow(context);
            return;
        }

        String name = source.replace(':', '-');
        Shot start = shot(context, name + "-open-0");
        advance(context, DURATION_MS / 2);
        Shot half = shot(context, name + "-open-50");
        advance(context, DURATION_MS / 2);
        Shot rest = shot(context, name + "-open-100");
        rest.expectCornerTinted(true);
        start.expectNothingFrom(rest);
        half.expectSlidDown(rest, 0.5);

        close(context);
        advance(context, DURATION_MS / 2);
        shot(context, name + "-close-50").expectSlidDown(rest, 0.5);
        settle(context);
        check(context.computeOnClient(client -> client.gui.screen() == null), source + ": still open!");
    }

    private static int spawnTamed(MinecraftServer server, EntityType<?> type) {
        ServerPlayer player = player(server);
        Entity vehicle = type.create(player.level(), EntitySpawnReason.COMMAND);
        if (vehicle instanceof AbstractHorse horse) horse.setTamed(true);
        if (vehicle instanceof TamableAnimal animal) animal.tame(player);
        vehicle.snapTo(player.position().add(player.getLookAngle().scale(-3)));
        player.level().addFreshEntity(vehicle);
        return vehicle.getId();
    }

    private static ServerPlayer player(MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static void closeNow(ClientGameTestContext context) {
        close(context);
        settle(context);
        check(context.computeOnClient(client -> client.gui.screen() == null), "still open!");
    }
}
//?}
