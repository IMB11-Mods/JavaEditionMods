//? fabric {
package dev.imb11.snow.fabric;

import dev.imb11.snow.client.SnowClient;
import dev.imb11.snow.client.SnowloggedBlockStateModel;
import dev.imb11.snow.client.SnowloggingClient;
import dev.imb11.snow.client.frost.BiomeTemperatureResolver;
import dev.imb11.snow.snowlogging.SnowloggingAttachment;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.ColorResolverRegistry;
//? if <26 {
/*import net.minecraft.client.renderer.block.BlockModelShaper;
*///?}
import net.minecraft.world.level.block.Blocks;
//? if <26 {
/*
import java.util.Set;
import java.util.stream.Collectors;
*///?}

public class SnowFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SnowClient.init();
        ColorResolverRegistry.register(BiomeTemperatureResolver.RESOLVER);
        //? if >=26 {
        ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register((model, modelContext) -> modelContext.state().is(Blocks.SNOW) ? new SnowloggedBlockStateModel(model) : model));
        //?} else {
        /*Set<?> snowModels = Blocks.SNOW.getStateDefinition().getPossibleStates().stream().map(BlockModelShaper::stateToModelLocation).collect(Collectors.toSet());
        ModelLoadingPlugin.register(context -> context.modifyModelAfterBake().register((model, modelContext) -> snowModels.contains(modelContext.topLevelId()) ? new SnowloggedBlockStateModel(model) : model));
        *///?}

        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            SnowloggingClient.INSTANCE.plantsChanged(level, null, chunk.getAttached(SnowloggingAttachment.TYPE));
            //? if >=26
            chunk.onAttachedSet(SnowloggingAttachment.TYPE).register((previous, current) -> SnowloggingClient.INSTANCE.plantsChanged(level, previous, current));
        });
    }
}
//?}
