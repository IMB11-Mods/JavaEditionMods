//? if fabric {
package dev.imb11.sounds.loaders.fabric;

import dev.imb11.sounds.SoundsClient;
import dev.imb11.sounds.dynamic.SoundsReloadListener;
import dev.imb11.sounds.dynamic.TagPairHelper;
import dev.imb11.sounds.sound.events.PotionEventHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
//? if >=26 {
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys;
//?} else {
/*import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resources.Identifier;
*///?}
import net.minecraft.server.packs.PackType;

public class SoundsFabric implements ClientModInitializer {
    private final PotionEventHelper potionEventHelper = new PotionEventHelper();

    @Override
    public void onInitializeClient() {
        //? if >=26 {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(SoundsClient.id("reload_listener"), new SoundsReloadListener());
        ResourceLoader.get(PackType.CLIENT_RESOURCES).addListenerOrdering(ResourceReloaderKeys.AFTER_VANILLA, SoundsClient.id("reload_listener"));
        //?} else {
        /*ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new FabricReloadListener());
        *///?}

        //~ if >=26 'START_WORLD_TICK' -> 'START_LEVEL_TICK'
        ClientTickEvents.START_LEVEL_TICK.register(potionEventHelper::listenForEffectChanges);
        CommonLifecycleEvents.TAGS_LOADED.register((registryAccess, b) -> TagPairHelper.buildCache());
    }

    //? if <26 {
    /*private static class FabricReloadListener extends SoundsReloadListener implements IdentifiableResourceReloadListener {
        @Override
        public Identifier getFabricId() {
            return SoundsClient.id("reload_listener");
        }
    }
    *///?}
}
//?}
