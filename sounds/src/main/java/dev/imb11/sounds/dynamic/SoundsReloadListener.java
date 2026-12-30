package dev.imb11.sounds.dynamic;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.Reader;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

public class SoundsReloadListener extends SimplePreparableReloadListener<Void> {
    private static final Logger LOGGER = LoggerFactory.getLogger(SoundsReloadListener.class);
    private static final Gson GSON = new Gson();

    public static void reload(ResourceManager manager) {
        DynamicSounds.ITEMS.load(manager);
        DynamicSounds.SCREENS.load(manager);
        TagPairHelper.load(manager);
    }

    static <T> Optional<T> read(Identifier id, Resource resource, Codec<T> codec) {
        try (Reader reader = resource.openAsReader()) {
            return Optional.of(codec.parse(JsonOps.INSTANCE, GSON.fromJson(reader, JsonObject.class)).getOrThrow());
        } catch (Exception e) {
            LOGGER.error("Error occurred while loading {} from {}", id, resource.sourcePackId(), e);
            return Optional.empty();
        }
    }

    @Override
    protected Void prepare(ResourceManager manager, ProfilerFiller profiler) {
        profiler.push("SoundsReloadListener");
        reload(manager);
        profiler.pop();
        return null;
    }

    @Override
    protected void apply(Void prepared, ResourceManager manager, ProfilerFiller profiler) {
        TagPairHelper.buildCache();
    }
}
